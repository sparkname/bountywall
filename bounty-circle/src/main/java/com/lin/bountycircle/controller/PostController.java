package com.lin.bountycircle.controller;

import com.lin.bountycircle.document.Comment;
import com.lin.bountycircle.document.Post;
import com.lin.bountycircle.dto.CommentRequest;
import com.lin.bountycircle.dto.PostRequest;
import com.lin.bountycircle.dto.Result;
import com.lin.bountycircle.enums.PostCategory;
import com.lin.bountycircle.service.CommentService;
import com.lin.bountycircle.service.PostService;
import com.lin.bountycircle.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 帖子控制器
 * 社区与圈子核心API
 */
@Slf4j
@RestController
@RequestMapping("/circle")
@RequiredArgsConstructor
public class PostController {
    
    private final PostService postService;
    private final CommentService commentService;
    private final SearchService searchService;
    
    // ========== 帖子相关 ==========
    
    /**
     * 发布帖子
     */
    @PostMapping("/posts")
    public Result<Post> createPost(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @RequestHeader(value = "X-User-Avatar", required = false) String userAvatar,
            @RequestBody PostRequest request) {
        
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            return Result.error(400, "标题不能为空");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return Result.error(400, "内容不能为空");
        }
        if (request.getCategory() == null) {
            return Result.error(400, "请选择帖子分类");
        }
        
        Post post = postService.createPost(userId, userName, userAvatar, request);
        return Result.success("发布成功", post);
    }
    
    /**
     * 获取帖子列表（分页）
     */
    @GetMapping("/posts")
    public Result<Page<Post>> getPosts(
            @RequestParam(required = false) PostCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Post> posts = postService.getPosts(category, page, size);
        return Result.success(posts);
    }
    
    /**
     * 获取帖子详情
     */
    @GetMapping("/posts/{id}")
    public Result<Post> getPostById(@PathVariable String id) {
        return postService.getPostById(id)
                .map(Result::success)
                .orElse(Result.error(404, "帖子不存在"));
    }
    
    /**
     * 更新帖子
     */
    @PutMapping("/posts/{id}")
    public Result<Post> updatePost(
            @PathVariable String id,
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody PostRequest request) {
        
        return postService.updatePost(id, userId, request)
                .map(post -> Result.success("更新成功", post))
                .orElse(Result.error(403, "无权限或帖子不存在"));
    }
    
    /**
     * 删除帖子
     */
    @DeleteMapping("/posts/{id}")
    public Result<Void> deletePost(
            @PathVariable String id,
            @RequestHeader("X-User-Id") Long userId) {
        
        if (postService.deletePost(id, userId)) {
            return Result.success("删除成功", null);
        }
        return Result.error(403, "无权限或帖子不存在");
    }
    
    /**
     * 点赞/取消点赞
     */
    @PostMapping("/posts/{id}/like")
    public Result<Void> toggleLike(
            @PathVariable String id,
            @RequestHeader("X-User-Id") Long userId) {
        
        if (postService.toggleLike(id, userId)) {
            return Result.success();
        }
        return Result.error("帖子不存在");
    }
    
    /**
     * 标记失物招领为已解决
     */
    @PostMapping("/posts/{id}/resolve")
    public Result<Void> markAsResolved(
            @PathVariable String id,
            @RequestHeader("X-User-Id") Long userId) {
        
        if (postService.markAsResolved(id, userId)) {
            return Result.success("已标记为解决", null);
        }
        return Result.error("操作失败，请确认是否为失物招领类型帖子");
    }
    
    /**
     * 失物招领转为悬赏任务
     */
    @PostMapping("/posts/{id}/link-task")
    public Result<Void> linkToTask(
            @PathVariable String id,
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Long taskId) {
        
        if (postService.linkToTask(id, userId, taskId)) {
            return Result.success("已关联悬赏任务", null);
        }
        return Result.error("关联失败");
    }
    
    // ========== 评论相关 ==========
    
    /**
     * 发表评论
     */
    @PostMapping("/posts/{postId}/comments")
    public Result<Comment> createComment(
            @PathVariable String postId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @RequestHeader(value = "X-User-Avatar", required = false) String userAvatar,
            @RequestBody CommentRequest request) {
        
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return Result.error(400, "评论内容不能为空");
        }
        
        return commentService.createComment(postId, userId, userName, userAvatar, request)
                .map(comment -> Result.success("评论成功", comment))
                .orElse(Result.error(404, "帖子不存在"));
    }
    
    /**
     * 获取帖子评论（分页）
     */
    @GetMapping("/posts/{postId}/comments")
    public Result<Page<Comment>> getPostComments(
            @PathVariable String postId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        return Result.success(commentService.getPostComments(postId, page, size));
    }
    
    /**
     * 获取评论的回复
     */
    @GetMapping("/comments/{commentId}/replies")
    public Result<List<Comment>> getCommentReplies(@PathVariable String commentId) {
        return Result.success(commentService.getCommentReplies(commentId));
    }
    
    /**
     * 删除评论
     */
    @DeleteMapping("/comments/{commentId}")
    public Result<Void> deleteComment(
            @PathVariable String commentId,
            @RequestHeader("X-User-Id") Long userId) {
        
        if (commentService.deleteComment(commentId, userId)) {
            return Result.success("删除成功", null);
        }
        return Result.error(403, "无权限或评论不存在");
    }
    
    /**
     * 评论点赞
     */
    @PostMapping("/comments/{commentId}/like")
    public Result<Void> toggleCommentLike(
            @PathVariable String commentId,
            @RequestHeader("X-User-Id") Long userId) {
        
        if (commentService.toggleCommentLike(commentId, userId)) {
            return Result.success();
        }
        return Result.error("评论不存在");
    }
    
    // ========== 搜索相关 ==========
    
    /**
     * 搜索帖子
     */
    @GetMapping("/search")
    public Result<Page<Post>> searchPosts(
            @RequestParam String keyword,
            @RequestParam(required = false) PostCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        return Result.success(searchService.searchPosts(keyword, category, page, size));
    }
    
    /**
     * 获取热门标签
     */
    @GetMapping("/hot-tags")
    public Result<List<String>> getHotTags() {
        return Result.success(searchService.getHotTags(20));
    }
    
    // ========== 统计相关 ==========
    
    /**
     * 获取热门帖子
     */
    @GetMapping("/hot")
    public Result<List<Post>> getHotPosts() {
        return Result.success(postService.getHotPosts());
    }
    
    /**
     * 获取用户发布的帖子
     */
    @GetMapping("/users/{userId}/posts")
    public Result<Page<Post>> getUserPosts(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        return Result.success(postService.getUserPosts(userId, page, size));
    }
    
    /**
     * 获取我的帖子
     */
    @GetMapping("/my/posts")
    public Result<Page<Post>> getMyPosts(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        return Result.success(postService.getUserPosts(userId, page, size));
    }
    
    /**
     * 获取分类统计
     */
    @GetMapping("/stats/categories")
    public Result<Map<String, Object>> getCategoryStats() {
        Map<String, Object> stats = new HashMap<>();
        
        for (PostCategory category : PostCategory.values()) {
            Map<String, Object> categoryInfo = new HashMap<>();
            categoryInfo.put("displayName", category.getDisplayName());
            categoryInfo.put("count", postService.getCategoryCount(category));
            stats.put(category.name(), categoryInfo);
        }
        
        return Result.success(stats);
    }
}
