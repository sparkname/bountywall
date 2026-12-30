package com.lin.bountyanalytics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lin.bountyanalytics.entity.UserStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 用户统计 Mapper
 */
@Mapper
public interface UserStatsMapper extends BaseMapper<UserStats> {
    
    /**
     * 按画像类型统计用户数
     */
    @Select("SELECT profile_type, COUNT(*) as count FROM user_stats GROUP BY profile_type")
    List<Map<String, Object>> countByProfileType();
    
    /**
     * 获取TOP发布者
     */
    @Select("SELECT * FROM user_stats ORDER BY publish_count DESC LIMIT #{limit}")
    List<UserStats> getTopPublishers(@Param("limit") int limit);
    
    /**
     * 获取TOP猎人
     */
    @Select("SELECT * FROM user_stats ORDER BY grab_count DESC LIMIT #{limit}")
    List<UserStats> getTopHunters(@Param("limit") int limit);
    
    /**
     * 获取TOP赚钱用户
     */
    @Select("SELECT * FROM user_stats ORDER BY total_earn_bounty DESC LIMIT #{limit}")
    List<UserStats> getTopEarners(@Param("limit") int limit);
}
