package com.lin.bountywallet.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易类型枚举
 */
@Getter
@AllArgsConstructor
public enum TransactionType {
    
    /**
     * 托管扣款（发布任务时扣除发布者余额）
     */
    DEPOSIT("DEPOSIT", "托管扣款"),
    
    /**
     * 入账（任务完成后打款给接单人）
     */
    EARN("EARN", "入账"),
    
    /**
     * 退款（任务取消时退还给发布者）
     */
    REFUND("REFUND", "退款");
    
    private final String code;
    private final String description;
}
