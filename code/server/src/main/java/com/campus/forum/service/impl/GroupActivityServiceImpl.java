package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.GroupActivity;
import com.campus.forum.entity.GroupActivityParticipant;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.GroupActivityMapper;
import com.campus.forum.mapper.GroupActivityParticipantMapper;
import com.campus.forum.service.GroupActivityService;
import com.campus.forum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class GroupActivityServiceImpl extends ServiceImpl<GroupActivityMapper, GroupActivity> implements GroupActivityService {

    @Autowired
    private GroupActivityParticipantMapper participantMapper;

    @Autowired
    private UserService userService;

    @Override
    public void publish(GroupActivity activity, Long userId) {
        // 检查用户是否被禁言
        User user = userService.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() == 2) {
            // 检查禁言是否过期
            if (user.getMuteEndTime() != null && user.getMuteEndTime().isAfter(LocalDateTime.now())) {
                throw new RuntimeException("您已被禁言，无法发布信息" + 
                    (user.getMuteReason() != null ? "，原因：" + user.getMuteReason() : "") + 
                    "，解禁时间：" + user.getMuteEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("您的账号已被封禁，无法发布信息");
        }
        
        activity.setUserId(userId);
        activity.setStatus(1); // 招募中
        activity.setCurrentParticipants(0);
        save(activity);
    }

    @Override
    @Transactional
    public void participate(Long activityId, Long userId) {
        GroupActivity activity = getById(activityId);
        if (activity == null || activity.getStatus() != 1) {
            throw new RuntimeException("活动不存在或已结束");
        }
        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new RuntimeException("活动已满员");
        }
        // 检查是否是发布者
        if (activity.getUserId().equals(userId)) {
            throw new RuntimeException("不能参与自己发布的组局");
        }
        // 检查是否已参与
        LambdaQueryWrapper<GroupActivityParticipant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupActivityParticipant::getActivityId, activityId)
                .eq(GroupActivityParticipant::getUserId, userId);
        if (participantMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("您已参与该活动");
        }
        // 添加参与记录
        GroupActivityParticipant participant = new GroupActivityParticipant();
        participant.setActivityId(activityId);
        participant.setUserId(userId);
        participantMapper.insert(participant);
        // 更新参与人数
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            activity.setStatus(2); // 已满员
        }
        updateById(activity);
    }

    @Override
    public Page<GroupActivity> getPage(Integer category, Integer current, Integer size, Long userId) {
        Page<GroupActivity> page = new Page<>(current, size);
        LambdaQueryWrapper<GroupActivity> wrapper = new LambdaQueryWrapper<>();
        if (category != null) {
            wrapper.eq(GroupActivity::getCategory, category);
        }
        // 构建查询条件：招募中的组局 或者 已满员但用户是发布者或参与者的组局
        wrapper.and(w -> {
            // 条件1：招募中的组局
            w.eq(GroupActivity::getStatus, 1);
            // 条件2：已满员的组局，且用户是发布者或参与者
            if (userId != null) {
                w.or()
                  .eq(GroupActivity::getStatus, 2) // 已满员
                  .and(w2 -> {
                      // 是发布者
                      w2.eq(GroupActivity::getUserId, userId)
                        // 或者是参与者
                        .or(w3 -> {
                            // 查询用户是否参与了该组局
                            w3.exists("SELECT 1 FROM group_activity_participant WHERE user_id = " + userId + " AND activity_id = group_activity.id");
                        });
                  });
            }
        });
        wrapper.orderByDesc(GroupActivity::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public void update(GroupActivity activity, Long userId) {
        GroupActivity existing = getById(activity.getId());
        if (existing == null) {
            throw new RuntimeException("组局不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            throw new RuntimeException("无权限编辑");
        }
        // 防止修改userId和参与人数
        activity.setUserId(userId);
        activity.setCurrentParticipants(existing.getCurrentParticipants());
        updateById(activity);
    }

    @Override
    public void delete(Long id, Long userId) {
        GroupActivity activity = getById(id);
        if (activity == null) {
            throw new RuntimeException("组局不存在");
        }
        // 权限检查在Controller层进行，这里只负责删除逻辑
        activity.setStatus(4); // 已取消（删除）
        updateById(activity);
    }
}
