package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 失物招领实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lost_found")
public class LostFound extends BaseEntity {
    @TableField("user_id")
    private Long userId;
    private Integer type; // 1-失物，2-招领
    @TableField("item_name")
    private String itemName;
    private String location;
    private String description;
    private String images; // JSON格式
    private String contact;
    private Integer status; // 1-招领中，2-已找回，3-已下架
}
