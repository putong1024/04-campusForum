package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.FleaMarket;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.FleaMarketMapper;
import com.campus.forum.service.FleaMarketService;
import com.campus.forum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class FleaMarketServiceImpl extends ServiceImpl<FleaMarketMapper, FleaMarket> implements FleaMarketService {

    @Autowired
    private UserService userService;

    @Override
    public void publish(FleaMarket fleaMarket, Long userId) {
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
        
        fleaMarket.setUserId(userId);
        fleaMarket.setStatus(1); // 上架
        save(fleaMarket);
    }

    @Override
    public Page<FleaMarket> getPage(Integer current, Integer size, String keyword, Long userId) {
        Page<FleaMarket> page = new Page<>(current, size);
        LambdaQueryWrapper<FleaMarket> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(FleaMarket::getItemName, keyword)
                    .or().like(FleaMarket::getDescription, keyword));
        }
        
        // 如果userId不为null，说明是登录用户，发布者可以看到自己下架的信息
        if (userId != null) {
            wrapper.and(w -> {
                w.eq(FleaMarket::getStatus, 1); // 上架的
                // 或者：下架的，但是是自己的
                w.or(w2 -> w2.eq(FleaMarket::getStatus, 2)
                        .eq(FleaMarket::getUserId, userId));
            });
        } else {
            // 未登录用户只能看到上架的
            wrapper.eq(FleaMarket::getStatus, 1);
        }
        
        wrapper.orderByDesc(FleaMarket::getCreateTime);
        return page(page, wrapper);
    }
}
