package com.lin.bountyuser.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户实体类
 */
@Data
@TableName("user")
public class User {
    
    /**
     * 用户ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户名（学号）
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 角色
     */
    private String role;
    
    /**
     * 余额（冗余字段，实际在钱包服务）
     */
    private BigDecimal balance;
    
    /**
     * 信誉分
     */
    private Integer reputationScore;
}
