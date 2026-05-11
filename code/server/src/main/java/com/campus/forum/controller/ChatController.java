package com.campus.forum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.ChatMessage;
import com.campus.forum.entity.ChatSession;
import com.campus.forum.service.ChatService;
import com.campus.forum.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 私聊控制器
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    /**
     * 创建或获取会话
     */
    @PostMapping("/session")
    public Result<ChatSession> getOrCreateSession(@RequestBody Map<String, Long> params) {
        try {
            Long userId = UserContext.getUserId();
            Long otherUserId = params.get("otherUserId");
            if (userId == null) {
                return Result.error("用户未登录");
            }
            if (otherUserId == null) {
                return Result.error("对方用户ID不能为空");
            }
            if (userId.equals(otherUserId)) {
                return Result.error("不能与自己私聊");
            }
            ChatSession session = chatService.getOrCreateSession(userId, otherUserId);
            return Result.success(session);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发送消息
     */
    @PostMapping("/message")
    public Result<ChatMessage> sendMessage(@RequestBody ChatMessage message) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            if (message.getSessionId() == null) {
                return Result.error("会话ID不能为空");
            }
            if (message.getToUserId() == null) {
                return Result.error("接收用户ID不能为空");
            }
            ChatMessage result = chatService.sendMessage(
                message.getSessionId(),
                userId,
                message.getToUserId(),
                message.getContent(),
                message.getImageUrl(),
                message.getMessageType()
            );
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取会话列表
     */
    @GetMapping("/sessions")
    public Result<List<ChatSession>> getSessionList() {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            List<ChatSession> sessions = chatService.getSessionList(userId);
            return Result.success(sessions);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取消息列表
     */
    @GetMapping("/messages")
    public Result<Page<ChatMessage>> getMessageList(
            @RequestParam Long sessionId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            Page<ChatMessage> messages = chatService.getMessageList(sessionId, userId, current, size);
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 标记消息为已读
     */
    @PutMapping("/read/{sessionId}")
    public Result<String> markAsRead(@PathVariable Long sessionId) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            chatService.markMessagesAsRead(sessionId, userId);
            return Result.success("已标记为已读");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取未读消息数
     */
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.success(0L);
            }
            return Result.success(chatService.getUnreadCount(userId));
        } catch (Exception e) {
            return Result.success(0L);
        }
    }

    /**
     * 标记所有会话的消息为已读
     */
    @PutMapping("/read-all")
    public Result<String> markAllAsRead() {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            chatService.markAllMessagesAsRead(userId);
            return Result.success("已全部标记为已读");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
