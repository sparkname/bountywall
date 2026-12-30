package com.lin.bountyanalytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 数据大屏与监控模块启动类
 * 功能：实时热力图、转化漏斗、用户画像
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
public class BountyAnalyticsApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BountyAnalyticsApplication.class, args);
        System.out.println("========================================");
        System.out.println("  Bounty Analytics 数据大屏启动成功！");
        System.out.println("  端口: 8085");
        System.out.println("  大屏地址: http://localhost:8085/dashboard");
        System.out.println("========================================");
    }
}
