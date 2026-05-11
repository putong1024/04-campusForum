package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.PostLike;

public interface PostLikeService extends IService<PostLike> {
    /**
     * 点赞/取消点赞
     */
    boolean toggleLike(Long postId, Long userId);
}
