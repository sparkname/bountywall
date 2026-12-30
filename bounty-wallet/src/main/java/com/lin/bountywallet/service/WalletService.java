package com.lin.bountywallet.service;

import com.lin.bountywallet.entity.UserBalance;

import java.math.BigDecimal;

/**
 * 钱包服务接口
 */
public interface WalletService {
    
    /**
     * 托管扣款（发布任务时）
     * 从发布者余额中扣除并冻结
     * 
     * @param userId 用户ID
     * @param amount 金额
     * @param taskId 任务ID
     */
    void depositForTask(Long userId, BigDecimal amount, Long taskId);
    
    /**
     * 任务结算（任务完成时）
     * 解冻发布者资金并打款给接单人
     * 
     * @param publisherId 发布者ID
     * @param hunterId 接单人ID
     * @param amount 金额
     * @param taskId 任务ID
     */
    void settleTask(Long publisherId, Long hunterId, BigDecimal amount, Long taskId);
    
    /**
     * 退款（任务取消时）
     * 解冻并返还给发布者
     * 
     * @param userId 用户ID
     * @param amount 金额
     * @param taskId 任务ID
     */
    void refundForTask(Long userId, BigDecimal amount, Long taskId);
    
    /**
     * 查询用户余额
     * 
     * @param userId 用户ID
     * @return 用户余额信息
     */
    UserBalance getUserBalance(Long userId);
    
    /**
     * 模拟异常（用于测试分布式事务回滚）
     */
    void simulateException();
}
