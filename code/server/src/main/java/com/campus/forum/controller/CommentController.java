package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.Comment;
import com.campus.forum.entity.Post;
import com.campus.forum.service.CommentService;
import com.campus.forum.service.PostService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private PostService postService;

    /**
     * 发表评论
     * 支持两种方式：
     * 1. 使用postId（兼容旧接口）
     * 2. 使用relatedId和relatedType（新接口，支持跳蚤市场等）
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody Comment comment, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            // 如果传了relatedId和relatedType，使用新接口
            if (comment.getRelatedId() != null && comment.getRelatedType() != null) {
                commentService.addCommentByRelated(comment, userId);
            } else {
                // 否则使用旧的postId接口
                commentService.addComment(comment, userId);
            }
            return Result.success("评论成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询评论
     * 支持两种方式：
     * 1. 使用postId（兼容旧接口）
     * 2. 使用relatedId和relatedType（新接口，支持跳蚤市场等）
     */
    @GetMapping("/page")
    public Result<Page<Comment>> page(
            @RequestParam(required = false) Long postId,
            @RequestParam(required = false) Long relatedId,
            @RequestParam(required = false) String relatedType,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        // 兼容旧接口：如果传了postId，使用postId
        if (postId != null) {
            return Result.success(commentService.getCommentPage(postId, current, size));
        }
        // 新接口：使用relatedId和relatedType
        if (relatedId != null && relatedType != null) {
            return Result.success(commentService.getCommentPageByRelated(relatedId, relatedType, current, size));
        }
        return Result.error("参数错误：需要提供postId或(relatedId和relatedType)");
    }

    /**
     * 根据关联ID和类型分页查询评论（新接口）
     */
    @GetMapping("/page-by-related")
    public Result<Page<Comment>> pageByRelated(
            @RequestParam Long relatedId,
            @RequestParam String relatedType,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(commentService.getCommentPageByRelated(relatedId, relatedType, current, size));
    }

    /**
     * 管理员：评论列表
     */
    @GetMapping("/list")
    public Result<Page<Comment>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long postId) {
        Page<Comment> page = new Page<>(current, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        if (postId != null) {
            wrapper.eq(Comment::getPostId, postId);
        }
        wrapper.eq(Comment::getStatus, 1)
                .orderByDesc(Comment::getCreateTime);
        return Result.success(commentService.page(page, wrapper));
    }

    /**
     * 删除评论
     * 用户无论是否匿名都可以删除自己的评论
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        try {
            Comment comment = commentService.getById(id);
            if (comment == null) {
                return Result.error("评论不存在");
            }
            Long userId = UserContext.getUserId();
            String userType = UserContext.getUserType();
            // 只有管理员或评论作者可以删除（无论是否匿名）
            if (!"admin".equals(userType)) {
                if (userId == null) {
                    return Result.error("请先登录");
                }
                if (comment.getUserId() == null || !comment.getUserId().equals(userId)) {
                    return Result.error("无权限删除");
                }
            }
            comment.setStatus(0);
            commentService.updateById(comment);
            // 更新帖子评论数（仅当是post类型时）
            if (comment.getPostId() != null) {
                Post post = postService.getById(comment.getPostId());
                if (post != null) {
                    post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
                    postService.updateById(post);
                }
            }
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}
