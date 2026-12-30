package com.lin.bountytask.mq;

import com.alibaba.fastjson2.JSON;
import com.lin.bountytask.entity.Task;
import com.lin.bountytask.enums.TaskStatus;
import com.lin.bountytask.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * RocketMQ 消息消费者
 * 监听任务抢单消息，持久化到 MySQL
 */
@Slf4j
@Component
@ConditionalOnBean(RocketMQTemplate.class)
@RocketMQMessageListener(
        topic = TaskMessageProducer.TOPIC_TASK_GRABBED,
        consumerGroup = "bounty-task-consumer-group"
)
public class TaskMessageConsumer implements RocketMQListener<String> {
    
    @Autowired
    private TaskService taskService;
    
    @Override
    public void onMessage(String message) {
        try {
            log.info("收到抢单消息: {}", message);
            
            // 解析消息
            TaskGrabbedMessage grabbedMessage = JSON.parseObject(message, TaskGrabbedMessage.class);
            
            // 查询任务
            Task task = taskService.getById(grabbedMessage.getTaskId());
            if (task == null) {
                log.error("任务不存在，taskId: {}", grabbedMessage.getTaskId());
                return;
            }
            
            // 幂等性检查：如果任务已经不是待抢状态，说明已经处理过
            if (!TaskStatus.WAITING.getCode().equals(task.getStatus())) {
                log.warn("任务状态不是待抢单，可能重复消费，taskId: {}, status: {}", 
                        task.getId(), task.getStatus());
                return;
            }
            
            // 更新任务状态到数据库（最终一致性）
            task.setHunterId(grabbedMessage.getHunterId());
            task.setStatus(TaskStatus.IN_PROGRESS.getCode());
            task.setUpdateTime(LocalDateTime.now());
            
            boolean success = taskService.updateById(task);
            
            if (success) {
                log.info("抢单消息处理成功，已持久化到MySQL，taskId: {}, hunterId: {}", 
                        task.getId(), grabbedMessage.getHunterId());
            } else {
                log.error("更新数据库失败，taskId: {}, hunterId: {}", 
                        task.getId(), grabbedMessage.getHunterId());
            }
            
        } catch (Exception e) {
            log.error("消费抢单消息异常: {}", message, e);
            // 抛出异常，触发消息重试
            throw new RuntimeException("消费消息失败", e);
        }
    }
}
