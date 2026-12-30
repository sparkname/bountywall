package com.lin.bountywallet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lin.bountywallet.entity.UserBalance;
import com.lin.bountywallet.entity.WalletTransaction;
import com.lin.bountywallet.enums.TransactionType;
import com.lin.bountywallet.mapper.UserBalanceMapper;
import com.lin.bountywallet.mapper.WalletTransactionMapper;
import com.lin.bountywallet.service.WalletService;
import io.seata.core.context.RootContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包服务实现类
 */
@Slf4j
@Service
public class WalletServiceImpl implements WalletService {
    
    @Autowired
    private UserBalanceMapper userBalanceMapper;
    
    @Autowired
    private WalletTransactionMapper transactionMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void depositForTask(Long userId, BigDecimal amount, Long taskId) {
        log.info("托管扣款开始，userId: {}, amount: {}, taskId: {}, XID: {}", 
                userId, amount, taskId, RootContext.getXID());
        
        // 扣款
        int rows = userBalanceMapper.deductBalance(userId, amount);
        if (rows == 0) {
            throw new RuntimeException("余额不足或用户不存在");
        }
        
        // 记录交易
        WalletTransaction transaction = new WalletTransaction();
        transaction.setUserId(userId);
        transaction.setAmount(amount);
        transaction.setType(TransactionType.DEPOSIT.getCode());
        transaction.setTaskId(taskId);
        transaction.setStatus(1);
        transaction.setCreateTime(LocalDateTime.now());
        transaction.setRemark("任务发布托管");
        transactionMapper.insert(transaction);
        
        log.info("托管扣款成功，userId: {}, amount: {}", userId, amount);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleTask(Long publisherId, Long hunterId, BigDecimal amount, Long taskId) {
        log.info("任务结算开始，publisherId: {}, hunterId: {}, amount: {}, taskId: {}, XID: {}", 
                publisherId, hunterId, amount, taskId, RootContext.getXID());
        
        // 1. 解冻发布者资金
        int rows1 = userBalanceMapper.unfreezeBalance(publisherId, amount);
        if (rows1 == 0) {
            throw new RuntimeException("解冻失败，发布者冻结余额不足");
        }
        
        // 2. 打款给接单人
        int rows2 = userBalanceMapper.addBalance(hunterId, amount);
        if (rows2 == 0) {
            throw new RuntimeException("打款失败，接单人账户异常");
        }
        
        // 3. 记录交易（接单人入账）
        WalletTransaction transaction = new WalletTransaction();
        transaction.setUserId(hunterId);
        transaction.setAmount(amount);
        transaction.setType(TransactionType.EARN.getCode());
        transaction.setTaskId(taskId);
        transaction.setStatus(1);
        transaction.setCreateTime(LocalDateTime.now());
        transaction.setRemark("任务完成入账");
        transactionMapper.insert(transaction);
        
        log.info("任务结算成功，publisherId: {}, hunterId: {}, amount: {}", 
                publisherId, hunterId, amount);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundForTask(Long userId, BigDecimal amount, Long taskId) {
        log.info("退款开始，userId: {}, amount: {}, taskId: {}, XID: {}", 
                userId, amount, taskId, RootContext.getXID());
        
        // 解冻并返还
        int rows = userBalanceMapper.refundBalance(userId, amount);
        if (rows == 0) {
            throw new RuntimeException("退款失败，冻结余额不足");
        }
        
        // 记录交易
        WalletTransaction transaction = new WalletTransaction();
        transaction.setUserId(userId);
        transaction.setAmount(amount);
        transaction.setType(TransactionType.REFUND.getCode());
        transaction.setTaskId(taskId);
        transaction.setStatus(1);
        transaction.setCreateTime(LocalDateTime.now());
        transaction.setRemark("任务取消退款");
        transactionMapper.insert(transaction);
        
        log.info("退款成功，userId: {}, amount: {}", userId, amount);
    }
    
    @Override
    public UserBalance getUserBalance(Long userId) {
        LambdaQueryWrapper<UserBalance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserBalance::getUserId, userId);
        return userBalanceMapper.selectOne(queryWrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void simulateException() {
        log.error("模拟异常，触发分布式事务回滚，XID: {}", RootContext.getXID());
        throw new RuntimeException("模拟钱包服务异常，测试分布式事务回滚");
    }
}
