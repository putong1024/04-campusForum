package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 组局参与实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("group_activity_participant")
public class GroupActivityParticipant extends BaseEntity {
    @TableField("activity_id")
    private Long activityId;
    @TableField("user_id")
    private Long userId;
}
