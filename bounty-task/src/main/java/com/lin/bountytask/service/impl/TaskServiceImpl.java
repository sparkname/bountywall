package com.lin.bountytask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lin.bountytask.dto.Result;
import com.lin.bountytask.dto.TaskPublishRequest;
import com.lin.bountytask.entity.Task;
import com.lin.bountytask.enums.TaskStatus;
import com.lin.bountytask.feign.WalletFeignClient;
import com.lin.bountytask.mapper.TaskMapper;
import com.lin.bountytask.service.TaskService;
import io.seata.core.context.RootContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务服务实现类
 */
@Slf4j
@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {
    
    @Autowired
    private WalletFeignClient walletFeignClient;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Task publishTask(Long publisherId, TaskPublishRequest request, String imageUrl) {
        // 参数校验
        if (publisherId == null) {
            throw new RuntimeException("发布者ID不能为空");
        }
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new RuntimeException("任务标题不能为空");
        }
        if (request.getBounty() == null || request.getBounty().doubleValue() <= 0) {
            throw new RuntimeException("赏金金额必须大于0");
        }
        
        // 创建任务
        Task task = new Task();
        task.setPublisherId(publisherId);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setBounty(request.getBounty());
        task.setDeadline(request.getDeadline());
        task.setStatus(TaskStatus.WAITING.getCode());
        task.setImageUrl(imageUrl);
        task.setCreateTime(LocalDateTime.now());
        
        // 保存到数据库
        this.save(task);
        
        log.info("任务发布成功，任务ID: {}, 发布者ID: {}", task.getId(), publisherId);
        return task;
    }
    
    @Override
    public List<Task> getWaitingTasks() {
        LambdaQueryWrapper<Task> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Task::getStatus, TaskStatus.WAITING.getCode());
        queryWrapper.orderByDesc(Task::getCreateTime);
        return this.list(queryWrapper);
    }
    
    @Override
    public List<Task> getMyPublishedTasks(Long publisherId) {
        LambdaQueryWrapper<Task> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Task::getPublisherId, publisherId);
        queryWrapper.orderByDesc(Task::getCreateTime);
        return this.list(queryWrapper);
    }
    
    @Override
    public List<Task> getMyTakenTasks(Long hunterId) {
        LambdaQueryWrapper<Task> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Task::getHunterId, hunterId);
        queryWrapper.orderByDesc(Task::getCreateTime);
        return this.list(queryWrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean takeTask(Long taskId, Long hunterId) {
        // 查询任务
        Task task = this.getById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        
        // 检查任务状态
        if (!TaskStatus.WAITING.getCode().equals(task.getStatus())) {
            throw new RuntimeException("任务状态不允许抢单");
        }
        
        // 检查是否已过截止时间
        if (task.getDeadline() != null && LocalDateTime.now().isAfter(task.getDeadline())) {
            throw new RuntimeException("任务已过期");
        }
        
        // 更新任务状态
        task.setHunterId(hunterId);
        task.setStatus(TaskStatus.IN_PROGRESS.getCode());
        task.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(task);
        if (success) {
            log.info("抢单成功，任务ID: {}, 接单人ID: {}", taskId, hunterId);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelTask(Long taskId, Long publisherId) {
        // 查询任务
        Task task = this.getById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        
        // 校验发布者
        if (!task.getPublisherId().equals(publisherId)) {
            throw new RuntimeException("只有发布者才能取消任务");
        }
        
        // 检查任务状态（只有待抢单状态才能取消）
        if (!TaskStatus.WAITING.getCode().equals(task.getStatus())) {
            throw new RuntimeException("任务已被接取，无法取消");
        }
        
        // 更新任务状态
        boolean success = this.updateById(task);
        if (success) {
            log.info("任务取消成功，任务ID: {}, 发布者ID: {}", taskId, publisherId);
        }
        return success;
    }
    
    /**
     * 完成任务并结算 - Seata 分布式事务
     * 演示场景：当钱包服务抛出异常时，任务状态更新会回滚
     */
    @Override
    @GlobalTransactional(name = "complete-task-settlement", rollbackFor = Exception.class)
    public boolean completeTask(Long taskId, Long publisherId, Boolean simulateError) {
        String xid = RootContext.getXID();
        log.info("========== 开始分布式事务 ==========");
        log.info("全局事务 XID: {}", xid);
        log.info("任务ID: {}, 发布者ID: {}, 模拟异常: {}", taskId, publisherId, simulateError);
        
        try {
            // 1. 查询任务
            Task task = this.getById(taskId);
            if (task == null) {
                throw new RuntimeException("任务不存在");
            }
            
            // 2. 校验发布者
            if (!task.getPublisherId().equals(publisherId)) {
                throw new RuntimeException("只有发布者才能完成任务");
            }
            
            // 3. 检查任务状态（只有进行中才能完成）
            if (!TaskStatus.IN_PROGRESS.getCode().equals(task.getStatus())) {
                throw new RuntimeException("任务状态不正确，无法完成");
            }
            
            // 4. 检查是否有接单人
            if (task.getHunterId() == null) {
                throw new RuntimeException("任务未被接取");
            }
            
            log.info("第1步：准备更新任务状态为已完成");
            
            // 5. 更新任务状态为已完成
            task.setStatus(TaskStatus.COMPLETED.getCode());
            task.setUpdateTime(LocalDateTime.now());
            boolean updateSuccess = this.updateById(task);
            
            if (!updateSuccess) {
                throw new RuntimeException("更新任务状态失败");
            }
            
            log.info("第1步：任务状态已更新为COMPLETED，任务ID: {}", taskId);
            log.info("第2步：准备调用钱包服务进行结算");
            log.info("结算参数 - 发布者: {}, 接单者: {}, 金额: {}, 模拟异常: {}", 
                    task.getPublisherId(), task.getHunterId(), task.getBounty(), simulateError);
            
            // 6. 远程调用钱包服务进行结算（这里可能抛出异常）
            Result<Void> settleResult = walletFeignClient.settleTask(
                    task.getPublisherId(),
                    task.getHunterId(),
                    task.getBounty(),
                    taskId,
                    simulateError
            );
            
            // 7. 检查结算结果
            if (settleResult == null || settleResult.getCode() != 200) {
                String errorMsg = settleResult != null ? settleResult.getMessage() : "钱包服务调用失败";
                log.error("第2步：钱包服务返回失败: {}", errorMsg);
                throw new RuntimeException("钱包结算失败: " + errorMsg);
            }
            
            log.info("第2步：钱包服务调用成功");
            log.info("========== 分布式事务提交 ==========");
            log.info("任务完成并结算成功，任务ID: {}, XID: {}", taskId, xid);
            
            return true;
            
        } catch (Exception e) {
            log.error("========== 分布式事务回滚 ==========");
            log.error("任务完成失败,触发 Seata 全局回滚");
            log.error("XID: {}, 异常信息: {}", xid, e.getMessage());
            log.error("预期结果:任务状态将回滚到 IN_PROGRESS,钱包操作也会回滚");
            throw e;
        }
    }
}
