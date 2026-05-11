package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 校园公告实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("campus_notice")
public class CampusNotice extends BaseEntity {
    private Integer type; // 1-校历，2-校车时间，3-校园地图
    private String title;
    private String content;
    @TableField("file_url")
    private String fileUrl;
    @TableField("image_url")
    private String imageUrl;
    @TableField("is_enabled")
    private Integer isEnabled; // 0-禁用，1-启用
}
