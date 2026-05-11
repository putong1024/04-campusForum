package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.User;
import com.campus.forum.entity.UserFollow;

public interface UserFollowService extends IService<UserFollow> {
    /**
     * 关注/取消关注
     */
    boolean toggleFollow(Long followUserId, Long userId);

    /**
     * 检查是否已关注
     */
    boolean isFollowing(Long userId, Long followUserId);

    /**
     * 获取关注列表
     */
    Page<User> getFollowingList(Long userId, Integer current, Integer size);

    /**
     * 获取粉丝列表
     */
    Page<User> getFollowerList(Long userId, Integer current, Integer size);
}
