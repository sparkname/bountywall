package com.lin.bountytask.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 任务抢单消息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskGrabbedMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 任务ID
     */
    private Long taskId;
    
    /**
     * 接单人ID
     */
    private Long hunterId;
    
    /**
     * 抢单时间戳
     */
    private Long grabTime;
    
    /**
     * 消息ID（用于幂等性）
     */
    private String messageId;
}
