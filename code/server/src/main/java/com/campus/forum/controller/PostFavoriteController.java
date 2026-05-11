package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.Post;
import com.campus.forum.entity.PostFavorite;
import com.campus.forum.mapper.PostMapper;
import com.campus.forum.service.PostFavoriteService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 帖子收藏控制器
 */
@RestController
@RequestMapping("/post-favorite")
public class PostFavoriteController {

    @Autowired
    private PostFavoriteService postFavoriteService;

    @Autowired
    private PostMapper postMapper;

    /**
     * 收藏/取消收藏
     */
    @PostMapping("/toggle/{postId}")
    public Result<Boolean> toggleFavorite(@PathVariable Long postId, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            boolean isFavorited = postFavoriteService.toggleFavorite(postId, userId);
            return Result.success(isFavorited ? "收藏成功" : "取消收藏", isFavorited);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取我的收藏列表
     */
    @GetMapping("/my-favorites")
    public Result<Page<Post>> getMyFavorites(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            Page<PostFavorite> favoritePage = new Page<>(current, size);
            LambdaQueryWrapper<PostFavorite> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PostFavorite::getUserId, userId)
                    .orderByDesc(PostFavorite::getCreateTime);
            Page<PostFavorite> favorites = postFavoriteService.page(favoritePage, wrapper);
            
            // 获取收藏的帖子
            List<Long> postIds = favorites.getRecords().stream()
                    .map(PostFavorite::getPostId)
                    .collect(Collectors.toList());
            
            if (postIds.isEmpty()) {
                return Result.success(new Page<>(current, size));
            }
            
            Page<Post> postPage = new Page<>(current, size);
            LambdaQueryWrapper<Post> postWrapper = new LambdaQueryWrapper<>();
            postWrapper.in(Post::getId, postIds)
                    .eq(Post::getStatus, 1)
                    .orderByDesc(Post::getCreateTime);
            Page<Post> posts = postMapper.selectPage(postPage, postWrapper);
            posts.setTotal(favorites.getTotal());
            
            return Result.success(posts);
        } catch (Exception e) {
            return Result.error("获取收藏列表失败: " + e.getMessage());
        }
    }
}
