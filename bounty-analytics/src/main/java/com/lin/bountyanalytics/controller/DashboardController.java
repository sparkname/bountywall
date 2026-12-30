package com.lin.bountyanalytics.controller;

import com.lin.bountyanalytics.dto.DashboardData;
import com.lin.bountyanalytics.dto.FunnelData;
import com.lin.bountyanalytics.dto.HeatmapPoint;
import com.lin.bountyanalytics.dto.Result;
import com.lin.bountyanalytics.entity.UserStats;
import com.lin.bountyanalytics.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 数据大屏控制器
 */
@Slf4j
@Controller
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class DashboardController {
    
    private final AnalyticsService analyticsService;
    
    // ========== 页面路由 ==========
    
    /**
     * 大屏页面
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("title", "Uni-Bounty 数据大屏");
        return "dashboard";
    }
    
    // ========== API 接口 ==========
    
    /**
     * 获取大屏综合数据
     */
    @GetMapping("/api/dashboard")
    @ResponseBody
    public Result<DashboardData> getDashboardData() {
        return Result.success(analyticsService.getDashboardData());
    }
    
    /**
     * 获取热力图数据
     */
    @GetMapping("/api/heatmap")
    @ResponseBody
    public Result<List<HeatmapPoint>> getHeatmap() {
        return Result.success(analyticsService.getHeatmapData());
    }
    
    /**
     * 获取漏斗数据
     */
    @GetMapping("/api/funnel")
    @ResponseBody
    public Result<FunnelData> getFunnel() {
        return Result.success(analyticsService.getFunnelData());
    }
    
    /**
     * 获取实时GMV
     */
    @GetMapping("/api/realtime/gmv")
    @ResponseBody
    public Result<BigDecimal> getRealtimeGMV() {
        return Result.success(analyticsService.getRealtimeGMV());
    }
    
    /**
     * 获取用户排行榜
     */
    @GetMapping("/api/leaderboards")
    @ResponseBody
    public Result<Map<String, List<UserStats>>> getLeaderboards() {
        return Result.success(analyticsService.getLeaderboards());
    }
    
    /**
     * 手动记录事件（测试用）
     */
    @PostMapping("/api/events")
    @ResponseBody
    public Result<Void> recordEvent(
            @RequestParam String eventType,
            @RequestParam Long taskId,
            @RequestParam Long userId,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) BigDecimal bounty,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) String location) {
        
        analyticsService.recordEvent(eventType, taskId, userId, 
                userType, bounty, latitude, longitude, location);
        return Result.success();
    }
}
