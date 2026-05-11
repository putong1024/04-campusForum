package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 论坛板块实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("forum_section")
public class ForumSection extends BaseEntity {
    private String name;
    private String description;
    private String icon;
    private Integer type; // 1-普通板块，2-表白墙/讨论贴板块（通过isAnonymous区分：1-表白墙强制匿名，0-讨论贴可选匿名）
    @TableField("is_anonymous")
    private Integer isAnonymous; // 0-否，1-是
    @TableField("is_enabled")
    private Integer isEnabled; // 0-禁用，1-启用
    @TableField("sort_order")
    private Integer sortOrder;
    @TableField(value = "post_count", exist = false)
    @JsonProperty("postCount")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private Integer postCount;
}
