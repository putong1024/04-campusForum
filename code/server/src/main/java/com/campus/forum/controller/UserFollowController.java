package com.campus.forum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.User;
import com.campus.forum.service.UserFollowService;
import com.campus.forum.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户关注控制器
 */
@RestController
@RequestMapping("/user-follow")
public class UserFollowController {

    @Autowired
    private UserFollowService userFollowService;

    /**
     * 关注/取消关注
     */
    @PostMapping("/toggle/{followUserId}")
    public Result<Boolean> toggleFollow(@PathVariable Long followUserId) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            boolean isFollowing = userFollowService.toggleFollow(followUserId, userId);
            return Result.success(isFollowing ? "关注成功" : "取消关注", isFollowing);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查是否已关注
     */
    @GetMapping("/is-following/{followUserId}")
    public Result<Boolean> isFollowing(@PathVariable Long followUserId) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            boolean isFollowing = userFollowService.isFollowing(userId, followUserId);
            return Result.success(isFollowing);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取关注列表
     */
    @GetMapping("/following")
    public Result<Page<User>> getFollowingList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            Page<User> page = userFollowService.getFollowingList(userId, current, size);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取粉丝列表
     */
    @GetMapping("/followers")
    public Result<Page<User>> getFollowerList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            Page<User> page = userFollowService.getFollowerList(userId, current, size);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
