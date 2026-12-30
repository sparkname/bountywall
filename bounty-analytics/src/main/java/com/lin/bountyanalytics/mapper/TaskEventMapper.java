package com.lin.bountyanalytics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lin.bountyanalytics.entity.TaskEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 任务事件 Mapper
 */
@Mapper
public interface TaskEventMapper extends BaseMapper<TaskEvent> {
    
    /**
     * 统计今日事件数
     */
    @Select("SELECT COUNT(*) FROM task_event WHERE event_type = #{eventType} AND event_date = #{date}")
    Long countByTypeAndDate(@Param("eventType") String eventType, @Param("date") String date);
    
    /**
     * 统计今日GMV
     */
    @Select("SELECT COALESCE(SUM(bounty), 0) FROM task_event WHERE event_type = 'COMPLETE' AND event_date = #{date}")
    BigDecimal sumTodayGMV(@Param("date") String date);
    
    /**
     * 按地点统计热度
     */
    @Select("SELECT location, COUNT(*) as count, SUM(bounty) as total_bounty " +
            "FROM task_event " +
            "WHERE location IS NOT NULL AND location != '' " +
            "GROUP BY location " +
            "ORDER BY count DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getHotLocations(@Param("limit") int limit);
    
    /**
     * 按坐标统计热力图（网格聚合）
     */
    @Select("SELECT " +
            "ROUND(latitude, 3) as lat, " +
            "ROUND(longitude, 3) as lng, " +
            "COUNT(*) as count, " +
            "SUM(bounty) as total_bounty " +
            "FROM task_event " +
            "WHERE latitude IS NOT NULL AND longitude IS NOT NULL " +
            "AND event_date >= #{startDate} " +
            "GROUP BY ROUND(latitude, 3), ROUND(longitude, 3)")
    List<Map<String, Object>> getHeatmapData(@Param("startDate") String startDate);
    
    /**
     * 近N天趋势
     */
    @Select("SELECT event_date, COUNT(*) as count, SUM(bounty) as amount " +
            "FROM task_event " +
            "WHERE event_type = #{eventType} " +
            "AND event_date >= #{startDate} " +
            "GROUP BY event_date " +
            "ORDER BY event_date")
    List<Map<String, Object>> getTrend(@Param("eventType") String eventType, @Param("startDate") String startDate);
    
    /**
     * 统计活跃用户数
     */
    @Select("SELECT COUNT(DISTINCT user_id) FROM task_event WHERE event_date = #{date}")
    Long countActiveUsers(@Param("date") String date);
    
    /**
     * 按小时统计（用于分析高峰期）
     */
    @Select("SELECT HOUR(event_time) as hour, COUNT(*) as count " +
            "FROM task_event " +
            "WHERE event_type = #{eventType} AND event_date = #{date} " +
            "GROUP BY HOUR(event_time) " +
            "ORDER BY hour")
    List<Map<String, Object>> getHourlyStats(@Param("eventType") String eventType, @Param("date") String date);
}
