package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.User;
import com.campus.forum.entity.UserFollow;
import com.campus.forum.mapper.UserFollowMapper;
import com.campus.forum.mapper.UserMapper;
import com.campus.forum.service.UserFollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserFollowServiceImpl extends ServiceImpl<UserFollowMapper, UserFollow> implements UserFollowService {

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public boolean toggleFollow(Long followUserId, Long userId) {
        if (userId.equals(followUserId)) {
            throw new RuntimeException("不能关注自己");
        }

        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getFollowUserId, followUserId);
        UserFollow follow = getOne(wrapper);

        User user = userMapper.selectById(userId);
        User followUser = userMapper.selectById(followUserId);
        if (user == null || followUser == null) {
            throw new RuntimeException("用户不存在");
        }

        if (follow != null) {
            // 取消关注
            removeById(follow);
            // 更新关注数和粉丝数
            user.setFollowingCount(Math.max(0, user.getFollowingCount() - 1));
            followUser.setFollowerCount(Math.max(0, followUser.getFollowerCount() - 1));
            userMapper.updateById(user);
            userMapper.updateById(followUser);
            return false;
        } else {
            // 关注
            UserFollow newFollow = new UserFollow();
            newFollow.setUserId(userId);
            newFollow.setFollowUserId(followUserId);
            save(newFollow);
            // 更新关注数和粉丝数
            user.setFollowingCount(user.getFollowingCount() + 1);
            followUser.setFollowerCount(followUser.getFollowerCount() + 1);
            userMapper.updateById(user);
            userMapper.updateById(followUser);
            return true;
        }
    }

    @Override
    public boolean isFollowing(Long userId, Long followUserId) {
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getFollowUserId, followUserId);
        return count(wrapper) > 0;
    }

    @Override
    public Page<User> getFollowingList(Long userId, Integer current, Integer size) {
        Page<UserFollow> followPage = new Page<>(current, size);
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getUserId, userId)
                .orderByDesc(UserFollow::getCreateTime);
        Page<UserFollow> page = page(followPage, wrapper);

        // 转换为用户列表
        Page<User> userPage = new Page<>(current, size, page.getTotal());
        if (page.getRecords().isEmpty()) {
            return userPage;
        }

        List<Long> followUserIds = page.getRecords().stream()
                .map(UserFollow::getFollowUserId)
                .collect(Collectors.toList());

        List<User> users = userMapper.selectBatchIds(followUserIds);
        userPage.setRecords(users);
        return userPage;
    }

    @Override
    public Page<User> getFollowerList(Long userId, Integer current, Integer size) {
        Page<UserFollow> followPage = new Page<>(current, size);
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowUserId, userId)
                .orderByDesc(UserFollow::getCreateTime);
        Page<UserFollow> page = page(followPage, wrapper);

        // 转换为用户列表
        Page<User> userPage = new Page<>(current, size, page.getTotal());
        if (page.getRecords().isEmpty()) {
            return userPage;
        }

        List<Long> followerIds = page.getRecords().stream()
                .map(UserFollow::getUserId)
                .collect(Collectors.toList());

        List<User> users = userMapper.selectBatchIds(followerIds);
        userPage.setRecords(users);
        return userPage;
    }
}
