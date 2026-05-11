package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 私聊会话实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_session")
public class ChatSession extends BaseEntity {
    @TableField("user1_id")
    private Long user1Id; // 较小的用户ID
    
    @TableField("user2_id")
    private Long user2Id; // 较大的用户ID
    
    @TableField("last_message_id")
    private Long lastMessageId;
    
    @TableField("last_message_time")
    private LocalDateTime lastMessageTime;
    
    @TableField("user1_unread_count")
    private Integer user1UnreadCount;
    
    @TableField("user2_unread_count")
    private Integer user2UnreadCount;
    
    // 不映射到数据库，用于返回给前端
    @TableField(exist = false)
    private User otherUser; // 对方用户信息
    
    @TableField(exist = false)
    private ChatMessage lastMessage; // 最后一条消息
    
    @TableField(exist = false)
    private Integer unreadCount; // 当前用户的未读消息数
}
