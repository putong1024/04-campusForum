package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 组局实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("group_activity")
public class GroupActivity extends BaseEntity {
    @TableField("user_id")
    private Long userId;
    private Integer category; // 1-拼车，2-游戏组局，3-外出组局，4-其他
    private String title;
    private String description;
    private String location;
    @TableField("activity_time")
    private LocalDateTime activityTime;
    @TableField("max_participants")
    private Integer maxParticipants;
    @TableField("current_participants")
    private Integer currentParticipants;
    private String contact;
    private Integer status; // 1-招募中，2-已满员，3-已结束，4-已取消
}
