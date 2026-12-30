package com.lin.bountytask.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 发布任务请求DTO
 */
@Data
public class TaskPublishRequest {
    
    /**
     * 任务标题
     */
    private String title;
    
    /**
     * 任务描述
     */
    private String description;
    
    /**
     * 赏金金额
     */
    private BigDecimal bounty;
    
    /**
     * 截止时间
     */
    private LocalDateTime deadline;
}
