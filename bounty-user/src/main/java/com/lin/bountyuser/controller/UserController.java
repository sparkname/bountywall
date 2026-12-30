package com.lin.bountyuser.controller;

import com.lin.bountyuser.dto.LoginRequest;
import com.lin.bountyuser.dto.LoginResponse;
import com.lin.bountyuser.dto.Result;
import com.lin.bountyuser.entity.User;
import com.lin.bountyuser.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户登录
     * 返回模拟Token（阶段一使用userId作为token）
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            User user = userService.login(request.getUsername(), request.getPassword());
            
            // 构造响应（使用userId作为模拟token）
            LoginResponse response = new LoginResponse(
                    user.getId(),
                    user.getUsername(),
                    "USER_TOKEN_" + user.getId(), // 模拟token
                    user.getRole(),
                    user.getReputationScore()
            );
            
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            User registeredUser = userService.register(user);
            // 清除密码字段，不返回给前端
            registeredUser.setPassword(null);
            return Result.success(registeredUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID查询用户信息
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            // 清除密码字段
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }
}
