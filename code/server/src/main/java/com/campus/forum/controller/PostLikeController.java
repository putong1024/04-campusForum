package com.campus.forum.controller;

import com.campus.forum.common.Result;
import com.campus.forum.service.PostLikeService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 帖子点赞控制器
 */
@RestController
@RequestMapping("/post-like")
public class PostLikeController {

    @Autowired
    private PostLikeService postLikeService;

    /**
     * 点赞/取消点赞
     */
    @PostMapping("/toggle/{postId}")
    public Result<Boolean> toggleLike(@PathVariable Long postId, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            boolean isLiked = postLikeService.toggleLike(postId, userId);
            return Result.success(isLiked ? "点赞成功" : "取消点赞", isLiked);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
