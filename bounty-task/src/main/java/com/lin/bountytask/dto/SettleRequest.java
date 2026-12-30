package com.lin.bountytask.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 结算请求 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SettleRequest {
    
    /**
     * 发布者 ID
     */
    private Long publisherId;
    
    /**
     * 接单者 ID
     */
    private Long hunterId;
    
    /**
     * 结算金额
     */
    private BigDecimal amount;
    
    /**
     * 任务 ID
     */
    private Long taskId;
    
    /**
     * 是否模拟错误（测试回滚用）
     */
    private Boolean simulateError;
}
