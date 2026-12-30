package com.lin.bountyuser.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lin.bountyuser.entity.User;
import com.lin.bountyuser.mapper.UserMapper;
import com.lin.bountyuser.service.UserService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Override
    public User login(String username, String password) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        queryWrapper.eq(User::getPassword, password);
        
        User user = this.getOne(queryWrapper);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        return user;
    }
    
    @Override
    public User register(User user) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, user.getUsername());
        Long count = this.count(queryWrapper);
        
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 设置默认值
        if (user.getRole() == null) {
            user.setRole("STUDENT");
        }
        if (user.getBalance() == null) {
            user.setBalance(BigDecimal.ZERO);
        }
        if (user.getReputationScore() == null) {
            user.setReputationScore(100);
        }
        
        this.save(user);
        return user;
    }
}
