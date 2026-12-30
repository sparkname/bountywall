package com.lin.bountyanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 漏斗分析数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FunnelData {
    
    /**
     * 浏览量
     */
    private Long viewCount;
    
    /**
     * 抢单量
     */
    private Long grabCount;
    
    /**
     * 完成量
     */
    private Long completeCount;
    
    /**
     * 好评量
     */
    private Long rateCount;
    
    /**
     * 浏览->抢单转化率
     */
    private Double viewToGrabRate;
    
    /**
     * 抢单->完成转化率
     */
    private Double grabToCompleteRate;
    
    /**
     * 完成->好评转化率
     */
    private Double completeToRateRate;
    
    /**
     * 漏斗阶段详情
     */
    private List<FunnelStage> stages;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FunnelStage {
        private String name;
        private Long value;
        private Double rate;
    }
}
