package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.LostFound;
import com.campus.forum.service.LostFoundService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 失物招领控制器
 */
@RestController
@RequestMapping("/lost-found")
public class LostFoundController {

    @Autowired
    private LostFoundService lostFoundService;

    /**
     * 发布失物/招领信息
     */
    @PostMapping("/publish")
    public Result<String> publish(@RequestBody LostFound lostFound, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            lostFoundService.publish(lostFound, userId);
            return Result.success("发布成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询失物信息
     */
    @GetMapping("/lost/page")
    public Result<Page<LostFound>> getLostPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = UserContext.getUserId(); // 可能为null
        return Result.success(lostFoundService.getPage(1, current, size, userId));
    }

    /**
     * 分页查询招领信息
     */
    @GetMapping("/found/page")
    public Result<Page<LostFound>> getFoundPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = UserContext.getUserId(); // 可能为null
        return Result.success(lostFoundService.getPage(2, current, size, userId));
    }

    /**
     * 获取详情
     */
    @GetMapping("/{id}")
    public Result<LostFound> getById(@PathVariable Long id) {
        return Result.success(lostFoundService.getById(id));
    }

    /**
     * 更新失物/招领信息
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody LostFound lostFound, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            LostFound existing = lostFoundService.getById(lostFound.getId());
            if (existing == null) {
                return Result.error("信息不存在");
            }
            if (!existing.getUserId().equals(userId)) {
                return Result.error("无权限编辑");
            }
            lostFound.setUserId(userId); // 防止修改userId
            lostFoundService.updateById(lostFound);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 标记为已找回
     */
    @PutMapping("/found/{id}")
    public Result<String> markAsFound(@PathVariable Long id, HttpServletRequest request) {
        LostFound lostFound = lostFoundService.getById(id);
        Long userId = UserContext.getUserId();
        if (!lostFound.getUserId().equals(userId)) {
            return Result.error("无权限操作");
        }
        lostFound.setStatus(2); // 已找回
        lostFoundService.updateById(lostFound);
        return Result.success("标记成功");
    }

    /**
     * 隐藏（下架）
     */
    @PutMapping("/hide/{id}")
    public Result<String> hide(@PathVariable Long id, HttpServletRequest request) {
        try {
            LostFound lostFound = lostFoundService.getById(id);
            Long userId = UserContext.getUserId();
            if (!lostFound.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            lostFound.setStatus(3); // 已下架
            lostFoundService.updateById(lostFound);
            return Result.success("已隐藏");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 展示（上架）
     */
    @PutMapping("/show/{id}")
    public Result<String> show(@PathVariable Long id, HttpServletRequest request) {
        try {
            LostFound lostFound = lostFoundService.getById(id);
            Long userId = UserContext.getUserId();
            if (!lostFound.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            lostFound.setStatus(1); // 招领中
            lostFoundService.updateById(lostFound);
            return Result.success("已展示");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        LostFound lostFound = lostFoundService.getById(id);
        Long userId = UserContext.getUserId();
        String userType = UserContext.getUserType();
        if (!"admin".equals(userType) && !lostFound.getUserId().equals(userId)) {
            return Result.error("无权限删除");
        }
        lostFound.setStatus(3); // 已下架
        lostFoundService.updateById(lostFound);
        return Result.success("删除成功");
    }

    /**
     * 管理员：列表查询
     */
    @GetMapping("/list")
    public Result<Page<LostFound>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        Page<LostFound> page = new Page<>(current, size);
        LambdaQueryWrapper<LostFound> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(LostFound::getType, type);
        }
        if (status != null) {
            wrapper.eq(LostFound::getStatus, status);
        }
        wrapper.orderByDesc(LostFound::getCreateTime);
        return Result.success(lostFoundService.page(page, wrapper));
    }
}
