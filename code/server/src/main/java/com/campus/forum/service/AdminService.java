package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.Admin;

public interface AdminService extends IService<Admin> {
    /**
     * 管理员登录
     */
    String login(String username, String password);

    /**
     * 根据用户名查询管理员
     */
    Admin getByUsername(String username);
}
