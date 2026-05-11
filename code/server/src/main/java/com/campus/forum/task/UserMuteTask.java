package com.campus.forum.task;

import com.campus.forum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 用户禁言定时任务
 * 定期检查并自动解禁过期的禁言用户
 */
@Component
public class UserMuteTask {

    @Autowired
    private UserService userService;

    /**
     * 每5分钟执行一次，检查并解禁过期的禁言用户
     */
    @Scheduled(fixedRate = 300000) // 5分钟 = 300000毫秒
    public void checkAndUnmuteExpiredUsers() {
        try {
            userService.checkAndUnmuteExpiredUsers();
        } catch (Exception e) {
            // 记录日志，但不抛出异常，避免影响定时任务
            System.err.println("自动解禁用户任务执行失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
