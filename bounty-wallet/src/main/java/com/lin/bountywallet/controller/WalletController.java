package com.lin.bountywallet.controller;

import com.lin.bountywallet.dto.Result;
import com.lin.bountywallet.entity.UserBalance;
import com.lin.bountywallet.service.WalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 钱包控制器
 */
@Slf4j
@RestController
@RequestMapping("/wallet")
public class WalletController {
    
    @Autowired
    private WalletService walletService;
    
    /**
     * 托管扣款（发布任务时调用）
     */
    @PostMapping("/deposit")
    public Result<Void> deposit(
            @RequestParam Long userId,
            @RequestParam BigDecimal amount,
            @RequestParam Long taskId
    ) {
        try {
            walletService.depositForTask(userId, amount, taskId);
            return Result.success();
        } catch (Exception e) {
            log.error("托管扣款失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 任务结算（任务完成时调用）
     * 由 Task 服务通过 Feign 调用
     */
    @PostMapping("/settle")
    public Result<Void> settle(
            @RequestParam Long publisherId,
            @RequestParam Long hunterId,
            @RequestParam BigDecimal amount,
            @RequestParam Long taskId,
            @RequestParam(required = false, defaultValue = "false") Boolean simulateError
    ) {
        try {
            // 模拟异常，测试分布式事务回滚
            if (simulateError != null && simulateError) {
                walletService.simulateException();
            }
            
            walletService.settleTask(publisherId, hunterId, amount, taskId);
            return Result.success();
        } catch (Exception e) {
            log.error("任务结算失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 退款（任务取消时调用）
     */
    @PostMapping("/refund")
    public Result<Void> refund(
            @RequestParam Long userId,
            @RequestParam BigDecimal amount,
            @RequestParam Long taskId
    ) {
        try {
            walletService.refundForTask(userId, amount, taskId);
            return Result.success();
        } catch (Exception e) {
            log.error("退款失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询用户余额
     */
    @GetMapping("/balance/{userId}")
    public Result<UserBalance> getBalance(@PathVariable Long userId) {
        UserBalance balance = walletService.getUserBalance(userId);
        if (balance != null) {
            return Result.success(balance);
        }
        return Result.error("用户余额不存在");
    }
}
