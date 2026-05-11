package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 学生用户实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
public class User extends BaseEntity {
    @TableField("student_id")
    private String studentId;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String signature;
    private String email;
    private String phone;
    private Integer status; // 0-封禁，1-正常，2-禁言
    @TableField("mute_end_time")
    private LocalDateTime muteEndTime;
    @TableField("mute_reason")
    private String muteReason;
    @TableField("post_count")
    private Integer postCount;
    @TableField("comment_count")
    private Integer commentCount;
    @TableField("follower_count")
    private Integer followerCount;
    @TableField("following_count")
    private Integer followingCount;
    
    // 用于密码修改时的原密码验证，不映射到数据库
    @TableField(exist = false)
    private String oldPassword;
}
