package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.Errand;
import com.campus.forum.service.ErrandService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 跑腿控制器
 */
@RestController
@RequestMapping("/errand")
public class ErrandController {

    @Autowired
    private ErrandService errandService;

    /**
     * 发布跑腿需求/服务
     */
    @PostMapping("/publish")
    public Result<String> publish(@RequestBody Errand errand, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            errandService.publish(errand, userId);
            return Result.success("发布成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询需求
     */
    @GetMapping("/demand/page")
    public Result<Page<Errand>> getDemandPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = UserContext.getUserId(); // 可能为null
        return Result.success(errandService.getPage(1, current, size, userId));
    }

    /**
     * 分页查询服务
     */
    @GetMapping("/service/page")
    public Result<Page<Errand>> getServicePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = UserContext.getUserId(); // 可能为null
        return Result.success(errandService.getPage(2, current, size, userId));
    }

    /**
     * 获取详情
     */
    @GetMapping("/{id}")
    public Result<Errand> getById(@PathVariable Long id) {
        return Result.success(errandService.getById(id));
    }

    /**
     * 更新跑腿需求/服务
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Errand errand, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            errandService.update(errand, userId);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 隐藏跑腿需求/服务
     */
    @PutMapping("/hide/{id}")
    public Result<String> hide(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            Errand errand = errandService.getById(id);
            if (errand == null) {
                return Result.error("跑腿需求不存在");
            }
            if (!errand.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            errand.setStatus(3); // 已取消（隐藏）
            errandService.updateById(errand);
            return Result.success("已隐藏");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 展示跑腿需求/服务
     */
    @PutMapping("/show/{id}")
    public Result<String> show(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            Errand errand = errandService.getById(id);
            if (errand == null) {
                return Result.error("跑腿需求不存在");
            }
            if (!errand.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            // 检查是否过期
            if (errand.getDeadline() != null && errand.getDeadline().isBefore(java.time.LocalDateTime.now())) {
                return Result.error("该需求已过期，无法展示");
            }
            errand.setStatus(1); // 进行中（展示）
            errandService.updateById(errand);
            return Result.success("已展示");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除跑腿需求/服务
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            errandService.delete(id, userId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员：列表查询
     */
    @GetMapping("/list")
    public Result<Page<Errand>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        Page<Errand> page = new Page<>(current, size);
        LambdaQueryWrapper<Errand> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Errand::getType, type);
        }
        if (status != null) {
            wrapper.eq(Errand::getStatus, status);
        }
        wrapper.orderByDesc(Errand::getCreateTime);
        return Result.success(errandService.page(page, wrapper));
    }
}
