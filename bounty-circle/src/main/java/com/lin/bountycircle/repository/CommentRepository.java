package com.lin.bountycircle.repository;

import com.lin.bountycircle.document.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 评论 Repository - MongoDB
 */
@Repository
public interface CommentRepository extends MongoRepository<Comment, String> {
    
    /**
     * 查询帖子的评论（分页）
     */
    Page<Comment> findByPostIdAndDeletedFalseOrderByCreateTimeDesc(
            String postId, Pageable pageable);
    
    /**
     * 查询帖子的顶级评论（无父评论）
     */
    Page<Comment> findByPostIdAndParentIdIsNullAndDeletedFalseOrderByCreateTimeDesc(
            String postId, Pageable pageable);
    
    /**
     * 查询评论的回复
     */
    List<Comment> findByParentIdAndDeletedFalseOrderByCreateTimeAsc(String parentId);
    
    /**
     * 统计帖子评论数
     */
    long countByPostIdAndDeletedFalse(String postId);
    
    /**
     * 删除帖子的所有评论（软删除）
     */
    List<Comment> findByPostId(String postId);
}
