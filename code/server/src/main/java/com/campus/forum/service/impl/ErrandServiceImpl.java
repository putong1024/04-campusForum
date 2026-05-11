package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.Errand;
import com.campus.forum.entity.Message;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.ErrandMapper;
import com.campus.forum.service.ErrandService;
import com.campus.forum.service.MessageService;
import com.campus.forum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ErrandServiceImpl extends ServiceImpl<ErrandMapper, Errand> implements ErrandService {

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserService userService;

    @Override
    public void publish(Errand errand, Long userId) {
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
        
        errand.setUserId(userId);
        errand.setStatus(1); // 进行中
        save(errand);
    }

    @Override
    public Page<Errand> getPage(Integer type, Integer current, Integer size, Long userId) {
        // 每次查询前先检查过期
        checkAndExpire();
        
        Page<Errand> page = new Page<>(current, size);
        LambdaQueryWrapper<Errand> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Errand::getType, type);
        }
        
        // 如果userId不为null，说明是登录用户，发布者可以看到自己过期的和隐藏的信息
        if (userId != null) {
            wrapper.and(w -> {
                w.eq(Errand::getStatus, 1); // 进行中的
                // 或者：已过期的，但是是自己的
                w.or(w2 -> w2.eq(Errand::getStatus, 4)
                        .eq(Errand::getUserId, userId));
                // 或者：已隐藏的，但是是自己的
                w.or(w3 -> w3.eq(Errand::getStatus, 3)
                        .eq(Errand::getUserId, userId));
            });
        } else {
            // 未登录用户只能看到进行中的
            wrapper.eq(Errand::getStatus, 1);
        }
        
        wrapper.orderByDesc(Errand::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public void update(Errand errand, Long userId) {
        Errand existing = getById(errand.getId());
        if (existing == null) {
            throw new RuntimeException("跑腿需求不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            throw new RuntimeException("无权编辑此跑腿需求");
        }
        errand.setUserId(userId); // 防止修改userId
        
        // 如果用户没有传入状态，使用原有状态
        if (errand.getStatus() == null) {
            errand.setStatus(existing.getStatus());
        }
        
        // 如果修改了截止时间，需要根据新的截止时间更新状态
        if (errand.getDeadline() != null) {
            LocalDateTime now = LocalDateTime.now();
            Integer currentStatus = errand.getStatus() != null ? errand.getStatus() : existing.getStatus();
            
            // 如果新的截止时间在未来，且当前状态是已过期，改为进行中
            if (errand.getDeadline().isAfter(now) && currentStatus == 4) {
                errand.setStatus(1); // 进行中
            }
            // 如果新的截止时间在过去，且当前状态是进行中，改为已过期
            else if (errand.getDeadline().isBefore(now) && currentStatus == 1) {
                errand.setStatus(4); // 已过期
            }
            // 如果状态是已完成(2)或已取消(3)，保持不变
        }
        
        updateById(errand);
    }

    @Override
    public void delete(Long id, Long userId) {
        Errand errand = getById(id);
        if (errand == null) {
            throw new RuntimeException("跑腿需求不存在");
        }
        if (!errand.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此跑腿需求");
        }
        removeById(id);
    }

    @Override
    public void checkAndExpire() {
        LocalDateTime now = LocalDateTime.now();
        // 查询所有进行中且已过期的需求
        LambdaQueryWrapper<Errand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Errand::getStatus, 1) // 进行中
                .isNotNull(Errand::getDeadline)
                .lt(Errand::getDeadline, now); // 截止时间已过
        
        List<Errand> expiredList = list(wrapper);
        
        for (Errand errand : expiredList) {
            // 设置为已过期
            errand.setStatus(4); // 已过期
            updateById(errand);
            
            // 发送通知给发布者
            Message message = new Message();
            message.setFromUserId(null); // 系统消息
            message.setToUserId(errand.getUserId());
            message.setType(5); // 系统通知
            message.setRelatedId(errand.getId());
            message.setContent(String.format("您的跑腿%s《%s》已过期", 
                errand.getType() == 1 ? "需求" : "服务", errand.getTitle()));
            messageService.sendMessage(message);
        }
    }
}
