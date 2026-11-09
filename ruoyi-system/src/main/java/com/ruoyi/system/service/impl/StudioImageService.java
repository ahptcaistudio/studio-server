package com.ruoyi.system.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Collection;
import com.ruoyi.system.service.support.StudioSvgValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.system.mapper.studio.StudioImageMapper;

/** 工作室图片生命周期。未使用图片直接删除，不执行定时清理。 */
@Service
public class StudioImageService
{
    private static final Logger log = LoggerFactory.getLogger(StudioImageService.class);

    @Autowired
    private StudioImageMapper contentMapper;

    public synchronized String upload(MultipartFile file, Long userId) throws Exception
    {
        return upload(file, userId, false);
    }

    public synchronized String uploadIcon(MultipartFile file, Long userId) throws Exception
    {
        return upload(file, userId, true);
    }

    private String upload(MultipartFile file, Long userId, boolean icon) throws Exception
    {
        if (file.isEmpty() || file.getSize() > 100 * 1024 * 1024L)
        {
            throw new ServiceException("图片不能为空且不能超过100MB");
        }
        if (icon)
        {
            if (!"svg".equalsIgnoreCase(FileUploadUtils.getExtension(file)))
                throw new ServiceException("网站图标仅支持 SVG 格式");
            try (java.io.InputStream input = file.getInputStream())
            {
                StudioSvgValidator.validate(input);
            }
        }
        return FileUploadUtils.upload(RuoYiConfig.getUploadPath() + "/studio/" + userId,
                file, icon ? new String[] { "svg" } : new String[] { "png", "jpg", "jpeg" }, true);
    }

    /** 取消表单只允许删除当前用户通过工作室上传接口上传的未使用图片。 */
    public synchronized int discard(Collection<String> resources, Long userId)
    {
        if (resources == null || resources.size() > 100)
        {
            throw new ServiceException("图片清理参数不合法");
        }
        String prefix = "/profile/upload/studio/" + userId + "/";
        for (String resource : resources)
        {
            if (resource == null || !resource.startsWith(prefix) || resource.contains("..")
                    || resource.contains("\\") || resource.contains("%"))
            {
                throw new ServiceException("只能清理本人上传的工作室图片");
            }
        }
        int deleted = 0;
        for (String resource : resources)
        {
            if (deleteUnusedImage(resource)) deleted++;
        }
        return deleted;
    }

    /** 调用者提供从数据库读取的旧图片地址，客户端不能直接提交任意旧文件删除。 */
    public synchronized void deleteUnused(Collection<String> resources)
    {
        for (String resource : resources)
        {
            try
            {
                deleteUnusedImage(resource);
            }
            catch (RuntimeException exception)
            {
                log.warn("内容已保存，工作室图片删除失败：{}", resource, exception);
            }
        }
    }

    /** 防止并发清理后，又把已经删除的工作室图片保存为新引用。 */
    public synchronized void validateImages(Collection<String> resources)
    {
        for (String resource : resources)
        {
            if (resource == null || !resource.startsWith("/profile/upload/studio/")) continue;
            Path profile = Path.of(RuoYiConfig.getProfile()).toAbsolutePath().normalize();
            Path upload = profile.resolve("upload/studio");
            Path source = profile.resolve(resource.substring("/profile/".length())).normalize();
            try
            {
                if (resource.contains("..") || resource.contains("\\") || resource.contains("%")
                        || !source.startsWith(upload) || !Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)
                        || !source.toRealPath().startsWith(upload.toRealPath()))
                {
                    throw new ServiceException("工作室图片不存在，请重新上传");
                }
            }
            catch (IOException exception)
            {
                throw new ServiceException("工作室图片不可用，请重新上传");
            }
        }
    }

    private boolean deleteUnusedImage(String resource)
    {
        if (resource == null || !resource.startsWith("/profile/upload/")
                || resource.contains("..") || resource.contains("\\") || resource.contains("%"))
        {
            return false;
        }
        try
        {
            // 包括隐藏内容及用户头像；仍有引用的文件不动。
            if (contentMapper.countImageReferences(resource) > 0) return false;
            Path profile = Path.of(RuoYiConfig.getProfile()).toAbsolutePath().normalize();
            Path upload = profile.resolve("upload");
            Path source = profile.resolve(resource.substring("/profile/".length())).normalize();
            if (!source.startsWith(upload) || !Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) return false;
            Path realUpload = upload.toRealPath();
            Path realSource = source.toRealPath();
            if (!realSource.startsWith(realUpload)) return false;
            Files.delete(source);
            log.info("工作室未使用图片已永久删除：{}", resource);
            return true;
        }
        catch (IOException | RuntimeException exception)
        {
            log.warn("工作室图片删除失败，文件保留：{}", resource, exception);
            throw new ServiceException("图片删除失败，文件仍保留，请检查后端日志");
        }
    }
}
