package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.Post;

public interface PostService extends IService<Post> {
    /**
     * 发布帖子
     */
    void publishPost(Post post, Long userId);

    /**
     * 分页查询帖子
     * @param sectionId 板块ID
     * @param current 当前页
     * @param size 每页大小
     * @param keyword 关键词
     * @param userId 当前用户ID（可选，用于显示该用户待审核的帖子）
     */
    Page<Post> getPostPage(Long sectionId, Integer current, Integer size, String keyword, Long userId);

    /**
     * 分页查询帖子（支持排序类型）
     * @param sectionId 板块ID
     * @param current 当前页
     * @param size 每页大小
     * @param keyword 关键词
     * @param sortType 排序类型：recommend-推荐，latest-最新，hot-热门
     * @param userId 当前用户ID（可选，用于显示该用户待审核的帖子）
     */
    Page<Post> getPostPageWithSort(Long sectionId, Integer current, Integer size, String keyword, String sortType, Long userId);

    /**
     * 获取用户参与的帖子列表（评论过的帖子）
     */
    Page<Post> getParticipatedPosts(Long userId, Integer current, Integer size);
}
