package com.lin.bountytask.mq;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * RocketMQ 消息生产者
 */
@Slf4j
@Component
@ConditionalOnBean(RocketMQTemplate.class)
public class TaskMessageProducer {
    
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    
    /**
     * 任务抢单主题
     */
    public static final String TOPIC_TASK_GRABBED = "TASK_GRABBED";
    
    /**
     * 发送任务抢单消息
     * 
     * @param taskId 任务ID
     * @param hunterId 接单人ID
     */
    public void sendTaskGrabbedMessage(Long taskId, Long hunterId) {
        try {
            // 构建消息
            TaskGrabbedMessage message = new TaskGrabbedMessage();
            message.setTaskId(taskId);
            message.setHunterId(hunterId);
            message.setGrabTime(System.currentTimeMillis());
            message.setMessageId(UUID.randomUUID().toString());
            
            // 发送消息
            rocketMQTemplate.convertAndSend(TOPIC_TASK_GRABBED, JSON.toJSONString(message));
            
            log.info("发送抢单消息成功，taskId: {}, hunterId: {}, messageId: {}", 
                    taskId, hunterId, message.getMessageId());
            
        } catch (Exception e) {
            log.error("发送抢单消息失败，taskId: {}, hunterId: {}", taskId, hunterId, e);
            throw new RuntimeException("发送消息失败", e);
        }
    }
}
