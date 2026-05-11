package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.ChatMessage;
import com.campus.forum.entity.ChatSession;
import com.campus.forum.entity.Message;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.ChatMessageMapper;
import com.campus.forum.mapper.ChatSessionMapper;
import com.campus.forum.mapper.UserMapper;
import com.campus.forum.service.ChatService;
import com.campus.forum.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ChatServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatService {

    @Autowired
    private ChatMessageMapper chatMessageMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private MessageService messageService;

    @Override
    @Transactional
    public ChatSession getOrCreateSession(Long userId1, Long userId2) {
        // 确保 user1_id < user2_id
        Long user1Id = userId1 < userId2 ? userId1 : userId2;
        Long user2Id = userId1 < userId2 ? userId2 : userId1;
        
        // 查找现有会话
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getUser1Id, user1Id)
               .eq(ChatSession::getUser2Id, user2Id);
        ChatSession session = getOne(wrapper);
        
        if (session == null) {
            // 创建新会话
            session = new ChatSession();
            session.setUser1Id(user1Id);
            session.setUser2Id(user2Id);
            session.setUser1UnreadCount(0);
            session.setUser2UnreadCount(0);
            save(session);
        }
        
        // 填充对方用户信息
        Long otherUserId = user1Id.equals(userId1) ? user2Id : user1Id;
        User otherUser = userMapper.selectById(otherUserId);
        session.setOtherUser(otherUser);
        
        // 设置当前用户的未读数
        if (user1Id.equals(userId1)) {
            session.setUnreadCount(session.getUser1UnreadCount());
        } else {
            session.setUnreadCount(session.getUser2UnreadCount());
        }
        
        return session;
    }

    @Override
    @Transactional
    public ChatMessage sendMessage(Long sessionId, Long fromUserId, Long toUserId, String content, String imageUrl, Integer messageType) {
        // 检查用户是否被禁言
        User user = userMapper.selectById(fromUserId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() == 2) {
            // 检查禁言是否过期
            if (user.getMuteEndTime() != null && user.getMuteEndTime().isAfter(LocalDateTime.now())) {
                String timeStr = user.getMuteEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                throw new RuntimeException("您已被禁言，无法发送私聊消息" + 
                    (user.getMuteReason() != null ? "，原因：" + user.getMuteReason() : "") + 
                    "，解禁时间：" + timeStr);
            }
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("您的账号已被封禁，无法发送私聊消息");
        }
        
        // 创建消息
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setFromUserId(fromUserId);
        message.setToUserId(toUserId);
        message.setContent(content);
        message.setImageUrl(imageUrl);
        message.setMessageType(messageType != null ? messageType : (imageUrl != null ? 2 : 1));
        message.setIsRead(0);
        chatMessageMapper.insert(message);
        
        // 更新会话信息
        ChatSession session = getById(sessionId);
        if (session != null) {
            session.setLastMessageId(message.getId());
            session.setLastMessageTime(message.getCreateTime());
            
            // 更新未读数
            if (session.getUser1Id().equals(toUserId)) {
                session.setUser1UnreadCount(session.getUser1UnreadCount() + 1);
            } else {
                session.setUser2UnreadCount(session.getUser2UnreadCount() + 1);
            }
            
            updateById(session);
        }
        
        // 在消息中心创建提醒消息
        Message noticeMessage = new Message();
        noticeMessage.setFromUserId(fromUserId);
        noticeMessage.setToUserId(toUserId);
        noticeMessage.setType(1); // 私信
        Integer msgType = message.getMessageType();
        noticeMessage.setContent((msgType != null && msgType == 2) ? "[图片]" : (content != null ? content : ""));
        noticeMessage.setIsRead(0);
        messageService.sendMessage(noticeMessage);
        
        // 填充发送者信息
        User fromUser = userMapper.selectById(fromUserId);
        message.setFromUser(fromUser);
        
        return message;
    }

    @Override
    public List<ChatSession> getSessionList(Long userId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(ChatSession::getUser1Id, userId).or().eq(ChatSession::getUser2Id, userId))
               .orderByDesc(ChatSession::getLastMessageTime);
        List<ChatSession> sessions = list(wrapper);
        
        // 填充用户信息和最后一条消息
        for (ChatSession session : sessions) {
            Long otherUserId = session.getUser1Id().equals(userId) ? session.getUser2Id() : session.getUser1Id();
            User otherUser = userMapper.selectById(otherUserId);
            session.setOtherUser(otherUser);
            
            // 设置未读数
            if (session.getUser1Id().equals(userId)) {
                session.setUnreadCount(session.getUser1UnreadCount());
            } else {
                session.setUnreadCount(session.getUser2UnreadCount());
            }
            
            // 获取最后一条消息
            if (session.getLastMessageId() != null) {
                ChatMessage lastMessage = chatMessageMapper.selectById(session.getLastMessageId());
                session.setLastMessage(lastMessage);
            }
        }
        
        return sessions;
    }

    @Override
    public Page<ChatMessage> getMessageList(Long sessionId, Long userId, Integer current, Integer size) {
        Page<ChatMessage> page = new Page<>(current, size);
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
               .orderByDesc(ChatMessage::getCreateTime);
        Page<ChatMessage> result = chatMessageMapper.selectPage(page, wrapper);
        
        // 填充发送者信息
        for (ChatMessage message : result.getRecords()) {
            User fromUser = userMapper.selectById(message.getFromUserId());
            message.setFromUser(fromUser);
        }
        
        return result;
    }

    @Override
    @Transactional
    public void markMessagesAsRead(Long sessionId, Long userId) {
        // 标记该会话中所有未读消息为已读
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
               .eq(ChatMessage::getToUserId, userId)
               .eq(ChatMessage::getIsRead, 0);
        List<ChatMessage> unreadMessages = chatMessageMapper.selectList(wrapper);
        
        for (ChatMessage message : unreadMessages) {
            message.setIsRead(1);
            chatMessageMapper.updateById(message);
        }
        
        // 更新会话未读数
        ChatSession session = getById(sessionId);
        if (session != null) {
            if (session.getUser1Id().equals(userId)) {
                session.setUser1UnreadCount(0);
            } else {
                session.setUser2UnreadCount(0);
            }
            updateById(session);
        }
    }

    @Override
    public Long getUnreadCount(Long userId) {
        List<ChatSession> sessions = getSessionList(userId);
        return sessions.stream()
                .mapToLong(session -> {
                    if (session.getUser1Id().equals(userId)) {
                        return session.getUser1UnreadCount();
                    } else {
                        return session.getUser2UnreadCount();
                    }
                })
                .sum();
    }

    @Override
    @Transactional
    public void markAllMessagesAsRead(Long userId) {
        // 获取用户的所有会话
        List<ChatSession> sessions = getSessionList(userId);
        
        // 标记所有会话的消息为已读
        for (ChatSession session : sessions) {
            markMessagesAsRead(session.getId(), userId);
        }
    }
}
