package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.FleaMarket;
import com.campus.forum.service.FleaMarketService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 跳蚤市场控制器
 */
@RestController
@RequestMapping("/flea-market")
public class FleaMarketController {

    @Autowired
    private FleaMarketService fleaMarketService;

    /**
     * 发布物品
     */
    @PostMapping("/publish")
    public Result<String> publish(@RequestBody FleaMarket fleaMarket, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            fleaMarketService.publish(fleaMarket, userId);
            return Result.success("发布成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<Page<FleaMarket>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        Long userId = UserContext.getUserId(); // 可能为null
        return Result.success(fleaMarketService.getPage(current, size, keyword, userId));
    }

    /**
     * 获取详情
     */
    @GetMapping("/{id}")
    public Result<FleaMarket> getById(@PathVariable Long id) {
        return Result.success(fleaMarketService.getById(id));
    }

    /**
     * 更新物品
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody FleaMarket fleaMarket, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            FleaMarket existing = fleaMarketService.getById(fleaMarket.getId());
            if (existing == null) {
                return Result.error("物品不存在");
            }
            if (!existing.getUserId().equals(userId)) {
                return Result.error("无权限编辑");
            }
            fleaMarket.setUserId(userId); // 防止修改userId
            fleaMarketService.updateById(fleaMarket);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 下架
     */
    @PutMapping("/offline/{id}")
    public Result<String> offline(@PathVariable Long id, HttpServletRequest request) {
        try {
            FleaMarket fleaMarket = fleaMarketService.getById(id);
            Long userId = UserContext.getUserId();
            if (!fleaMarket.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            fleaMarket.setStatus(2); // 下架
            fleaMarketService.updateById(fleaMarket);
            return Result.success("下架成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上架
     */
    @PutMapping("/online/{id}")
    public Result<String> online(@PathVariable Long id, HttpServletRequest request) {
        try {
            FleaMarket fleaMarket = fleaMarketService.getById(id);
            Long userId = UserContext.getUserId();
            if (!fleaMarket.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            fleaMarket.setStatus(1); // 上架
            fleaMarketService.updateById(fleaMarket);
            return Result.success("上架成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        FleaMarket fleaMarket = fleaMarketService.getById(id);
        Long userId = UserContext.getUserId();
        String userType = UserContext.getUserType();
        if (!"admin".equals(userType) && !fleaMarket.getUserId().equals(userId)) {
            return Result.error("无权限删除");
        }
        fleaMarket.setStatus(3); // 删除
        fleaMarketService.updateById(fleaMarket);
        return Result.success("删除成功");
    }

    /**
     * 管理员：列表查询
     */
    @GetMapping("/list")
    public Result<Page<FleaMarket>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<FleaMarket> page = new Page<>(current, size);
        LambdaQueryWrapper<FleaMarket> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(FleaMarket::getItemName, keyword)
                    .or().like(FleaMarket::getDescription, keyword));
        }
        if (status != null) {
            wrapper.eq(FleaMarket::getStatus, status);
        }
        wrapper.orderByDesc(FleaMarket::getCreateTime);
        return Result.success(fleaMarketService.page(page, wrapper));
    }
}
