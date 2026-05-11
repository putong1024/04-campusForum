package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学习服务实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("study_service")
public class StudyService extends BaseEntity {
    @TableField("user_id")
    private Long userId;
    private Integer type; // 1-资料分享，2-答疑专区，3-经验分享
    private String title;
    private String content;
    private String files; // JSON格式
    private String images; // JSON格式
    private String category; // 分类
    @TableField("view_count")
    private Integer viewCount;
    @TableField("like_count")
    private Integer likeCount;
    @TableField("download_count")
    private Integer downloadCount;
    private Integer status; // 1-正常，2-下架
}
