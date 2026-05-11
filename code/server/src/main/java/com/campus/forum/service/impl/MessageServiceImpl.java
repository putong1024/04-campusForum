package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.Message;
import com.campus.forum.mapper.MessageMapper;
import com.campus.forum.service.MessageService;
import org.springframework.stereotype.Service;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Override
    public void sendMessage(Message message) {
        message.setIsRead(0);
        save(message);
    }

    @Override
    public Page<Message> getUserMessages(Long userId, Integer type, Integer current, Integer size) {
        Page<Message> page = new Page<>(current, size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getToUserId, userId);
        if (type != null) {
            wrapper.eq(Message::getType, type);
        }
        wrapper.orderByDesc(Message::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public void markAsRead(Long messageId, Long userId) {
        Message message = getById(messageId);
        if (message != null && message.getToUserId().equals(userId)) {
            message.setIsRead(1);
            updateById(message);
        }
    }

    @Override
    public Long getUnreadCount(Long userId) {
        // 排除私信消息（type=1），因为私信消息应该只通过ChatMessage表统计
        return lambdaQuery()
                .eq(Message::getToUserId, userId)
                .eq(Message::getIsRead, 0)
                .ne(Message::getType, 1) // 排除私信类型
                .count();
    }
}
