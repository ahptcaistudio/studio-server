package com.ruoyi.common.utils.file;

import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.config.MinioConfig;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;

/**
 * 对象存储工具类
 * 架构规范：下载直连 (Public URL)，上传反代 (Stream Proxy Put)
 * 存储结构：按表的类型分类，不按时间 (例如: sys_user/uuid.jpg, studio_project/uuid.png, common/uuid.pdf)
 * 
 * @author ruoyi
 */
@Component
public class MinioUtils
{
    private static final Logger log = LoggerFactory.getLogger(MinioUtils.class);

    private static MinioClient minioClient;
    private static MinioConfig minioConfig;

    @Autowired
    public void setMinioClient(MinioClient client)
    {
        MinioUtils.minioClient = client;
    }

    @Autowired
    public void setMinioConfig(MinioConfig config)
    {
        MinioUtils.minioConfig = config;
    }

    public static String getBucketName()
    {
        return minioConfig != null && StringUtils.isNotEmpty(minioConfig.getBucketName()) 
                ? minioConfig.getBucketName() : "studio";
    }

    public static String getEndpoint()
    {
        if (minioConfig == null || StringUtils.isEmpty(minioConfig.getEndpoint()))
        {
            return "";
        }
        String endpoint = minioConfig.getEndpoint().trim();
        return endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
    }

    public static String getPrefix()
    {
        return minioConfig != null && minioConfig.getPrefix() != null ? minioConfig.getPrefix().trim() : "";
    }

    /**
     * 构建 S3 对象 key：按表的类型分类，不包含时间层级
     * 格式：{category}/{uuid}.{ext}
     * 
     * @param category 表名或业务分类 (例如: sys_user, studio_project, studio_site, common)
     * @param extension 文件后缀 (例如: png, jpg, svg)
     * @return 存储 key (如: studio_project/8f89a9c2...png)
     */
    public static String buildObjectKey(String category, String extension)
    {
        String cleanCategory = StringUtils.isNotEmpty(category) ? cleanKey(category) : "common";
        String uuid = IdUtils.fastSimpleUUID();
        String extPart = StringUtils.isNotEmpty(extension) ? (extension.startsWith(".") ? extension : "." + extension) : "";
        String prefix = getPrefix();
        StringBuilder sb = new StringBuilder();
        if (StringUtils.isNotEmpty(prefix))
        {
            sb.append(cleanKey(prefix)).append("/");
        }
        sb.append(cleanCategory).append("/").append(uuid).append(extPart);
        return cleanKey(sb.toString());
    }

    /**
     * 上传反代：流式写入对象存储，并返回直接访问的直链 URL
     * 
     * @param file 上传的文件
     * @param category 表名或业务类型 (如 sys_user, studio_site, studio_project, common 等)
     * @return 可直接访问的公开直链 (下载直连)
     */
    public static String uploadFile(MultipartFile file, String category)
    {
        try
        {
            String extension = FileUploadUtils.getExtension(file);
            String objectKey = buildObjectKey(category, extension);
            putObject(objectKey, file.getInputStream(), file.getSize(), file.getContentType());
            return getPublicUrl(objectKey);
        }
        catch (Exception e)
        {
            log.error("流式上传文件到对象存储失败", e);
            throw new RuntimeException("上传文件失败：" + e.getMessage(), e);
        }
    }

    /**
     * 底层流式写入对象存储
     */
    public static void putObject(String objectKey, InputStream stream, long size, String contentType)
    {
        try
        {
            String targetKey = cleanKey(objectKey);
            String targetContentType = StringUtils.isNotEmpty(contentType) ? contentType : "application/octet-stream";
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(getBucketName())
                            .object(targetKey)
                            .stream(stream, size, -1)
                            .contentType(targetContentType)
                            .build()
            );
        }
        catch (Exception e)
        {
            log.error("写入对象存储失败: {}", objectKey, e);
            throw new RuntimeException("写入对象存储失败：" + e.getMessage(), e);
        }
    }

    /**
     * 获取下载直连 URL（浏览器/前端无需鉴权直接访问）
     */
    public static String getPublicUrl(String objectKey)
    {
        String endpoint = getEndpoint();
        return endpoint + "/" + getBucketName() + "/" + cleanKey(objectKey);
    }

    /**
     * 检查对象是否存在
     */
    public static boolean checkObjectExists(String objectKey)
    {
        if (StringUtils.isEmpty(objectKey))
        {
            return false;
        }
        try
        {
            minioClient.statObject(StatObjectArgs.builder()
                    .bucket(getBucketName())
                    .object(cleanKey(objectKey))
                    .build());
            return true;
        }
        catch (ErrorResponseException e)
        {
            if ("NoSuchKey".equals(e.errorResponse().code()))
            {
                return false;
            }
            log.warn("检查对象是否存在失败: {}", objectKey, e);
            return false;
        }
        catch (Exception e)
        {
            log.warn("检查对象是否存在失败: {}", objectKey, e);
            return false;
        }
    }

    /**
     * 物理删除对象
     */
    public static void removeObject(String resourceOrKey)
    {
        String objectKey = extractObjectKey(resourceOrKey);
        if (StringUtils.isEmpty(objectKey))
        {
            return;
        }
        try
        {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(getBucketName())
                    .object(cleanKey(objectKey))
                    .build());
            log.info("对象存储文件已彻底删除：{}", objectKey);
        }
        catch (Exception e)
        {
            log.error("删除对象存储文件失败: {}", objectKey, e);
            throw new RuntimeException("删除存储对象失败：" + e.getMessage(), e);
        }
    }

    /**
     * 获取对象输入流 (仅供后端做内部内容校验，如 SVG 防木马检查)
     */
    public static InputStream getObject(String objectKey)
    {
        try
        {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(getBucketName())
                    .object(cleanKey(objectKey))
                    .build());
        }
        catch (Exception e)
        {
            log.error("获取对象流失败: {}", objectKey, e);
            throw new RuntimeException("获取存储对象失败：" + e.getMessage(), e);
        }
    }

    /**
     * 从直链 URL 或相对路径中提取 objectKey
     */
    public static String extractObjectKey(String resource)
    {
        if (StringUtils.isEmpty(resource))
        {
            return null;
        }
        String key = resource.trim();
        if (key.contains("?"))
        {
            key = key.substring(0, key.indexOf("?"));
        }
        String bucketPrefix = "/" + getBucketName() + "/";
        int bucketIndex = key.indexOf(bucketPrefix);
        if (bucketIndex != -1)
        {
            return cleanKey(key.substring(bucketIndex + bucketPrefix.length()));
        }
        String endpoint = getEndpoint();
        if (StringUtils.isNotEmpty(endpoint) && key.startsWith(endpoint))
        {
            String sub = key.substring(endpoint.length());
            if (sub.startsWith(bucketPrefix))
            {
                return cleanKey(sub.substring(bucketPrefix.length()));
            }
        }
        return cleanKey(key);
    }

    /**
     * 是否为当前对象存储中的直链资源
     */
    public static boolean isMinioResource(String resource)
    {
        if (StringUtils.isEmpty(resource))
        {
            return false;
        }
        String endpoint = getEndpoint();
        return (StringUtils.isNotEmpty(endpoint) && resource.startsWith(endpoint))
                || resource.contains("/" + getBucketName() + "/");
    }

    public static String cleanKey(String key)
    {
        if (key == null)
        {
            return "";
        }
        while (key.startsWith("/"))
        {
            key = key.substring(1);
        }
        return key;
    }
}
