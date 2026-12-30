package com.lin.bountytask.service.impl;

import com.lin.bountytask.entity.Task;
import com.lin.bountytask.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存服务实现类
 */
@Slf4j
@Service
public class RedisServiceImpl implements RedisService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private DefaultRedisScript<Long> grabTaskScript;
    
    private static final String TASK_KEY_PREFIX = "task:";
    private static final long TASK_CACHE_EXPIRE = 24; // 缓存过期时间（小时）
    
    @Override
    public void preHeatTask(Task task) {
        String taskKey = TASK_KEY_PREFIX + task.getId();
        
        // 构建任务缓存数据
        Map<String, Object> taskData = new HashMap<>();
        taskData.put("id", task.getId().toString());
        taskData.put("publisherId", task.getPublisherId().toString());
        taskData.put("title", task.getTitle());
        taskData.put("bounty", task.getBounty().toString());
        taskData.put("status", task.getStatus().toString());
        taskData.put("hunterId", task.getHunterId() != null ? task.getHunterId().toString() : "");
        
        // 存储到 Redis Hash 结构
        redisTemplate.opsForHash().putAll(taskKey, taskData);
        
        // 设置过期时间
        redisTemplate.expire(taskKey, TASK_CACHE_EXPIRE, TimeUnit.HOURS);
        
        log.info("任务预热成功，taskId: {}, status: {}", task.getId(), task.getStatus());
    }
    
    @Override
    public boolean grabTask(Long taskId, Long hunterId) {
        String taskKey = TASK_KEY_PREFIX + taskId;
        String grabTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        try {
            // 执行 Lua 脚本实现原子性抢单
            Long result = redisTemplate.execute(
                    grabTaskScript,
                    Collections.singletonList(taskKey),
                    hunterId.toString(),
                    grabTime
            );
            
            boolean success = result != null && result == 1L;
            
            if (success) {
                log.info("Redis 抢单成功，taskId: {}, hunterId: {}", taskId, hunterId);
            } else {
                log.warn("Redis 抢单失败，taskId: {}, hunterId: {}", taskId, hunterId);
            }
            
            return success;
            
        } catch (Exception e) {
            log.error("Redis 抢单异常，taskId: {}, hunterId: {}", taskId, hunterId, e);
            return false;
        }
    }
    
    @Override
    public String getTaskStatus(Long taskId) {
        String taskKey = TASK_KEY_PREFIX + taskId;
        Object status = redisTemplate.opsForHash().get(taskKey, "status");
        return status != null ? status.toString() : null;
    }
    
    @Override
    public void deleteTask(Long taskId) {
        String taskKey = TASK_KEY_PREFIX + taskId;
        redisTemplate.delete(taskKey);
        log.info("删除任务缓存，taskId: {}", taskId);
    }
    
    @Override
    public boolean existsTask(Long taskId) {
        String taskKey = TASK_KEY_PREFIX + taskId;
        Boolean exists = redisTemplate.hasKey(taskKey);
        return exists != null && exists;
    }
}
