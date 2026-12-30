package com.lin.bountywallet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包交易记录实体类
 */
@Data
@TableName("wallet_transaction")
public class WalletTransaction {
    
    /**
     * 交易ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 金额
     */
    private BigDecimal amount;
    
    /**
     * 交易类型：DEPOSIT-托管扣款, EARN-入账, REFUND-退款
     */
    private String type;
    
    /**
     * 关联任务ID
     */
    private Long taskId;
    
    /**
     * 状态：0-失败, 1-成功
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 备注
     */
    private String remark;
}
