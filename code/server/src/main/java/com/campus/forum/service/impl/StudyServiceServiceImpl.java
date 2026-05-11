package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.StudyService;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.StudyServiceMapper;
import com.campus.forum.service.StudyServiceService;
import com.campus.forum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class StudyServiceServiceImpl extends ServiceImpl<StudyServiceMapper, StudyService> implements StudyServiceService {

    @Autowired
    private UserService userService;

    @Override
    public void publish(StudyService studyService, Long userId) {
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
        
        studyService.setUserId(userId);
        studyService.setStatus(1); // 正常
        studyService.setViewCount(0);
        studyService.setLikeCount(0);
        studyService.setDownloadCount(0);
        save(studyService);
    }

    @Override
    public void update(StudyService studyService, Long userId) {
        StudyService existing = getById(studyService.getId());
        if (existing == null) {
            throw new RuntimeException("学习服务不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            throw new RuntimeException("无权更新");
        }
        studyService.setUserId(userId); // 保持原用户ID
        updateById(studyService);
    }

    @Override
    public Page<StudyService> getPage(Integer type, String category, Integer current, Integer size) {
        Page<StudyService> page = new Page<>(current, size);
        LambdaQueryWrapper<StudyService> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(StudyService::getType, type);
        }
        if (category != null && !category.isEmpty()) {
            wrapper.eq(StudyService::getCategory, category);
        }
        wrapper.eq(StudyService::getStatus, 1) // 只查询正常的
                .orderByDesc(StudyService::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public void delete(Long id, Long userId) {
        StudyService service = getById(id);
        if (service == null) {
            throw new RuntimeException("学习服务不存在");
        }
        if (!service.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除");
        }
        removeById(id);
    }

    @Override
    public void increaseDownloadCount(Long id) {
        StudyService service = getById(id);
        if (service != null) {
            service.setDownloadCount(service.getDownloadCount() + 1);
            updateById(service);
        }
    }
}
