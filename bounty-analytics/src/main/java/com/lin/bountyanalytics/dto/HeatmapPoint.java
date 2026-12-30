package com.lin.bountyanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 热力图数据点
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapPoint {
    
    /**
     * 纬度
     */
    private Double latitude;
    
    /**
     * 经度
     */
    private Double longitude;
    
    /**
     * 热度值（任务数量）
     */
    private Integer count;
    
    /**
     * 地点名称
     */
    private String location;
    
    /**
     * 累计赏金
     */
    private BigDecimal totalBounty;
}
