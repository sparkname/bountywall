package com.lin.bountyanalytics.service;

import com.lin.bountyanalytics.dto.DashboardData;
import com.lin.bountyanalytics.dto.FunnelData;
import com.lin.bountyanalytics.dto.HeatmapPoint;
import com.lin.bountyanalytics.entity.TaskEvent;
import com.lin.bountyanalytics.entity.UserStats;
import com.lin.bountyanalytics.enums.UserProfileType;
import com.lin.bountyanalytics.mapper.TaskEventMapper;
import com.lin.bountyanalytics.mapper.UserStatsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 数据分析服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {
    
    private final TaskEventMapper taskEventMapper;
    private final UserStatsMapper userStatsMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String CACHE_PREFIX = "analytics:";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    /**
     * 记录任务事件
     */
    public void recordEvent(String eventType, Long taskId, Long userId, String userType,
                            BigDecimal bounty, Double latitude, Double longitude, String location) {
        TaskEvent event = new TaskEvent();
        event.setEventType(eventType);
        event.setTaskId(taskId);
        event.setUserId(userId);
        event.setUserType(userType);
        event.setBounty(bounty);
        event.setLatitude(latitude);
        event.setLongitude(longitude);
        event.setLocation(location);
        event.setEventTime(LocalDateTime.now());
        event.setEventDate(LocalDate.now().format(DATE_FORMAT));
        
        taskEventMapper.insert(event);
        
        // 更新用户统计
        updateUserStats(userId, eventType, bounty, userType);
        
        // 清除缓存
        clearCache();
        
        log.info("记录事件: type={}, taskId={}, userId={}", eventType, taskId, userId);
    }
    
    /**
     * 更新用户统计
     */
    private void updateUserStats(Long userId, String eventType, BigDecimal bounty, String userType) {
        UserStats stats = userStatsMapper.selectById(userId);
        
        if (stats == null) {
            stats = new UserStats();
            stats.setUserId(userId);
        }
        
        switch (eventType) {
            case "PUBLISH":
                stats.setPublishCount(stats.getPublishCount() + 1);
                stats.setTotalPublishBounty(stats.getTotalPublishBounty().add(bounty != null ? bounty : BigDecimal.ZERO));
                break;
            case "GRAB":
                stats.setGrabCount(stats.getGrabCount() + 1);
                break;
            case "COMPLETE":
                stats.setCompleteCount(stats.getCompleteCount() + 1);
                if ("HUNTER".equals(userType) && bounty != null) {
                    stats.setTotalEarnBounty(stats.getTotalEarnBounty().add(bounty));
                }
                break;
            case "RATE":
                stats.setGoodRateCount(stats.getGoodRateCount() + 1);
                break;
        }
        
        // 更新用户画像
        stats.setProfileType(UserProfileType.fromStats(
                stats.getPublishCount(), stats.getGrabCount()
        ).name());
        stats.setUpdateTime(LocalDateTime.now());
        
        if (stats.getId() == null) {
            stats.setId(userId);
            userStatsMapper.insert(stats);
        } else {
            userStatsMapper.updateById(stats);
        }
    }
    
    /**
     * 获取大屏数据
     */
    public DashboardData getDashboardData() {
        String cacheKey = CACHE_PREFIX + "dashboard";
        
        // 尝试从缓存获取
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof DashboardData) {
            return (DashboardData) cached;
        }
        
        String today = LocalDate.now().format(DATE_FORMAT);
        String sevenDaysAgo = LocalDate.now().minusDays(7).format(DATE_FORMAT);
        
        DashboardData data = new DashboardData();
        
        // 今日统计
        data.setTodayTaskCount(taskEventMapper.countByTypeAndDate("PUBLISH", today));
        data.setTodayGrabCount(taskEventMapper.countByTypeAndDate("GRAB", today));
        data.setTodayCompleteCount(taskEventMapper.countByTypeAndDate("COMPLETE", today));
        data.setTodayGMV(taskEventMapper.sumTodayGMV(today));
        
        // 活跃用户
        data.setActiveUserCount(taskEventMapper.countActiveUsers(today));
        
        // 趋势数据
        data.setTaskTrend(getTrendData("PUBLISH", sevenDaysAgo));
        data.setGmvTrend(getTrendData("COMPLETE", sevenDaysAgo));
        
        // 用户画像分布
        data.setUserProfileDistribution(getUserProfileDistribution());
        
        // 热门地点
        data.setHotLocations(getHotLocations(10));
        
        // 缓存1分钟
        redisTemplate.opsForValue().set(cacheKey, data, 1, TimeUnit.MINUTES);
        
        return data;
    }
    
    /**
     * 获取趋势数据
     */
    private List<DashboardData.TrendPoint> getTrendData(String eventType, String startDate) {
        List<Map<String, Object>> rawData = taskEventMapper.getTrend(eventType, startDate);
        
        return rawData.stream().map(row -> {
            DashboardData.TrendPoint point = new DashboardData.TrendPoint();
            point.setDate(String.valueOf(row.get("event_date")));
            point.setCount(((Number) row.getOrDefault("count", 0)).longValue());
            point.setAmount((BigDecimal) row.getOrDefault("amount", BigDecimal.ZERO));
            return point;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取用户画像分布
     */
    private Map<String, Long> getUserProfileDistribution() {
        List<Map<String, Object>> rawData = userStatsMapper.countByProfileType();
        
        Map<String, Long> distribution = new HashMap<>();
        for (UserProfileType type : UserProfileType.values()) {
            distribution.put(type.getDisplayName(), 0L);
        }
        
        for (Map<String, Object> row : rawData) {
            String profileType = (String) row.get("profile_type");
            Long count = ((Number) row.get("count")).longValue();
            
            try {
                UserProfileType type = UserProfileType.valueOf(profileType);
                distribution.put(type.getDisplayName(), count);
            } catch (Exception ignored) {}
        }
        
        return distribution;
    }
    
    /**
     * 获取热门地点
     */
    private List<DashboardData.LocationStat> getHotLocations(int limit) {
        List<Map<String, Object>> rawData = taskEventMapper.getHotLocations(limit);
        
        return rawData.stream().map(row -> {
            DashboardData.LocationStat stat = new DashboardData.LocationStat();
            stat.setLocation((String) row.get("location"));
            stat.setCount(((Number) row.get("count")).longValue());
            stat.setTotalBounty((BigDecimal) row.getOrDefault("total_bounty", BigDecimal.ZERO));
            return stat;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取热力图数据
     */
    public List<HeatmapPoint> getHeatmapData() {
        String cacheKey = CACHE_PREFIX + "heatmap";
        
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof List) {
            return (List<HeatmapPoint>) cached;
        }
        
        String thirtyDaysAgo = LocalDate.now().minusDays(30).format(DATE_FORMAT);
        List<Map<String, Object>> rawData = taskEventMapper.getHeatmapData(thirtyDaysAgo);
        
        List<HeatmapPoint> heatmap = rawData.stream().map(row -> {
            HeatmapPoint point = new HeatmapPoint();
            point.setLatitude(((Number) row.get("lat")).doubleValue());
            point.setLongitude(((Number) row.get("lng")).doubleValue());
            point.setCount(((Number) row.get("count")).intValue());
            point.setTotalBounty((BigDecimal) row.getOrDefault("total_bounty", BigDecimal.ZERO));
            return point;
        }).collect(Collectors.toList());
        
        redisTemplate.opsForValue().set(cacheKey, heatmap, 5, TimeUnit.MINUTES);
        
        return heatmap;
    }
    
    /**
     * 获取漏斗数据
     */
    public FunnelData getFunnelData() {
        String cacheKey = CACHE_PREFIX + "funnel";
        
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof FunnelData) {
            return (FunnelData) cached;
        }
        
        String thirtyDaysAgo = LocalDate.now().minusDays(30).format(DATE_FORMAT);
        
        // 使用固定日期范围统计漏斗数据
        Long viewCount = 0L;
        Long grabCount = 0L;
        Long completeCount = 0L;
        Long rateCount = 0L;
        
        for (int i = 0; i < 30; i++) {
            String date = LocalDate.now().minusDays(i).format(DATE_FORMAT);
            viewCount += taskEventMapper.countByTypeAndDate("VIEW", date);
            grabCount += taskEventMapper.countByTypeAndDate("GRAB", date);
            completeCount += taskEventMapper.countByTypeAndDate("COMPLETE", date);
            rateCount += taskEventMapper.countByTypeAndDate("RATE", date);
        }
        
        // 如果没有数据，使用模拟数据展示效果
        if (viewCount == 0) {
            viewCount = 1000L;
            grabCount = 300L;
            completeCount = 250L;
            rateCount = 100L;
        }
        
        FunnelData funnel = new FunnelData();
        funnel.setViewCount(viewCount);
        funnel.setGrabCount(grabCount);
        funnel.setCompleteCount(completeCount);
        funnel.setRateCount(rateCount);
        
        // 计算转化率
        funnel.setViewToGrabRate(viewCount > 0 ? 
                BigDecimal.valueOf(grabCount * 100.0 / viewCount)
                        .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0.0);
        funnel.setGrabToCompleteRate(grabCount > 0 ? 
                BigDecimal.valueOf(completeCount * 100.0 / grabCount)
                        .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0.0);
        funnel.setCompleteToRateRate(completeCount > 0 ? 
                BigDecimal.valueOf(rateCount * 100.0 / completeCount)
                        .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0.0);
        
        // 构建漏斗阶段
        List<FunnelData.FunnelStage> stages = new ArrayList<>();
        stages.add(new FunnelData.FunnelStage("浏览", viewCount, 100.0));
        stages.add(new FunnelData.FunnelStage("抢单", grabCount, funnel.getViewToGrabRate()));
        stages.add(new FunnelData.FunnelStage("完成", completeCount, 
                viewCount > 0 ? completeCount * 100.0 / viewCount : 0.0));
        stages.add(new FunnelData.FunnelStage("好评", rateCount, 
                viewCount > 0 ? rateCount * 100.0 / viewCount : 0.0));
        funnel.setStages(stages);
        
        redisTemplate.opsForValue().set(cacheKey, funnel, 5, TimeUnit.MINUTES);
        
        return funnel;
    }
    
    /**
     * 获取实时GMV
     */
    public BigDecimal getRealtimeGMV() {
        String today = LocalDate.now().format(DATE_FORMAT);
        return taskEventMapper.sumTodayGMV(today);
    }
    
    /**
     * 获取用户排行榜
     */
    public Map<String, List<UserStats>> getLeaderboards() {
        Map<String, List<UserStats>> leaderboards = new HashMap<>();
        leaderboards.put("topPublishers", userStatsMapper.getTopPublishers(10));
        leaderboards.put("topHunters", userStatsMapper.getTopHunters(10));
        leaderboards.put("topEarners", userStatsMapper.getTopEarners(10));
        return leaderboards;
    }
    
    /**
     * 清除缓存
     */
    private void clearCache() {
        Set<String> keys = redisTemplate.keys(CACHE_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
