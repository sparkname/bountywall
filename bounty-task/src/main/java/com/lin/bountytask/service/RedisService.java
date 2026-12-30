package com.lin.bountytask.service;

import com.lin.bountytask.entity.Task;

/**
 * Redis 缓存服务接口
 */
public interface RedisService {
    
    /**
     * 任务预热到 Redis
     * 当任务发布时，将任务信息缓存到 Redis
     * 
     * @param task 任务对象
     */
    void preHeatTask(Task task);
    
    /**
     * 原子性抢单（使用 Lua 脚本）
     * 
     * @param taskId 任务ID
     * @param hunterId 接单人ID
     * @return true=抢单成功, false=抢单失败
     */
    boolean grabTask(Long taskId, Long hunterId);
    
    /**
     * 获取任务缓存信息
     * 
     * @param taskId 任务ID
     * @return 任务状态，null 表示不存在
     */
    String getTaskStatus(Long taskId);
    
    /**
     * 删除任务缓存
     * 
     * @param taskId 任务ID
     */
    void deleteTask(Long taskId);
    
    /**
     * 检查任务是否存在于缓存中
     * 
     * @param taskId 任务ID
     * @return true=存在, false=不存在
     */
    boolean existsTask(Long taskId);
}
