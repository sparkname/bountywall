package com.lin.bountycircle.dto;

import com.lin.bountycircle.enums.PostCategory;
import lombok.Data;

import java.util.List;

/**
 * 发布帖子请求
 */
@Data
public class PostRequest {
    
    /**
     * 帖子标题
     */
    private String title;
    
    /**
     * 帖子内容
     */
    private String content;
    
    /**
     * 帖子分类
     */
    private PostCategory category;
    
    /**
     * 图片URL列表
     */
    private List<String> imageUrls;
    
    /**
     * 标签列表
     */
    private List<String> tags;
    
    /**
     * 地点描述
     */
    private String location;
    
    /**
     * 纬度
     */
    private Double latitude;
    
    /**
     * 经度
     */
    private Double longitude;
}
