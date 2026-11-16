package com.ruoyi.common.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.SetBucketPolicyArgs;

/**
 * 对象存储配置 (兼容 RustFS / MinIO / AWS S3)
 * 架构：下载直连，上传反代
 * 
 * @author ruoyi
 */
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioConfig
{
    private static final Logger log = LoggerFactory.getLogger(MinioConfig.class);

    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName = "studio";
    private String prefix = "";

    public String getEndpoint()
    {
        return endpoint;
    }

    public void setEndpoint(String endpoint)
    {
        this.endpoint = endpoint;
    }

    public String getAccessKey()
    {
        return accessKey;
    }

    public void setAccessKey(String accessKey)
    {
        this.accessKey = accessKey;
    }

    public String getSecretKey()
    {
        return secretKey;
    }

    public void setSecretKey(String secretKey)
    {
        this.secretKey = secretKey;
    }

    public String getBucketName()
    {
        return bucketName;
    }

    public void setBucketName(String bucketName)
    {
        this.bucketName = bucketName;
    }

    public String getPrefix()
    {
        return prefix;
    }

    public void setPrefix(String prefix)
    {
        this.prefix = prefix;
    }

    @Bean
    public MinioClient minioClient()
    {
        return MinioClient.builder()
                .endpoint(endpoint)
                .region("us-east-1")
                .credentials(accessKey, secretKey)
                .build();
    }

    /**
     * 容器就绪时自动确保存储桶存在，并配置公开读策略（支持直链下载/展示）
     */
    @PostConstruct
    public void initBucket()
    {
        try
        {
            if (endpoint == null || endpoint.isEmpty() || accessKey == null || accessKey.isEmpty())
            {
                return;
            }
            MinioClient client = minioClient();
            boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists)
            {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("对象存储桶 [{}] 自动创建成功", bucketName);
            }

            // 配置公开读策略 (Public Read)，使得前端/浏览器可以直接免签直连展示图片
            String policy = "{\n" +
                    "  \"Version\": \"2012-10-17\",\n" +
                    "  \"Statement\": [\n" +
                    "    {\n" +
                    "      \"Effect\": \"Allow\",\n" +
                    "      \"Principal\": \"*\",\n" +
                    "      \"Action\": [\"s3:GetObject\"],\n" +
                    "      \"Resource\": [\"arn:aws:s3:::" + bucketName + "/*\"]\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}";
            try
            {
                client.setBucketPolicy(SetBucketPolicyArgs.builder().bucket(bucketName).config(policy).build());
                log.info("对象存储桶 [{}] 公开读策略就绪，直链访问已激活", bucketName);
            }
            catch (Exception ex)
            {
                log.debug("配置公开读策略提示: {}", ex.getMessage());
            }
        }
        catch (Exception e)
        {
            log.warn("初始化对象存储桶 [{}] 状态提示: {}", bucketName, e.getMessage());
        }
    }
}
