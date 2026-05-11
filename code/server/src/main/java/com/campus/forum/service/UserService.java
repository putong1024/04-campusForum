package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.User;

public interface UserService extends IService<User> {
    /**
     * 用户登录
     */
    String login(String username, String password);

    /**
     * 用户注册
     */
    void register(User user);

    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);

    /**
     * 禁言用户
     */
    void muteUser(Long userId, java.time.LocalDateTime muteEndTime, String muteReason);

    /**
     * 解禁用户
     */
    void unmuteUser(Long userId);

    /**
     * 封禁用户
     */
    void banUser(Long userId);

    /**
     * 解封用户
     */
    void unbanUser(Long userId);

    /**
     * 检查并自动解禁过期用户
     */
    void checkAndUnmuteExpiredUsers();
}
