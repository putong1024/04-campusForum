package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.LostFound;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.LostFoundMapper;
import com.campus.forum.service.LostFoundService;
import com.campus.forum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class LostFoundServiceImpl extends ServiceImpl<LostFoundMapper, LostFound> implements LostFoundService {

    @Autowired
    private UserService userService;

    @Override
    public void publish(LostFound lostFound, Long userId) {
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
        
        lostFound.setUserId(userId);
        lostFound.setStatus(1); // 招领中
        save(lostFound);
    }

    @Override
    public Page<LostFound> getPage(Integer type, Integer current, Integer size, Long userId) {
        Page<LostFound> page = new Page<>(current, size);
        LambdaQueryWrapper<LostFound> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(LostFound::getType, type);
        }
        
        // 如果userId不为null，说明是登录用户，发布者可以看到自己隐藏的信息
        if (userId != null) {
            wrapper.and(w -> {
                w.eq(LostFound::getStatus, 1); // 招领中的
                // 或者：已下架的，但是是自己的
                w.or(w2 -> w2.eq(LostFound::getStatus, 3)
                        .eq(LostFound::getUserId, userId));
            });
        } else {
            // 未登录用户只能看到招领中的
            wrapper.eq(LostFound::getStatus, 1);
        }
        
        wrapper.orderByDesc(LostFound::getCreateTime);
        return page(page, wrapper);
    }
}
