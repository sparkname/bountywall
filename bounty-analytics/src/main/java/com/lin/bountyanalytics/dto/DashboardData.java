package com.lin.bountyanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 大屏统计数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardData {
    
    // ========== 核心指标 ==========
    
    /**
     * 今日任务数
     */
    private Long todayTaskCount;
    
    /**
     * 今日抢单数
     */
    private Long todayGrabCount;
    
    /**
     * 今日完成数
     */
    private Long todayCompleteCount;
    
    /**
     * 今日GMV（交易总额）
     */
    private BigDecimal todayGMV;
    
    // ========== 用户统计 ==========
    
    /**
     * 活跃用户数
     */
    private Long activeUserCount;
    
    /**
     * 新增用户数
     */
    private Long newUserCount;
    
    // ========== 趋势数据 ==========
    
    /**
     * 近7天任务趋势
     */
    private List<TrendPoint> taskTrend;
    
    /**
     * 近7天GMV趋势
     */
    private List<TrendPoint> gmvTrend;
    
    // ========== 分布数据 ==========
    
    /**
     * 用户画像分布
     */
    private Map<String, Long> userProfileDistribution;
    
    /**
     * 任务状态分布
     */
    private Map<String, Long> taskStatusDistribution;
    
    /**
     * 热门地点TOP10
     */
    private List<LocationStat> hotLocations;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendPoint {
        private String date;
        private Long count;
        private BigDecimal amount;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationStat {
        private String location;
        private Long count;
        private BigDecimal totalBounty;
    }
}
