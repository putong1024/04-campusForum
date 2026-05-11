package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.Admin;
import com.campus.forum.entity.Comment;
import com.campus.forum.entity.Post;
import com.campus.forum.entity.User;
import com.campus.forum.service.AdminService;
import com.campus.forum.service.CommentService;
import com.campus.forum.service.ForumSectionService;
import com.campus.forum.service.PostService;
import com.campus.forum.service.UserService;
import com.campus.forum.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private ForumSectionService sectionService;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody Admin admin) {
        try {
            String token = adminService.login(admin.getUsername(), admin.getPassword());
            return Result.success("登录成功", token);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员列表
     */
    @GetMapping("/list")
    public Result<Page<Admin>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<Admin> page = new Page<>(current, size);
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Admin::getUsername, keyword)
                    .or().like(Admin::getRealName, keyword);
        }
        wrapper.orderByDesc(Admin::getCreateTime);
        return Result.success(adminService.page(page, wrapper));
    }

    /**
     * 新增管理员
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody Admin admin) {
        Admin exist = adminService.getByUsername(admin.getUsername());
        if (exist != null) {
            return Result.error("用户名已存在");
        }
        admin.setPassword(PasswordUtil.encode(admin.getPassword()));
        adminService.save(admin);
        return Result.success("添加成功");
    }

    /**
     * 修改管理员
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Admin admin) {
        if (admin.getPassword() != null && !admin.getPassword().isEmpty()) {
            admin.setPassword(PasswordUtil.encode(admin.getPassword()));
        }
        adminService.updateById(admin);
        return Result.success("修改成功");
    }

    /**
     * 删除管理员
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        adminService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 基础统计
            long userCount = userService.count();
            long postCount = postService.count();
            long commentCount = commentService.count();
            long sectionCount = sectionService.count();
            
            // 待审核帖子数
            long pendingPostCount = postService.count(
                new LambdaQueryWrapper<Post>()
                    .eq(Post::getAuditStatus, 0)
            );
            
            // 今日新增
            long todayUserCount = userService.count(
                new LambdaQueryWrapper<User>()
                    .ge(User::getCreateTime, java.time.LocalDate.now().atStartOfDay())
            );
            long todayPostCount = postService.count(
                new LambdaQueryWrapper<Post>()
                    .ge(Post::getCreateTime, java.time.LocalDate.now().atStartOfDay())
            );
            long todayCommentCount = commentService.count(
                new LambdaQueryWrapper<Comment>()
                    .ge(Comment::getCreateTime, java.time.LocalDate.now().atStartOfDay())
            );
            
            // 最近7天的数据趋势（简化版，返回最近7天的每日统计）
            Map<String, Long> trendData = new HashMap<>();
            for (int i = 6; i >= 0; i--) {
                java.time.LocalDate date = java.time.LocalDate.now().minusDays(i);
                java.time.LocalDateTime startOfDay = date.atStartOfDay();
                java.time.LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();
                
                long dayPostCount = postService.count(
                    new LambdaQueryWrapper<Post>()
                        .ge(Post::getCreateTime, startOfDay)
                        .lt(Post::getCreateTime, endOfDay)
                );
                trendData.put(date.toString(), dayPostCount);
            }
            
            // 最近待审核的帖子（前5条）
            List<Post> pendingPosts = postService.list(
                new LambdaQueryWrapper<Post>()
                    .eq(Post::getAuditStatus, 0)
                    .orderByDesc(Post::getCreateTime)
                    .last("LIMIT 5")
            );
            
            stats.put("userCount", userCount);
            stats.put("postCount", postCount);
            stats.put("commentCount", commentCount);
            stats.put("sectionCount", sectionCount);
            stats.put("pendingPostCount", pendingPostCount);
            stats.put("todayUserCount", todayUserCount);
            stats.put("todayPostCount", todayPostCount);
            stats.put("todayCommentCount", todayCommentCount);
            stats.put("trendData", trendData);
            stats.put("pendingPosts", pendingPosts);
            
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }
}
