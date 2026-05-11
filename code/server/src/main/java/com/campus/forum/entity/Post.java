package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帖子实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("post")
public class Post extends BaseEntity {
    @TableField("section_id")
    private Long sectionId;
    @TableField("user_id")
    private Long userId;
    private String title;
    private String content;
    private String images; // JSON格式
    @TableField("is_anonymous")
    private Integer isAnonymous; // 0-否，1-是
    private Integer status; // 0-待审核，1-正常，2-下架，3-删除
    @TableField("audit_status")
    private Integer auditStatus; // 0-待审核，1-通过，2-拒绝
    @TableField("audit_reason")
    private String auditReason;
    @TableField("view_count")
    private Integer viewCount;
    @TableField("like_count")
    private Integer likeCount;
    @TableField("comment_count")
    private Integer commentCount;
    @TableField("is_top")
    private Integer isTop;
    @TableField("is_hot")
    private Integer isHot;
}
