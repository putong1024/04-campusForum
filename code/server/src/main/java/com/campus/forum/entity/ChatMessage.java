package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 私聊消息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_message")
public class ChatMessage extends BaseEntity {
    @TableField("session_id")
    private Long sessionId;
    
    @TableField("from_user_id")
    private Long fromUserId;
    
    @TableField("to_user_id")
    private Long toUserId;
    
    private String content; // 文本消息内容
    
    @TableField("image_url")
    private String imageUrl; // 图片消息URL
    
    @TableField("message_type")
    private Integer messageType; // 1-文本，2-图片
    
    @TableField("is_read")
    private Integer isRead; // 0-未读，1-已读
    
    // 不映射到数据库，用于返回给前端
    @TableField(exist = false)
    private User fromUser; // 发送者信息
}
