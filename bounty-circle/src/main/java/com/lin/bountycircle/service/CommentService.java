package com.lin.bountycircle.service;

import com.lin.bountycircle.document.Comment;
import com.lin.bountycircle.document.Post;
import com.lin.bountycircle.dto.CommentRequest;
import com.lin.bountycircle.repository.CommentRepository;
import com.lin.bountycircle.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 评论服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {
    
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    
    /**
     * 发表评论
     */
    public Optional<Comment> createComment(String postId, Long authorId, String authorName, 
                                           String authorAvatar, CommentRequest request) {
        // 检查帖子是否存在
        return postRepository.findById(postId)
                .filter(post -> !post.getDeleted())
                .map(post -> {
                    Comment comment = new Comment();
                    comment.setPostId(postId);
                    comment.setAuthorId(authorId);
                    comment.setAuthorName(authorName != null ? authorName : "用户" + authorId);
                    comment.setAuthorAvatar(authorAvatar);
                    comment.setContent(request.getContent());
                    comment.setParentId(request.getParentId());
                    comment.setReplyToUserId(request.getReplyToUserId());
                    comment.setReplyToUserName(request.getReplyToUserName());
                    comment.setCreateTime(LocalDateTime.now());
                    
                    Comment saved = commentRepository.save(comment);
                    
                    // 更新帖子评论数
                    post.setCommentCount(post.getCommentCount() + 1);
                    postRepository.save(post);
                    
                    log.info("评论发表成功: commentId={}, postId={}", saved.getId(), postId);
                    return saved;
                });
    }
    
    /**
     * 获取帖子评论（分页）
     */
    public Page<Comment> getPostComments(String postId, int page, int size) {
        return commentRepository.findByPostIdAndParentIdIsNullAndDeletedFalseOrderByCreateTimeDesc(
                postId, PageRequest.of(page, size));
    }
    
    /**
     * 获取评论的回复
     */
    public List<Comment> getCommentReplies(String commentId) {
        return commentRepository.findByParentIdAndDeletedFalseOrderByCreateTimeAsc(commentId);
    }
    
    /**
     * 删除评论（软删除）
     */
    public boolean deleteComment(String commentId, Long authorId) {
        return commentRepository.findById(commentId)
                .filter(comment -> comment.getAuthorId().equals(authorId) && !comment.getDeleted())
                .map(comment -> {
                    comment.setDeleted(true);
                    commentRepository.save(comment);
                    
                    // 更新帖子评论数
                    postRepository.findById(comment.getPostId()).ifPresent(post -> {
                        post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
                        postRepository.save(post);
                    });
                    
                    log.info("评论删除成功: commentId={}", commentId);
                    return true;
                })
                .orElse(false);
    }
    
    /**
     * 评论点赞/取消点赞
     */
    public boolean toggleCommentLike(String commentId, Long userId) {
        return commentRepository.findById(commentId)
                .filter(comment -> !comment.getDeleted())
                .map(comment -> {
                    if (comment.getLikedUserIds().contains(userId)) {
                        comment.getLikedUserIds().remove(userId);
                        comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
                    } else {
                        comment.getLikedUserIds().add(userId);
                        comment.setLikeCount(comment.getLikeCount() + 1);
                    }
                    commentRepository.save(comment);
                    return true;
                })
                .orElse(false);
    }
}
