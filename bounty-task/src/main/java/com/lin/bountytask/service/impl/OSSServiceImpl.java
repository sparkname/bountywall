package com.lin.bountytask.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.lin.bountytask.config.OSSProperties;
import com.lin.bountytask.service.OSSService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * OSS 文件存储服务实现类
 */
@Slf4j
@Service
public class OSSServiceImpl implements OSSService {
    
    @Autowired
    private OSSProperties ossProperties;
    
    @Override
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }
        
        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new RuntimeException("文件名不能为空");
        }
        
        // 生成唯一文件名：UUID + 原始扩展名
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        String objectName = ossProperties.getPrefix() + fileName;
        
        // 创建 OSS 客户端
        OSS ossClient = new OSSClientBuilder().build(
                ossProperties.getEndpoint(),
                ossProperties.getAccessKeyId(),
                ossProperties.getAccessKeySecret()
        );
        
        try (InputStream inputStream = file.getInputStream()) {
            // 创建上传请求
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossProperties.getBucketName(),
                    objectName,
                    inputStream
            );
            
            // 上传文件
            ossClient.putObject(putObjectRequest);
            
            // 返回文件访问URL
            String fileUrl = ossProperties.getUrlPrefix() + "/" + objectName;
            log.info("文件上传成功，URL: {}", fileUrl);
            return fileUrl;
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        } finally {
            // 关闭 OSS 客户端
            ossClient.shutdown();
        }
    }
    
    @Override
    public boolean deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return false;
        }
        
        try {
            // 从URL中提取对象名称
            String objectName = fileUrl.replace(ossProperties.getUrlPrefix() + "/", "");
            
            // 创建 OSS 客户端
            OSS ossClient = new OSSClientBuilder().build(
                    ossProperties.getEndpoint(),
                    ossProperties.getAccessKeyId(),
                    ossProperties.getAccessKeySecret()
            );
            
            // 删除文件
            ossClient.deleteObject(ossProperties.getBucketName(), objectName);
            ossClient.shutdown();
            
            log.info("文件删除成功，URL: {}", fileUrl);
            return true;
            
        } catch (Exception e) {
            log.error("文件删除失败", e);
            return false;
        }
    }
}
