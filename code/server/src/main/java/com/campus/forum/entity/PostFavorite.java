package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帖子收藏实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("post_favorite")
public class PostFavorite extends BaseEntity {
    @TableField("post_id")
    private Long postId;
    @TableField("user_id")
    private Long userId;
}
