package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.Message;

public interface MessageService extends IService<Message> {
    /**
     * 发送消息
     */
    void sendMessage(Message message);

    /**
     * 分页查询用户消息
     */
    Page<Message> getUserMessages(Long userId, Integer type, Integer current, Integer size);

    /**
     * 标记为已读
     */
    void markAsRead(Long messageId, Long userId);

    /**
     * 获取未读消息数量
     */
    Long getUnreadCount(Long userId);
}
