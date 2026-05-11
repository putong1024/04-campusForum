package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("comment")
public class Comment extends BaseEntity {
    @TableField("post_id")
    private Long postId; // 兼容旧接口，当relatedType为post时使用
    @TableField("related_id")
    private Long relatedId; // 关联ID（帖子ID、跳蚤市场ID等）
    @TableField("related_type")
    private String relatedType; // 关联类型：post、flea_market等
    @TableField("user_id")
    private Long userId;
    @TableField("parent_id")
    private Long parentId; // 0表示顶级评论
    private String content;
    @TableField("is_anonymous")
    private Integer isAnonymous; // 0-否，1-是
    private Integer status; // 0-删除，1-正常
    @TableField("like_count")
    private Integer likeCount;
    
    // 用户信息（不映射到数据库，用于返回给前端）
    @TableField(exist = false)
    private User user;
    
    // 子评论列表（不映射到数据库，用于返回给前端）
    @TableField(exist = false)
    private java.util.List<Comment> children;
    
    // 被回复的用户信息（不映射到数据库，用于回复评论时显示）
    @TableField(exist = false)
    private User replyToUser;
}
