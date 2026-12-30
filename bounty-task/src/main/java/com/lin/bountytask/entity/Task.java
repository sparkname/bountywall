package com.lin.bountytask.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 任务实体类
 */
@Data
@TableName("task")
public class Task {
    
    /**
     * 任务ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 发布者ID
     */
    private Long publisherId;
    
    /**
     * 抢单者ID（接单人）
     */
    private Long hunterId;
    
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
     * 任务状态：0-待抢单, 1-进行中, 2-待验收, 3-已完成, -1-已取消
     */
    private Integer status;
    
    /**
     * 任务附图URL
     */
    private String imageUrl;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 截止时间
     */
    private LocalDateTime deadline;
}
