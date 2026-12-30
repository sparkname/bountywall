package com.lin.bountyuser.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 模拟Token（阶段一暂用userId作为token）
     */
    private String token;
    
    /**
     * 角色
     */
    private String role;
    
    /**
     * 信誉分
     */
    private Integer reputationScore;
}
