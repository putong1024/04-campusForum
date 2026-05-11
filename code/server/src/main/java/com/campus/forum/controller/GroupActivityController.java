package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.GroupActivity;
import com.campus.forum.service.GroupActivityService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 组局控制器
 */
@RestController
@RequestMapping("/group-activity")
public class GroupActivityController {

    @Autowired
    private GroupActivityService groupActivityService;

    /**
     * 发布组局
     */
    @PostMapping("/publish")
    public Result<String> publish(@RequestBody GroupActivity activity, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            groupActivityService.publish(activity, userId);
            return Result.success("发布成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 参与组局
     */
    @PostMapping("/participate/{id}")
    public Result<String> participate(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            groupActivityService.participate(id, userId);
            return Result.success("参与成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<Page<GroupActivity>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer category,
            HttpServletRequest request) {
        Long userId = null;
        try {
            userId = UserContext.getUserId();
        } catch (Exception e) {
            // 用户未登录，userId为null
        }
        return Result.success(groupActivityService.getPage(category, current, size, userId));
    }

    /**
     * 获取详情
     */
    @GetMapping("/{id}")
    public Result<GroupActivity> getById(@PathVariable Long id) {
        return Result.success(groupActivityService.getById(id));
    }

    /**
     * 更新组局
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody GroupActivity activity, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            groupActivityService.update(activity, userId);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除组局
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            String userType = UserContext.getUserType();
            GroupActivity activity = groupActivityService.getById(id);
            if (activity == null) {
                return Result.error("组局不存在");
            }
            if (!"admin".equals(userType) && !activity.getUserId().equals(userId)) {
                return Result.error("无权限删除");
            }
            groupActivityService.delete(id, userId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 隐藏组局
     */
    @PutMapping("/hide/{id}")
    public Result<String> hide(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            GroupActivity activity = groupActivityService.getById(id);
            if (activity == null) {
                return Result.error("组局不存在");
            }
            if (!activity.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            activity.setStatus(4); // 已取消（隐藏）
            groupActivityService.updateById(activity);
            return Result.success("已隐藏");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 展示组局
     */
    @PutMapping("/show/{id}")
    public Result<String> show(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            GroupActivity activity = groupActivityService.getById(id);
            if (activity == null) {
                return Result.error("组局不存在");
            }
            if (!activity.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            // 检查是否已满员
            if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                activity.setStatus(2); // 已满员
            } else {
                activity.setStatus(1); // 招募中（展示）
            }
            groupActivityService.updateById(activity);
            return Result.success("已展示");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员：列表查询
     */
    @GetMapping("/list")
    public Result<Page<GroupActivity>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer category,
            @RequestParam(required = false) Integer status) {
        Page<GroupActivity> page = new Page<>(current, size);
        LambdaQueryWrapper<GroupActivity> wrapper = new LambdaQueryWrapper<>();
        if (category != null) {
            wrapper.eq(GroupActivity::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(GroupActivity::getStatus, status);
        }
        wrapper.orderByDesc(GroupActivity::getCreateTime);
        return Result.success(groupActivityService.page(page, wrapper));
    }
}
