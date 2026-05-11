package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.Admin;
import com.campus.forum.mapper.AdminMapper;
import com.campus.forum.service.AdminService;
import com.campus.forum.util.JwtUtil;
import com.campus.forum.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public String login(String username, String password) {
        Admin admin = getByUsername(username);
        if (admin == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (admin.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        if (!PasswordUtil.matches(password, admin.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        return jwtUtil.generateToken(admin.getId(), admin.getUsername(), "admin");
    }

    @Override
    public Admin getByUsername(String username) {
        return lambdaQuery().eq(Admin::getUsername, username).one();
    }
}
