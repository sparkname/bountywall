package com.lin.bountycircle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 社区与圈子模块启动类
 * 功能：失物招领、避雷榜、经验分享
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class BountyCircleApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BountyCircleApplication.class, args);
        System.out.println("========================================");
        System.out.println("  Bounty Circle 社区模块启动成功！");
        System.out.println("  端口: 8084");
        System.out.println("========================================");
    }
}
