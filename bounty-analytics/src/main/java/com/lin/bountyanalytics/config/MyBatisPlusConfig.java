package com.lin.bountyanalytics.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus 配置
 */
@Configuration
@MapperScan("com.lin.bountyanalytics.mapper")
public class MyBatisPlusConfig {
    // 使用默认配置
}
