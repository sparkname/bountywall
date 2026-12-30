package com.lin.bountycircle.dto;

import lombok.Data;

/**
 * 发表评论请求
 */
@Data
public class CommentRequest {
    
    /**
     * 评论内容
     */
    private String content;
    
    /**
     * 父评论ID（回复时使用）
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
}
