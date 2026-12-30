package com.lin.bountycircle.document;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 评论文档 - MongoDB
 */
@Data
@Document(collection = "comments")
public class Comment {
    
    @Id
    private String id;
    
    /**
     * 所属帖子ID
     */
    @Indexed
    private String postId;
    
    /**
     * 评论者用户ID
     */
    @Indexed
    private Long authorId;
    
    /**
     * 评论者昵称
     */
    private String authorName;
    
    /**
     * 评论者头像
     */
    private String authorAvatar;
    
    /**
     * 评论内容
     */
    private String content;
    
    /**
     * 父评论ID（用于回复）
     */
    private String parentId;
    
    /**
     * 被回复用户ID
     */
    private Long replyToUserId;
    
    /**
     * 被回复用户昵称
     */
    private String replyToUserName;
    
    /**
     * 点赞数
     */
    private Integer likeCount = 0;
    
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
     * 是否删除
     */
    private Boolean deleted = false;
}
