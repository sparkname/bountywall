package com.lin.bountycircle.service;

import com.lin.bountycircle.document.Comment;
import com.lin.bountycircle.document.Post;
import com.lin.bountycircle.dto.CommentRequest;
import com.lin.bountycircle.dto.PostRequest;
import com.lin.bountycircle.enums.PostCategory;
import com.lin.bountycircle.repository.CommentRepository;
import com.lin.bountycircle.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 帖子服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {
    
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    
    /**
     * 发布帖子
     */
    public Post createPost(Long authorId, String authorName, String authorAvatar, PostRequest request) {
        Post post = new Post();
        post.setAuthorId(authorId);
        post.setAuthorName(authorName != null ? authorName : "用户" + authorId);
        post.setAuthorAvatar(authorAvatar);
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setCategory(request.getCategory());
        post.setImageUrls(request.getImageUrls());
        post.setTags(request.getTags());
        post.setLocation(request.getLocation());
        
        // 设置地理位置
        if (request.getLatitude() != null && request.getLongitude() != null) {
            post.setGeoLocation(new GeoJsonPoint(request.getLongitude(), request.getLatitude()));
        }
        
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());
        
        Post saved = postRepository.save(post);
        log.info("帖子发布成功: id={}, title={}, category={}", saved.getId(), saved.getTitle(), saved.getCategory());
        
        return saved;
    }
    
    /**
     * 获取帖子列表（分页）
     */
    public Page<Post> getPosts(PostCategory category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (category != null) {
            return postRepository.findByCategoryAndDeletedFalseOrderByIsTopDescCreateTimeDesc(category, pageable);
        }
        return postRepository.findByDeletedFalseOrderByIsTopDescCreateTimeDesc(pageable);
    }
    
    /**
     * 获取帖子详情
     */
    public Optional<Post> getPostById(String id) {
        Optional<Post> postOpt = postRepository.findById(id);
        
        // 增加浏览量
        postOpt.ifPresent(post -> {
            if (!post.getDeleted()) {
                post.setViewCount(post.getViewCount() + 1);
                
                // 浏览量超过100标记为热门
                if (post.getViewCount() >= 100 && !post.getIsHot()) {
                    post.setIsHot(true);
                }
                postRepository.save(post);
            }
        });
        
        return postOpt.filter(post -> !post.getDeleted());
    }
    
    /**
     * 更新帖子
     */
    public Optional<Post> updatePost(String id, Long authorId, PostRequest request) {
        return postRepository.findById(id)
                .filter(post -> post.getAuthorId().equals(authorId) && !post.getDeleted())
                .map(post -> {
                    if (request.getTitle() != null) post.setTitle(request.getTitle());
                    if (request.getContent() != null) post.setContent(request.getContent());
                    if (request.getImageUrls() != null) post.setImageUrls(request.getImageUrls());
                    if (request.getTags() != null) post.setTags(request.getTags());
                    if (request.getLocation() != null) post.setLocation(request.getLocation());
                    
                    if (request.getLatitude() != null && request.getLongitude() != null) {
                        post.setGeoLocation(new GeoJsonPoint(request.getLongitude(), request.getLatitude()));
                    }
                    
                    post.setUpdateTime(LocalDateTime.now());
                    return postRepository.save(post);
                });
    }
    
    /**
     * 删除帖子（软删除）
     */
    public boolean deletePost(String id, Long authorId) {
        return postRepository.findById(id)
                .filter(post -> post.getAuthorId().equals(authorId) && !post.getDeleted())
                .map(post -> {
                    post.setDeleted(true);
                    post.setUpdateTime(LocalDateTime.now());
                    postRepository.save(post);
                    
                    // 同时软删除所有评论
                    List<Comment> comments = commentRepository.findByPostId(id);
                    comments.forEach(c -> c.setDeleted(true));
                    commentRepository.saveAll(comments);
                    
                    log.info("帖子删除成功: id={}", id);
                    return true;
                })
                .orElse(false);
    }
    
    /**
     * 点赞/取消点赞
     */
    public boolean toggleLike(String id, Long userId) {
        return postRepository.findById(id)
                .filter(post -> !post.getDeleted())
                .map(post -> {
                    if (post.getLikedUserIds().contains(userId)) {
                        // 取消点赞
                        post.getLikedUserIds().remove(userId);
                        post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
                    } else {
                        // 点赞
                        post.getLikedUserIds().add(userId);
                        post.setLikeCount(post.getLikeCount() + 1);
                    }
                    postRepository.save(post);
                    return true;
                })
                .orElse(false);
    }
    
    /**
     * 标记为已解决（失物招领专用）
     */
    public boolean markAsResolved(String id, Long authorId) {
        return postRepository.findById(id)
                .filter(post -> post.getAuthorId().equals(authorId) 
                        && post.getCategory() == PostCategory.LOST_FOUND 
                        && !post.getDeleted())
                .map(post -> {
                    post.setIsResolved(true);
                    post.setUpdateTime(LocalDateTime.now());
                    postRepository.save(post);
                    log.info("失物招领已解决: id={}", id);
                    return true;
                })
                .orElse(false);
    }
    
    /**
     * 关联悬赏任务
     */
    public boolean linkToTask(String id, Long authorId, Long taskId) {
        return postRepository.findById(id)
                .filter(post -> post.getAuthorId().equals(authorId) 
                        && post.getCategory() == PostCategory.LOST_FOUND 
                        && !post.getDeleted())
                .map(post -> {
                    post.setLinkedTaskId(taskId);
                    post.setUpdateTime(LocalDateTime.now());
                    postRepository.save(post);
                    log.info("帖子关联任务成功: postId={}, taskId={}", id, taskId);
                    return true;
                })
                .orElse(false);
    }
    
    /**
     * 获取用户发布的帖子
     */
    public Page<Post> getUserPosts(Long authorId, int page, int size) {
        return postRepository.findByAuthorIdAndDeletedFalseOrderByCreateTimeDesc(
                authorId, PageRequest.of(page, size));
    }
    
    /**
     * 获取热门帖子
     */
    public List<Post> getHotPosts() {
        return postRepository.findTop10ByDeletedFalseAndIsHotTrueOrderByViewCountDesc();
    }
    
    /**
     * 按标签查询
     */
    public Page<Post> getPostsByTag(String tag, int page, int size) {
        return postRepository.findByTagsContainingAndDeletedFalseOrderByCreateTimeDesc(
                tag, PageRequest.of(page, size));
    }
    
    /**
     * 获取各分类统计
     */
    public long getCategoryCount(PostCategory category) {
        return postRepository.countByCategoryAndDeletedFalse(category);
    }
}
