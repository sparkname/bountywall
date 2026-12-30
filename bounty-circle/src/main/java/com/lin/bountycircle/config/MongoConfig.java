package com.lin.bountycircle.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * MongoDB 配置类
 */
@Configuration
@EnableMongoAuditing
@EnableMongoRepositories(basePackages = "com.lin.bountycircle.repository")
public class MongoConfig {
    // MongoDB 使用默认配置，通过 application.yml 配置连接
}
