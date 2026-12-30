package com.lin.bountytask.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lin.bountytask.dto.TaskPublishRequest;
import com.lin.bountytask.entity.Task;

import java.util.List;

/**
 * 任务服务接口
 */
public interface TaskService extends IService<Task> {
    
    /**
     * 发布任务
     * 
     * @param publisherId 发布者ID
     * @param request 任务发布请求
     * @param imageUrl 任务图片URL（可选）
     * @return 发布的任务
     */
    Task publishTask(Long publisherId, TaskPublishRequest request, String imageUrl);
    
    /**
     * 查询待抢单任务列表
     * 
     * @return 待抢单任务列表
     */
    List<Task> getWaitingTasks();
    
    /**
     * 查询我发布的任务
     * 
     * @param publisherId 发布者ID
     * @return 任务列表
     */
    List<Task> getMyPublishedTasks(Long publisherId);
    
    /**
     * 查询我接取的任务
     * 
     * @param hunterId 接单人ID
     * @return 任务列表
     */
    List<Task> getMyTakenTasks(Long hunterId);
    
    /**
     * 抢单（接取任务）
     * 
     * @param taskId 任务ID
     * @param hunterId 接单人ID
     * @return 是否抢单成功
     */
    boolean takeTask(Long taskId, Long hunterId);
    
    /**
     * 取消任务
     * 
     * @param taskId 任务ID
     * @param publisherId 发布者ID
     * @return 是否取消成功
     */
    boolean cancelTask(Long taskId, Long publisherId);
    
    /**
     * 完成任务并结算（Seata 分布式事务）
     * 
     * @param taskId 任务ID
     * @param publisherId 发布者ID
     * @param simulateError 是否模拟异常（测试回滚用）
     * @return 是否结算成功
     */
    boolean completeTask(Long taskId, Long publisherId, Boolean simulateError);
}
