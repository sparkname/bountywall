package com.lin.bountytask.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * OSS 配置类
 * 使用 @RefreshScope 支持动态刷新配置
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "oss")
public class OSSProperties {
    
    /**
     * OSS Endpoint（如：oss-cn-hangzhou.aliyuncs.com）
     */
    private String endpoint;
    
    /**
     * 访问密钥 ID
     */
    private String accessKeyId;
    
    /**
     * 访问密钥密码
     */
    private String accessKeySecret;
    
    /**
     * Bucket 名称
     */
    private String bucketName;
    
    /**
     * 文件存储路径前缀
     */
    private String prefix = "task-images/";
    
    /**
     * 文件访问URL前缀（CDN域名或OSS域名）
     */
    private String urlPrefix;
}
