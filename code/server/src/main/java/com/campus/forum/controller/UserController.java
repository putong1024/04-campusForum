package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.User;
import com.campus.forum.service.UserService;
import com.campus.forum.util.PasswordUtil;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody User user) {
        try {
            String token = userService.login(user.getUsername(), user.getPassword());
            return Result.success("登录成功", token);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        try {
            userService.register(user);
            return Result.success("注册成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<User> getInfo(HttpServletRequest request) {
        Long userId = UserContext.getUserId();
        User user = userService.getById(userId);
        user.setPassword(null); // 不返回密码
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody User user, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            User existingUser = userService.getById(userId);
            if (existingUser == null) {
                return Result.error("用户不存在");
            }
            
            // 如果提供了原密码和新密码，需要验证原密码
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                String oldPassword = user.getOldPassword();
                if (oldPassword == null || oldPassword.isEmpty()) {
                    return Result.error("修改密码需要提供原密码");
                }
                if (!PasswordUtil.matches(oldPassword, existingUser.getPassword())) {
                    return Result.error("原密码错误");
                }
                user.setPassword(PasswordUtil.encode(user.getPassword()));
            }
            
            user.setId(userId);
            // 只更新非空字段
            if (user.getNickname() != null) existingUser.setNickname(user.getNickname());
            if (user.getSignature() != null) existingUser.setSignature(user.getSignature());
            if (user.getEmail() != null) existingUser.setEmail(user.getEmail());
            if (user.getPhone() != null) existingUser.setPhone(user.getPhone());
            if (user.getAvatar() != null) existingUser.setAvatar(user.getAvatar());
            if (user.getPassword() != null) existingUser.setPassword(user.getPassword());
            
            userService.updateById(existingUser);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 管理员：用户列表
     */
    @GetMapping("/list")
    public Result<Page<User>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getStudentId, keyword));
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);
        return Result.success(userService.page(page, wrapper));
    }

    /**
     * 管理员：禁言用户
     */
    @PostMapping("/mute")
    public Result<String> mute(@RequestBody User user) {
        try {
            userService.muteUser(user.getId(), user.getMuteEndTime(), user.getMuteReason());
            return Result.success("禁言成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员：解禁用户
     */
    @PostMapping("/unmute/{id}")
    public Result<String> unmute(@PathVariable Long id) {
        try {
            userService.unmuteUser(id);
            return Result.success("解禁成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员：封禁用户
     */
    @PostMapping("/ban/{id}")
    public Result<String> ban(@PathVariable Long id) {
        try {
            userService.banUser(id);
            return Result.success("封禁成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员：解封用户
     */
    @PostMapping("/unban/{id}")
    public Result<String> unban(@PathVariable Long id) {
        try {
            userService.unbanUser(id);
            return Result.success("解封成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 搜索用户（用于@功能）
     */
    @GetMapping("/search")
    public Result<Page<User>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(User::getUsername, keyword)
                .or().like(User::getNickname, keyword)
                .or().like(User::getStudentId, keyword))
                .eq(User::getStatus, 1) // 只搜索正常状态的用户
                .orderByDesc(User::getCreateTime);
        return Result.success(userService.page(page, wrapper));
    }
}
