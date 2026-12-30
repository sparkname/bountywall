package com.lin.bountycircle.service;

import com.lin.bountycircle.document.Post;
import com.lin.bountycircle.enums.PostCategory;
import com.lin.bountycircle.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.TextQuery;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 搜索服务
 * 注：完整版需要集成 Elasticsearch 实现全文检索
 * 当前版本使用 MongoDB 的正则匹配作为简化实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {
    
    private final MongoTemplate mongoTemplate;
    private final PostRepository postRepository;
    
    /**
     * 搜索帖子
     * 支持标题、内容、标签的模糊匹配
     */
    public Page<Post> searchPosts(String keyword, PostCategory category, int page, int size) {
        Query query = new Query();
        
        // 基础条件：未删除
        query.addCriteria(Criteria.where("deleted").is(false));
        
        // 分类过滤
        if (category != null) {
            query.addCriteria(Criteria.where("category").is(category));
        }
        
        // 关键词搜索（标题、内容、标签）
        if (keyword != null && !keyword.trim().isEmpty()) {
            Pattern pattern = Pattern.compile(keyword, Pattern.CASE_INSENSITIVE);
            query.addCriteria(new Criteria().orOperator(
                    Criteria.where("title").regex(pattern),
                    Criteria.where("content").regex(pattern),
                    Criteria.where("tags").regex(pattern),
                    Criteria.where("location").regex(pattern)
            ));
        }
        
        // 分页
        long total = mongoTemplate.count(query, Post.class);
        query.skip((long) page * size).limit(size);
        
        // 排序：置顶优先，然后按时间倒序
        query.with(org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Order.desc("isTop"),
                org.springframework.data.domain.Sort.Order.desc("createTime")
        ));
        
        List<Post> posts = mongoTemplate.find(query, Post.class);
        
        log.info("搜索帖子: keyword={}, category={}, 结果数={}", keyword, category, posts.size());
        
        return new PageImpl<>(posts, PageRequest.of(page, size), total);
    }
    
    /**
     * 搜索用户发布的帖子
     */
    public Page<Post> searchUserPosts(Long authorId, String keyword, int page, int size) {
        Query query = new Query();
        
        query.addCriteria(Criteria.where("deleted").is(false));
        query.addCriteria(Criteria.where("authorId").is(authorId));
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            Pattern pattern = Pattern.compile(keyword, Pattern.CASE_INSENSITIVE);
            query.addCriteria(new Criteria().orOperator(
                    Criteria.where("title").regex(pattern),
                    Criteria.where("content").regex(pattern)
            ));
        }
        
        long total = mongoTemplate.count(query, Post.class);
        query.skip((long) page * size).limit(size);
        query.with(org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Order.desc("createTime")
        ));
        
        List<Post> posts = mongoTemplate.find(query, Post.class);
        
        return new PageImpl<>(posts, PageRequest.of(page, size), total);
    }
    
    /**
     * 获取热门标签
     */
    public List<String> getHotTags(int limit) {
        // 简化实现：返回预定义的热门标签
        // 完整版应该聚合统计标签使用频率
        return List.of(
                "快递", "外卖", "食堂", "图书馆", "宿舍",
                "校门", "操场", "教学楼", "失物招领", "求助"
        );
    }
}
