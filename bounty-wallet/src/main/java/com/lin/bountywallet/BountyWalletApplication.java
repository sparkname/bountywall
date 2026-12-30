package com.lin.bountywallet;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.lin.bountywallet.mapper")
public class BountyWalletApplication {

    public static void main(String[] args) {
        SpringApplication.run(BountyWalletApplication.class, args);
    }

}
