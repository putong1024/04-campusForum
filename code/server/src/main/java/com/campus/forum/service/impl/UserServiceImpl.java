package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.Message;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.UserMapper;
import com.campus.forum.service.MessageService;
import com.campus.forum.service.UserService;
import com.campus.forum.util.JwtUtil;
import com.campus.forum.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private MessageService messageService;

    @Override
    public String login(String username, String password) {
        User user = getByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被封禁");
        }
        // 检查是否禁言，如果禁言时间已过，自动恢复状态
        if (user.getStatus() == 2) {
            if (user.getMuteEndTime() != null && user.getMuteEndTime().isBefore(LocalDateTime.now())) {
                // 禁言时间已过，恢复状态
                user.setStatus(1);
                user.setMuteEndTime(null);
                user.setMuteReason(null);
                updateById(user);
            }
            // 禁言用户可以登录，但不影响后续的功能限制检查
        }
        if (!PasswordUtil.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        return jwtUtil.generateToken(user.getId(), user.getUsername(), "user");
    }

    @Override
    public void register(User user) {
        User exist = getByUsername(user.getUsername());
        if (exist != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(PasswordUtil.encode(user.getPassword()));
        user.setStatus(1);
        save(user);
    }

    @Override
    public User getByUsername(String username) {
        return lambdaQuery().eq(User::getUsername, username).one();
    }

    @Override
    @Transactional
    public void muteUser(Long userId, LocalDateTime muteEndTime, String muteReason) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(2); // 禁言
        user.setMuteEndTime(muteEndTime);
        user.setMuteReason(muteReason);
        updateById(user);

        // 发送消息通知
        Message message = new Message();
        message.setToUserId(userId);
        message.setType(5); // 系统通知
        String timeStr = muteEndTime != null ? 
            muteEndTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null;
        message.setContent("您已被管理员禁言" + (timeStr != null ? "，禁言截止时间：" + timeStr : "（永久禁言）") + 
                          (muteReason != null ? "，原因：" + muteReason : ""));
        message.setIsRead(0);
        messageService.save(message);
    }

    @Override
    @Transactional
    public void unmuteUser(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 检查用户是否被禁言：状态为2（禁言）或者有禁言相关字段
        boolean isMuted = user.getStatus() == 2 || 
                         user.getMuteEndTime() != null || 
                         (user.getMuteReason() != null && !user.getMuteReason().isEmpty());
        if (!isMuted) {
            throw new RuntimeException("用户未被禁言");
        }
        user.setStatus(1); // 恢复正常
        user.setMuteEndTime(null);
        user.setMuteReason(null);
        updateById(user);

        // 发送消息通知
        Message message = new Message();
        message.setToUserId(userId);
        message.setType(5); // 系统通知
        message.setContent("您的账号已被解禁，可以正常使用所有功能");
        message.setIsRead(0);
        messageService.save(message);
    }

    @Override
    @Transactional
    public void banUser(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(0); // 封禁
        updateById(user);

        // 发送消息通知
        Message message = new Message();
        message.setToUserId(userId);
        message.setType(5); // 系统通知
        message.setContent("您的账号已被管理员封禁");
        message.setIsRead(0);
        messageService.save(message);
    }

    @Override
    @Transactional
    public void unbanUser(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() != 0) {
            throw new RuntimeException("用户未被封禁");
        }
        user.setStatus(1); // 恢复正常
        updateById(user);

        // 发送消息通知
        Message message = new Message();
        message.setToUserId(userId);
        message.setType(5); // 系统通知
        message.setContent("您的账号已被解封，可以正常使用所有功能");
        message.setIsRead(0);
        messageService.save(message);
    }

    @Override
    @Transactional
    public void checkAndUnmuteExpiredUsers() {
        // 查询所有已禁言且禁言时间已过的用户
        List<User> mutedUsers = list(new LambdaQueryWrapper<User>()
                .eq(User::getStatus, 2)
                .isNotNull(User::getMuteEndTime)
                .le(User::getMuteEndTime, LocalDateTime.now()));
        
        for (User user : mutedUsers) {
            user.setStatus(1);
            user.setMuteEndTime(null);
            user.setMuteReason(null);
            updateById(user);

            // 发送解禁通知
            Message message = new Message();
            message.setToUserId(user.getId());
            message.setType(5); // 系统通知
            message.setContent("您的禁言时间已到期，账号已自动解禁，可以正常使用所有功能");
            message.setIsRead(0);
            messageService.save(message);
        }
    }
}
