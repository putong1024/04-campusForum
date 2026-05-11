package com.campus.forum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.Message;
import com.campus.forum.service.MessageService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    /**
     * 发送私信
     */
    @PostMapping("/send")
    public Result<String> send(@RequestBody Message message, HttpServletRequest request) {
        try {
            Long fromUserId = UserContext.getUserId();
            message.setFromUserId(fromUserId);
            message.setType(1); // 私信
            messageService.sendMessage(message);
            return Result.success("发送成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取我的消息列表
     */
    @GetMapping("/my-messages")
    public Result<Page<Message>> getMyMessages(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            return Result.success(messageService.getUserMessages(userId, type, current, size));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount(HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.success(0L);
            }
            return Result.success(messageService.getUnreadCount(userId));
        } catch (Exception e) {
            return Result.success(0L);
        }
    }

    /**
     * 标记为已读
     */
    @PutMapping("/read/{id}")
    public Result<String> markAsRead(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            messageService.markAsRead(id, userId);
            return Result.success("已标记为已读");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
