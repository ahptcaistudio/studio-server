package com.ruoyi.system.service.impl;

import java.io.InputStream;
import java.util.Collection;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.MinioUtils;
import com.ruoyi.system.mapper.studio.StudioImageMapper;
import com.ruoyi.system.service.support.StudioSvgValidator;

/**
 * 工作室图片生命周期服务
 * 架构规范：下载直连，上传反代
 * 存储结构：按表的类型分类，完全不按时间 (如 studio_site, studio_project, studio_team_member 等)
 * 
 * @author ruoyi
 */
@Service
public class StudioImageService
{
    private static final Logger log = LoggerFactory.getLogger(StudioImageService.class);

    private static final Map<String, String> MODULE_TABLE_MAP = Map.of(
            "site", "studio_site",
            "project", "studio_project",
            "team", "studio_team_member",
            "competition", "studio_competition",
            "award", "studio_research",
            "research", "studio_research",
            "partnership", "studio_partnership"
    );

    @Autowired
    private StudioImageMapper contentMapper;

    public synchronized String upload(MultipartFile file, Long userId) throws Exception
    {
        return upload(file, userId, null, false);
    }

    public synchronized String upload(MultipartFile file, Long userId, String module) throws Exception
    {
        return upload(file, userId, module, false);
    }

    public synchronized String uploadIcon(MultipartFile file, Long userId) throws Exception
    {
        return upload(file, userId, "site", true);
    }

    /**
     * 上传反代：按表的类型归类流式写入对象存储，并返回公开直链
     */
    private String upload(MultipartFile file, Long userId, String module, boolean icon) throws Exception
    {
        if (file == null || file.isEmpty() || file.getSize() > 100 * 1024 * 1024L)
        {
            throw new ServiceException("图片不能为空且不能超过100MB");
        }
        String extension = FileUploadUtils.getExtension(file);
        if (icon)
        {
            if (!"svg".equalsIgnoreCase(extension))
            {
                throw new ServiceException("网站图标仅支持 SVG 格式");
            }
            try (InputStream input = file.getInputStream())
            {
                StudioSvgValidator.validate(input);
            }
        }
        else
        {
            if (!FileUploadUtils.isAllowedExtension(extension, new String[] { "png", "jpg", "jpeg" }))
            {
                throw new ServiceException("只允许上传 png、jpg、jpeg 格式图片");
            }
        }

        // 解析表类型分类目录 (如 studio_project, studio_site)
        String category = resolveCategory(module);

        // 上传反代：直接按表类型分类存放，无时间层级
        return MinioUtils.uploadFile(file, category);
    }

    private String resolveCategory(String module)
    {
        if (StringUtils.isEmpty(module))
        {
            return "studio";
        }
        String clean = module.trim().toLowerCase();
        return MODULE_TABLE_MAP.getOrDefault(clean, clean.startsWith("studio_") ? clean : "studio_" + clean);
    }

    /** 
     * 取消表单清理未保存的图片
     */
    public synchronized int discard(Collection<String> resources, Long userId)
    {
        if (resources == null || resources.isEmpty())
        {
            return 0;
        }
        if (resources.size() > 100)
        {
            throw new ServiceException("图片清理参数不合法");
        }
        int deleted = 0;
        for (String resource : resources)
        {
            if (deleteUnusedImage(resource))
            {
                deleted++;
            }
        }
        return deleted;
    }

    /** 
     * 保存成功后物理删除旧的无用图片引用
     */
    public synchronized void deleteUnused(Collection<String> resources)
    {
        if (resources == null || resources.isEmpty())
        {
            return;
        }
        for (String resource : resources)
        {
            try
            {
                deleteUnusedImage(resource);
            }
            catch (Exception exception)
            {
                log.warn("工作室旧图片物理删除失败：{}", resource, exception);
            }
        }
    }

    /** 
     * 保存前校验图片对象是否真实存在，防并发篡改与非法伪造
     */
    public synchronized void validateImages(Collection<String> resources)
    {
        if (resources == null || resources.isEmpty())
        {
            return;
        }
        for (String resource : resources)
        {
            if (StringUtils.isEmpty(resource))
            {
                continue;
            }
            String objectKey = MinioUtils.extractObjectKey(resource);
            if (objectKey == null || objectKey.contains("..") || objectKey.contains("\\"))
            {
                throw new ServiceException("工作室图片不可用，请重新上传");
            }
            if (!MinioUtils.checkObjectExists(objectKey))
            {
                throw new ServiceException("工作室图片不存在，请重新上传");
            }
            // 若是 SVG 图标，流式校验安全性
            if (objectKey.toLowerCase().endsWith(".svg"))
            {
                try (InputStream input = MinioUtils.getObject(objectKey))
                {
                    StudioSvgValidator.validate(input);
                }
                catch (ServiceException e)
                {
                    throw e;
                }
                catch (Exception e)
                {
                    throw new ServiceException("SVG 图标安全校验未通过，请重新上传");
                }
            }
        }
    }

    private boolean deleteUnusedImage(String resource)
    {
        if (StringUtils.isEmpty(resource))
        {
            return false;
        }
        String objectKey = MinioUtils.extractObjectKey(resource);
        if (objectKey == null || objectKey.contains("..") || objectKey.contains("\\"))
        {
            return false;
        }
        try
        {
            // 数据库仍有引用的图片坚决不删
            if (contentMapper.countImageReferences(resource) > 0)
            {
                return false;
            }
            if (!MinioUtils.checkObjectExists(objectKey))
            {
                return false;
            }
            MinioUtils.removeObject(objectKey);
            log.info("工作室未使用对象存储图片已彻底销毁：{}", resource);
            return true;
        }
        catch (Exception exception)
        {
            log.warn("工作室图片删除失败：{}", resource, exception);
            throw new ServiceException("图片删除失败，请检查后端存储日志");
        }
    }
}
