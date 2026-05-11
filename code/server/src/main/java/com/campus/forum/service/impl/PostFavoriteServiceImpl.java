package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.PostFavorite;
import com.campus.forum.mapper.PostFavoriteMapper;
import com.campus.forum.service.PostFavoriteService;
import org.springframework.stereotype.Service;

@Service
public class PostFavoriteServiceImpl extends ServiceImpl<PostFavoriteMapper, PostFavorite> implements PostFavoriteService {

    @Override
    public boolean toggleFavorite(Long postId, Long userId) {
        LambdaQueryWrapper<PostFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostFavorite::getPostId, postId)
                .eq(PostFavorite::getUserId, userId);
        PostFavorite favorite = getOne(wrapper);
        
        if (favorite != null) {
            // 取消收藏
            removeById(favorite);
            return false;
        } else {
            // 收藏
            PostFavorite newFavorite = new PostFavorite();
            newFavorite.setPostId(postId);
            newFavorite.setUserId(userId);
            save(newFavorite);
            return true;
        }
    }
}
