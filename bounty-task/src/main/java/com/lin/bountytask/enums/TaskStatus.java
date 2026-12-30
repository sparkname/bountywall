package com.lin.bountytask.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务状态枚举
 */
@Getter
@AllArgsConstructor
public enum TaskStatus {
    
    /**
     * 待抢单
     */
    WAITING(0, "待抢单"),
    
    /**
     * 进行中
     */
    IN_PROGRESS(1, "进行中"),
    
    /**
     * 待验收
     */
    PENDING_ACCEPTANCE(2, "待验收"),
    
    /**
     * 已完成
     */
    COMPLETED(3, "已完成"),
    
    /**
     * 已取消
     */
    CANCELLED(-1, "已取消");
    
    private final Integer code;
    private final String description;
    
    /**
     * 根据状态码获取枚举
     */
    public static TaskStatus fromCode(Integer code) {
        for (TaskStatus status : TaskStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
