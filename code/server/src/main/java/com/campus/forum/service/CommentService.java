package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.Comment;

public interface CommentService extends IService<Comment> {
    /**
     * 发表评论（使用postId，兼容旧接口）
     */
    void addComment(Comment comment, Long userId);

    /**
     * 发表评论（使用relatedId和relatedType，新接口）
     */
    void addCommentByRelated(Comment comment, Long userId);

    /**
     * 分页查询评论（使用postId，兼容旧接口）
     */
    Page<Comment> getCommentPage(Long postId, Integer current, Integer size);

    /**
     * 分页查询评论（使用relatedId和relatedType，新接口）
     */
    Page<Comment> getCommentPageByRelated(Long relatedId, String relatedType, Integer current, Integer size);
}
