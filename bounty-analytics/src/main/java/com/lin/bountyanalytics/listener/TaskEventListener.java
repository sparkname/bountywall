package com.lin.bountyanalytics.listener;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.lin.bountyanalytics.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 任务事件消息监听器
 * 从 RocketMQ 接收任务相关事件并记录到分析库
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = "TASK_EVENT",
        consumerGroup = "bounty-analytics-consumer-group"
)
public class TaskEventListener implements RocketMQListener<String> {
    
    private final AnalyticsService analyticsService;
    
    @Override
    public void onMessage(String message) {
        log.info("收到任务事件消息: {}", message);
        
        try {
            JSONObject json = JSON.parseObject(message);
            
            String eventType = json.getString("eventType");
            Long taskId = json.getLong("taskId");
            Long userId = json.getLong("userId");
            String userType = json.getString("userType");
            BigDecimal bounty = json.getBigDecimal("bounty");
            Double latitude = json.getDouble("latitude");
            Double longitude = json.getDouble("longitude");
            String location = json.getString("location");
            
            analyticsService.recordEvent(
                    eventType, taskId, userId, userType,
                    bounty, latitude, longitude, location
            );
            
            log.info("任务事件处理成功: type={}, taskId={}", eventType, taskId);
            
        } catch (Exception e) {
            log.error("处理任务事件消息失败: {}", message, e);
        }
    }
}
