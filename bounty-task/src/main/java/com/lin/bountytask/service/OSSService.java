package com.lin.bountytask.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * OSS 文件存储服务接口
 */
public interface OSSService {
    
    /**
     * 上传文件到 OSS
     * 
     * @param file 文件对象
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file);
    
    /**
     * 删除 OSS 文件
     * 
     * @param fileUrl 文件URL
     * @return 是否删除成功
     */
    boolean deleteFile(String fileUrl);
}
