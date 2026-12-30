package com.lin.bountywallet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lin.bountywallet.entity.UserBalance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

/**
 * 用户余额Mapper接口
 */
@Mapper
public interface UserBalanceMapper extends BaseMapper<UserBalance> {
    
    /**
     * 扣款（托管）
     * 
     * @param userId 用户ID
     * @param amount 金额
     * @return 影响行数
     */
    @Update("UPDATE user_balance SET balance = balance - #{amount}, " +
            "frozen_balance = frozen_balance + #{amount}, " +
            "total_expense = total_expense + #{amount} " +
            "WHERE user_id = #{userId} AND balance >= #{amount}")
    int deductBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
    
    /**
     * 解冻并打款给接单人
     * 
     * @param publisherId 发布者ID（从冻结余额扣除）
     * @param hunterId 接单人ID（增加可用余额）
     * @param amount 金额
     * @return 影响行数
     */
    @Update("UPDATE user_balance SET frozen_balance = frozen_balance - #{amount} " +
            "WHERE user_id = #{publisherId} AND frozen_balance >= #{amount}")
    int unfreezeBalance(@Param("publisherId") Long publisherId, @Param("amount") BigDecimal amount);
    
    /**
     * 增加余额
     * 
     * @param userId 用户ID
     * @param amount 金额
     * @return 影响行数
     */
    @Update("UPDATE user_balance SET balance = balance + #{amount}, " +
            "total_income = total_income + #{amount} " +
            "WHERE user_id = #{userId}")
    int addBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
    
    /**
     * 退款（解冻并返还可用余额）
     * 
     * @param userId 用户ID
     * @param amount 金额
     * @return 影响行数
     */
    @Update("UPDATE user_balance SET balance = balance + #{amount}, " +
            "frozen_balance = frozen_balance - #{amount} " +
            "WHERE user_id = #{userId} AND frozen_balance >= #{amount}")
    int refundBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}
