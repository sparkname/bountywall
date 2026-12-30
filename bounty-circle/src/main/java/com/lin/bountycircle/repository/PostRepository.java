package com.lin.bountycircle.repository;

import com.lin.bountycircle.document.Post;
import com.lin.bountycircle.enums.PostCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 帖子 Repository - MongoDB
 */
@Repository
public interface PostRepository extends MongoRepository<Post, String> {
    
    /**
     * 按分类查询帖子（分页）
     */
    Page<Post> findByCategoryAndDeletedFalseOrderByIsTopDescCreateTimeDesc(
            PostCategory category, Pageable pageable);
    
    /**
     * 查询所有未删除帖子（分页）
     */
    Page<Post> findByDeletedFalseOrderByIsTopDescCreateTimeDesc(Pageable pageable);
    
    /**
     * 查询用户发布的帖子
     */
    Page<Post> findByAuthorIdAndDeletedFalseOrderByCreateTimeDesc(
            Long authorId, Pageable pageable);
    
    /**
     * 查询热门帖子
     */
    List<Post> findTop10ByDeletedFalseAndIsHotTrueOrderByViewCountDesc();
    
    /**
     * 按标签查询
     */
    Page<Post> findByTagsContainingAndDeletedFalseOrderByCreateTimeDesc(
            String tag, Pageable pageable);
    
    /**
     * 查询未解决的失物招领
     */
    @Query("{'category': 'LOST_FOUND', 'isResolved': false, 'deleted': false}")
    Page<Post> findUnresolvedLostFound(Pageable pageable);
    
    /**
     * 统计分类下的帖子数
     */
    long countByCategoryAndDeletedFalse(PostCategory category);
}
