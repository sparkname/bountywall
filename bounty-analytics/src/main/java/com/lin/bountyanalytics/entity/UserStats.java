package com.lin.bountyanalytics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户统计实体
 * 用于存储用户画像的聚合数据
 */
@Data
@TableName("user_stats")
public class UserStats {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 发布任务数
     */
    private Integer publishCount = 0;
    
    /**
     * 接单数
     */
    private Integer grabCount = 0;
    
    /**
     * 完成任务数
     */
    private Integer completeCount = 0;
    
    /**
     * 累计发布赏金
     */
    private BigDecimal totalPublishBounty = BigDecimal.ZERO;
    
    /**
     * 累计赚取赏金
     */
    private BigDecimal totalEarnBounty = BigDecimal.ZERO;
    
    /**
     * 好评数
     */
    private Integer goodRateCount = 0;
    
    /**
     * 差评数
     */
    private Integer badRateCount = 0;
    
    /**
     * 用户画像类型：TYCOON(土豪), LIVER_KING(肝帝), BALANCED(均衡), BEGINNER(新手)
     */
    private String profileType;
    
    /**
     * 最后更新时间
     */
    private LocalDateTime updateTime;
}
