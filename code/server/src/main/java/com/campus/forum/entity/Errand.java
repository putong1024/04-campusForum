package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 跑腿需求实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("errand")
public class Errand extends BaseEntity {
    @TableField("user_id")
    private Long userId;
    private Integer type; // 1-需求，2-服务
    private String title;
    private String description;
    private String location;
    private LocalDateTime deadline;
    private BigDecimal fee;
    private String contact;
    private String images; // JSON格式，支持图片和视频
    private Integer status; // 1-进行中，2-已完成，3-已取消，4-已过期
}
