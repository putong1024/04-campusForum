package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.Post;
import com.campus.forum.service.PostService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 帖子控制器
 */
@RestController
@RequestMapping("/post")
public class PostController {

    @Autowired
    private PostService postService;

    /**
     * 发布帖子
     */
    @PostMapping("/publish")
    public Result<String> publish(@RequestBody Post post, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            
            // 如果userId为null，说明过滤器没有正确验证，这不应该发生
            if (userId == null) {
                return Result.error("请先登录");
            }
            
            postService.publishPost(post, userId);
            return Result.success("发布成功，等待审核");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询帖子
     */
    @GetMapping("/page")
    public Result<Page<Post>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sortType,
            HttpServletRequest request) {
        // 获取当前用户ID（可能为null，如果未登录）
        Long userId = UserContext.getUserId();
        if (sortType != null && !sortType.isEmpty()) {
            return Result.success(postService.getPostPageWithSort(sectionId, current, size, keyword, sortType, userId));
        }
        return Result.success(postService.getPostPage(sectionId, current, size, keyword, userId));
    }

    /**
     * 获取帖子详情
     * 规则：
     * 1. 审核通过的帖子（status=1, auditStatus=1）：任何人都可以查看
     * 2. 未审核通过的帖子：只有发布者自己可以查看（匿名帖子除外，因为无法判断是否是自己的）
     */
    @GetMapping("/{id}")
    public Result<Post> getById(@PathVariable Long id, HttpServletRequest request) {
        Post post = postService.getById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        
        // 如果帖子已删除，不允许查看
        if (post.getStatus() == 3) {
            return Result.error("帖子已删除");
        }
        
        // 获取当前用户ID（可能为null，如果未登录）
        Long currentUserId = UserContext.getUserId();
        String userType = UserContext.getUserType();
        boolean isAdmin = "admin".equals(userType);
        
        // 判断是否可以查看
        boolean canView = false;
        
        // 情况1：审核通过的帖子，任何人都可以查看
        if (post.getStatus() == 1 && post.getAuditStatus() == 1) {
            canView = true;
        }
        // 情况2：管理员可以查看所有帖子
        else if (isAdmin) {
            canView = true;
        }
        // 情况3：未审核通过的帖子，只有发布者自己可以查看（匿名帖子也记录userId，所以可以判断）
        else if (post.getUserId() != null && currentUserId != null && post.getUserId().equals(currentUserId)) {
            canView = true;
        }
        
        if (!canView) {
            return Result.error("无权限查看此帖子或帖子未通过审核");
        }
        
        // 只有审核通过的帖子才增加浏览量
        if (post.getStatus() == 1 && post.getAuditStatus() == 1) {
            post.setViewCount(post.getViewCount() + 1);
            postService.updateById(post);
        }
        
        return Result.success(post);
    }

    /**
     * 管理员：帖子列表
     */
    @GetMapping("/list")
    public Result<Page<Post>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Post> page = new Page<>(current, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (sectionId != null) {
            wrapper.eq(Post::getSectionId, sectionId);
        }
        if (userId != null) {
            wrapper.eq(Post::getUserId, userId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Post::getTitle, keyword)
                    .or().like(Post::getContent, keyword));
        }
        if (status != null) {
            wrapper.eq(Post::getStatus, status);
        }
        wrapper.orderByDesc(Post::getCreateTime);
        return Result.success(postService.page(page, wrapper));
    }

    /**
     * 管理员：审核帖子
     */
    @PostMapping("/audit")
    public Result<String> audit(@RequestBody Post post) {
        Post p = postService.getById(post.getId());
        p.setAuditStatus(post.getAuditStatus());
        p.setAuditReason(post.getAuditReason());
        if (post.getAuditStatus() == 1) {
            p.setStatus(1); // 审核通过，状态改为正常
        } else {
            p.setStatus(2); // 审核拒绝，状态改为下架
        }
        postService.updateById(p);
        return Result.success("审核完成");
    }

    /**
     * 管理员：更新帖子状态
     */
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestBody Post post) {
        postService.updateById(post);
        return Result.success("更新成功");
    }

    /**
     * 用户：获取自己的帖子列表
     */
    @GetMapping("/my-posts")
    public Result<Page<Post>> getMyPosts(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = UserContext.getUserId();
        Page<Post> page = new Page<>(current, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getUserId, userId);
        wrapper.ne(Post::getStatus, 3); // 不包含已删除的
        wrapper.orderByDesc(Post::getCreateTime);
        return Result.success(postService.page(page, wrapper));
    }

    /**
     * 用户：获取参与的帖子列表（评论过的帖子）
     */
    @GetMapping("/participated-posts")
    public Result<Page<Post>> getParticipatedPosts(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            Page<Post> page = postService.getParticipatedPosts(userId, current, size);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户：编辑自己的帖子
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Post post, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            Post existingPost = postService.getById(post.getId());
            if (existingPost == null) {
                return Result.error("帖子不存在");
            }
            // 检查权限：只能编辑自己的帖子
            if (!existingPost.getUserId().equals(userId)) {
                return Result.error("无权限编辑此帖子");
            }
            // 如果帖子已审核通过，编辑后需要重新审核
            if (existingPost.getAuditStatus() == 1 && existingPost.getStatus() == 1) {
                post.setAuditStatus(0); // 重新设置为待审核
                post.setStatus(0); // 状态改为待审核
            }
            // 更新帖子内容
            existingPost.setTitle(post.getTitle());
            existingPost.setContent(post.getContent());
            existingPost.setImages(post.getImages());
            existingPost.setIsAnonymous(post.getIsAnonymous());
            if (post.getAuditStatus() != null) {
                existingPost.setAuditStatus(post.getAuditStatus());
            }
            if (post.getStatus() != null) {
                existingPost.setStatus(post.getStatus());
            }
            postService.updateById(existingPost);
            return Result.success("编辑成功" + (post.getAuditStatus() == 0 ? "，等待重新审核" : ""));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户：隐藏自己的帖子（下架）
     */
    @PutMapping("/hide/{id}")
    public Result<String> hide(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            Post post = postService.getById(id);
            if (post == null) {
                return Result.error("帖子不存在");
            }
            if (!post.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            post.setStatus(2); // 下架（隐藏）
            postService.updateById(post);
            return Result.success("已隐藏");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户：展示自己的帖子（上架）
     */
    @PutMapping("/show/{id}")
    public Result<String> show(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            Post post = postService.getById(id);
            if (post == null) {
                return Result.error("帖子不存在");
            }
            if (!post.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            // 只有审核通过的帖子才能展示
            if (post.getAuditStatus() != 1) {
                return Result.error("帖子未通过审核，无法展示");
            }
            post.setStatus(1); // 正常（展示）
            postService.updateById(post);
            return Result.success("已展示");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户：删除自己的帖子
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            String userType = UserContext.getUserType();
            Post post = postService.getById(id);
            if (post == null) {
                return Result.error("帖子不存在");
            }
            // 检查权限：只能删除自己的帖子，管理员可以删除任何帖子
            if (!"admin".equals(userType) && !post.getUserId().equals(userId)) {
                return Result.error("无权限删除此帖子");
            }
            // 软删除：将状态改为删除
            post.setStatus(3);
            postService.updateById(post);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
