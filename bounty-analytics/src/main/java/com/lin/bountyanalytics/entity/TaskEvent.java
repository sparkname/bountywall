package com.lin.bountyanalytics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 任务事件实体
 * 用于记录任务生命周期的所有事件
 */
@Data
@TableName("task_event")
public class TaskEvent {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 事件类型：VIEW(浏览), GRAB(抢单), COMPLETE(完成), RATE(评价), CANCEL(取消)
     */
    private String eventType;
    
    /**
     * 任务ID
     */
    private Long taskId;
    
    /**
     * 用户ID（操作人）
     */
    private Long userId;
    
    /**
     * 用户类型：PUBLISHER(发布者), HUNTER(猎人)
     */
    private String userType;
    
    /**
     * 任务赏金
     */
    private BigDecimal bounty;
    
    /**
     * 纬度
     */
    private Double latitude;
    
    /**
     * 经度
     */
    private Double longitude;
    
    /**
     * 地点描述
     */
    private String location;
    
    /**
     * 事件时间
     */
    private LocalDateTime eventTime;
    
    /**
     * 事件日期（用于分区）
     */
    private String eventDate;
    
    /**
     * 额外数据（JSON格式）
     */
    private String extraData;
}
