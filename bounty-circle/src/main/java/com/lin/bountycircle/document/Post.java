package com.lin.bountycircle.document;

import com.lin.bountycircle.enums.PostCategory;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 帖子文档 - MongoDB
 * 适合存储非结构化的帖子数据
 */
@Data
@Document(collection = "posts")
@CompoundIndex(name = "category_createTime_idx", def = "{'category': 1, 'createTime': -1}")
public class Post {
    
    @Id
    private String id;
    
    /**
     * 作者用户ID
     */
    @Indexed
    private Long authorId;
    
    /**
     * 作者昵称（冗余存储，避免跨服务查询）
     */
    private String authorName;
    
    /**
     * 作者头像URL
     */
    private String authorAvatar;
    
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
    @Indexed
    private PostCategory category;
    
    /**
     * 图片URL列表
     */
    private List<String> imageUrls = new ArrayList<>();
    
    /**
     * 标签列表（如：菜鸟驿站、南门、食堂）
     */
    @Indexed
    private List<String> tags = new ArrayList<>();
    
    /**
     * 地点描述
     */
    private String location;
    
    /**
     * 地理位置坐标（用于失物招领的位置匹配）
     */
    @GeoSpatialIndexed
    private GeoJsonPoint geoLocation;
    
    /**
     * 浏览量
     */
    private Integer viewCount = 0;
    
    /**
     * 点赞数
     */
    private Integer likeCount = 0;
    
    /**
     * 评论数
     */
    private Integer commentCount = 0;
    
    /**
     * 是否置顶
     */
    private Boolean isTop = false;
    
    /**
     * 是否热门
     */
    private Boolean isHot = false;
    
    /**
     * 是否已解决（失物招领专用）
     */
    private Boolean isResolved = false;
    
    /**
     * 关联的悬赏任务ID（失物招领可转为任务）
     */
    private Long linkedTaskId;
    
    /**
     * 点赞用户ID列表
     */
    private List<Long> likedUserIds = new ArrayList<>();
    
    /**
     * 创建时间
     */
    @Indexed
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 是否删除（软删除）
     */
    private Boolean deleted = false;
}
