package com.lin.bountygateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class BountyGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(BountyGatewayApplication.class, args);
    }

}
