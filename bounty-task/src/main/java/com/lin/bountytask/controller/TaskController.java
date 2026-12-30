package com.lin.bountytask.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.lin.bountytask.dto.Result;
import com.lin.bountytask.dto.TaskPublishRequest;
import com.lin.bountytask.entity.Task;
import com.lin.bountytask.mq.TaskMessageProducer;
import com.lin.bountytask.service.OSSService;
import com.lin.bountytask.service.RedisService;
import com.lin.bountytask.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 任务控制器
 * 集成高并发抢单功能
 */
@Slf4j
@RestController
@RequestMapping("/tasks")
public class TaskController {
    
    @Autowired
    private TaskService taskService;
    
    @Autowired
    private OSSService ossService;
    
    @Autowired
    private RedisService redisService;
    
    @Autowired(required = false)
    private TaskMessageProducer messageProducer;
    
    /**
     * 发布任务（支持文件上传）
     * 使用 multipart/form-data 格式
     */
    @PostMapping
    public Result<Task> publishTask(
            @RequestHeader("X-User-Id") Long publisherId,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("bounty") String bounty,
            @RequestParam(value = "deadline", required = false) String deadline,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        try {
            // 构建请求对象
            TaskPublishRequest request = new TaskPublishRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setBounty(new java.math.BigDecimal(bounty));
            if (deadline != null && !deadline.isEmpty()) {
                request.setDeadline(java.time.LocalDateTime.parse(deadline));
            }
            
            // 上传图片（如果有）
            String imageUrl = null;
            if (image != null && !image.isEmpty()) {
                imageUrl = ossService.uploadFile(image);
                log.info("任务图片上传成功，URL: {}", imageUrl);
            }
            
            // 发布任务
            Task task = taskService.publishTask(publisherId, request, imageUrl);
            
            // 预热到 Redis
            redisService.preHeatTask(task);
            log.info("任务预热到Redis成功，taskId: {}", task.getId());
            
            return Result.success(task);
            
        } catch (Exception e) {
            log.error("发布任务失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 发布任务（JSON格式，不包含文件）
     */
    @PostMapping("/json")
    public Result<Task> publishTaskJson(
            @RequestHeader("X-User-Id") Long publisherId,
            @RequestBody TaskPublishRequest request
    ) {
        try {
            Task task = taskService.publishTask(publisherId, request, null);
            
            // 预热到 Redis
            redisService.preHeatTask(task);
            log.info("任务预热到Redis成功，taskId: {}", task.getId());
            
            return Result.success(task);
        } catch (Exception e) {
            log.error("发布任务失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 高并发抢单接口（核心）
     * 使用 Sentinel 限流 + Redis 原子操作 + RocketMQ 异步
     * 
     * @SentinelResource 配置流控规则
     * - value: 资源名称
     * - blockHandler: 限流/降级处理方法
     */
    @PostMapping("/{id}/grab")
    @SentinelResource(
            value = "grabTask",
            blockHandler = "grabTaskBlockHandler"
    )
    public Result<Void> grabTask(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long hunterId
    ) {
        try {
            // 1. 检查任务是否存在于 Redis
            if (!redisService.existsTask(id)) {
                return Result.error("任务不存在或已过期");
            }
            
            // 2. Redis 原子性抢单（Lua 脚本）
            boolean grabbed = redisService.grabTask(id, hunterId);
            
            if (!grabbed) {
                return Result.error("抢单失败，任务可能已被抢走");
            }
            
            // 3. 发送 MQ 消息异步持久化（如果 RocketMQ 可用）
            if (messageProducer != null) {
                messageProducer.sendTaskGrabbedMessage(id, hunterId);
            } else {
                log.warn("RocketMQ 不可用，跳过消息发送");
            }
            
            log.info("抢单成功，taskId: {}, hunterId: {}", id, hunterId);
            return Result.success();
            
        } catch (Exception e) {
            log.error("抢单异常，taskId: {}, hunterId: {}", id, hunterId, e);
            return Result.error("系统繁忙，请稍后再试");
        }
    }
    
    /**
     * Sentinel 限流/降级处理方法
     * 当触发流控规则时调用此方法
     */
    public Result<Void> grabTaskBlockHandler(Long id, Long hunterId, BlockException ex) {
        log.warn("抢单接口被限流，taskId: {}, hunterId: {}", id, hunterId);
        return Result.error(429, "哎呀，太火爆了！请稍后再试");
    }
    
    /**
     * 上传任务图片
     */
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = ossService.uploadFile(file);
            return Result.success(imageUrl);
        } catch (Exception e) {
            log.error("图片上传失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询待抢单任务列表
     */
    @GetMapping("/waiting")
    public Result<List<Task>> getWaitingTasks() {
        List<Task> tasks = taskService.getWaitingTasks();
        return Result.success(tasks);
    }
    
    /**
     * 查询我发布的任务
     */
    @GetMapping("/published")
    public Result<List<Task>> getMyPublishedTasks(@RequestHeader("X-User-Id") Long publisherId) {
        List<Task> tasks = taskService.getMyPublishedTasks(publisherId);
        return Result.success(tasks);
    }
    
    /**
     * 查询我接取的任务
     */
    @GetMapping("/taken")
    public Result<List<Task>> getMyTakenTasks(@RequestHeader("X-User-Id") Long hunterId) {
        List<Task> tasks = taskService.getMyTakenTasks(hunterId);
        return Result.success(tasks);
    }
    
    /**
     * 根据ID查询任务详情
     */
    @GetMapping("/{id}")
    public Result<Task> getTaskById(@PathVariable Long id) {
        Task task = taskService.getById(id);
        if (task != null) {
            return Result.success(task);
        }
        return Result.error("任务不存在");
    }
    
    /**
     * 取消任务
     */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelTask(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long publisherId
    ) {
        try {
            boolean success = taskService.cancelTask(id, publisherId);
            if (success) {
                // 删除 Redis 缓存
                redisService.deleteTask(id);
                return Result.success();
            }
            return Result.error("取消任务失败");
        } catch (Exception e) {
            log.error("取消任务失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 完成任务并结算（Seata 分布式事务）
     * 
     * @param id 任务ID
     * @param publisherId 发布者ID
     * @param simulateError 是否模拟异常（测试回滚）
     */
    @PostMapping("/{id}/complete")
    public Result<Void> completeTask(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long publisherId,
            @RequestParam(value = "simulateError", required = false, defaultValue = "false") Boolean simulateError
    ) {
        try {
            log.info("收到任务完成请求 - 任务ID: {}, 发布者ID: {}, 模拟异常: {}", id, publisherId, simulateError);
            
            boolean success = taskService.completeTask(id, publisherId, simulateError);
            if (success) {
                // 删除 Redis 缓存
                redisService.deleteTask(id);
                log.info("任务完成成功，已清理Redis缓存");
                return Result.success();
            }
            return Result.error("完成任务失败");
            
        } catch (Exception e) {
            log.error("完成任务失败，异常信息: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
}

