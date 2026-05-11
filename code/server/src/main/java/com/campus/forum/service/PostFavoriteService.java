package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.PostFavorite;

public interface PostFavoriteService extends IService<PostFavorite> {
    /**
     * 收藏/取消收藏
     */
    boolean toggleFavorite(Long postId, Long userId);
}
