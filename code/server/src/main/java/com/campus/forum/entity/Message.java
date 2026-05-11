package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 消息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("message")
public class Message extends BaseEntity {
    @TableField("from_user_id")
    private Long fromUserId;
    @TableField("to_user_id")
    private Long toUserId;
    private Integer type; // 1-私信，2-@提醒，3-点赞，4-评论，5-系统通知
    @TableField("related_id")
    private Long relatedId; // 关联ID
    private String content;
    @TableField("is_read")
    private Integer isRead; // 0-未读，1-已读
}
