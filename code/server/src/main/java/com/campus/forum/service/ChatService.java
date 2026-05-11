package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.ChatMessage;
import com.campus.forum.entity.ChatSession;

import java.util.List;

public interface ChatService extends IService<ChatSession> {
    /**
     * 创建或获取会话
     */
    ChatSession getOrCreateSession(Long userId1, Long userId2);
    
    /**
     * 发送消息
     */
    ChatMessage sendMessage(Long sessionId, Long fromUserId, Long toUserId, String content, String imageUrl, Integer messageType);
    
    /**
     * 获取用户的会话列表
     */
    List<ChatSession> getSessionList(Long userId);
    
    /**
     * 获取会话的消息列表
     */
    Page<ChatMessage> getMessageList(Long sessionId, Long userId, Integer current, Integer size);
    
    /**
     * 标记消息为已读
     */
    void markMessagesAsRead(Long sessionId, Long userId);
    
    /**
     * 获取未读消息数
     */
    Long getUnreadCount(Long userId);
    
    /**
     * 标记所有会话的消息为已读
     */
    void markAllMessagesAsRead(Long userId);
}
