package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.CampusNotice;
import com.campus.forum.service.CampusNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 校园公告控制器
 */
@RestController
@RequestMapping("/campus-notice")
public class CampusNoticeController {

    @Autowired
    private CampusNoticeService campusNoticeService;

    /**
     * 获取校历
     */
    @GetMapping("/calendar")
    public Result<CampusNotice> getCalendar() {
        return Result.success(campusNoticeService.getByType(1));
    }

    /**
     * 获取校车时间
     */
    @GetMapping("/bus")
    public Result<CampusNotice> getBus() {
        return Result.success(campusNoticeService.getByType(2));
    }

    /**
     * 获取校园地图
     */
    @GetMapping("/map")
    public Result<CampusNotice> getMap() {
        return Result.success(campusNoticeService.getByType(3));
    }

    /**
     * 学生端：获取通知列表（类型4）
     */
    @GetMapping("/notices")
    public Result<Page<CampusNotice>> getNotices(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<CampusNotice> page = new Page<>(current, size);
        LambdaQueryWrapper<CampusNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CampusNotice::getType, 4); // 通知类型
        wrapper.eq(CampusNotice::getIsEnabled, 1); // 只查询启用的
        wrapper.orderByDesc(CampusNotice::getUpdateTime);
        return Result.success(campusNoticeService.page(page, wrapper));
    }

    /**
     * 学生端：按类型分页查询公告列表
     */
    @GetMapping("/list-by-type")
    public Result<Page<CampusNotice>> getListByType(
            @RequestParam Integer type,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<CampusNotice> page = new Page<>(current, size);
        LambdaQueryWrapper<CampusNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CampusNotice::getType, type);
        wrapper.eq(CampusNotice::getIsEnabled, 1); // 只查询启用的
        wrapper.orderByDesc(CampusNotice::getUpdateTime);
        return Result.success(campusNoticeService.page(page, wrapper));
    }

    /**
     * 学生端：获取公告详情
     */
    @GetMapping("/{id}")
    public Result<CampusNotice> getById(@PathVariable Long id) {
        CampusNotice notice = campusNoticeService.getById(id);
        if (notice == null || notice.getIsEnabled() != 1) {
            return Result.error("公告不存在或已下架");
        }
        return Result.success(notice);
    }

    /**
     * 管理员：列表查询
     */
    @GetMapping("/list")
    public Result<Page<CampusNotice>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type) {
        Page<CampusNotice> page = new Page<>(current, size);
        LambdaQueryWrapper<CampusNotice> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(CampusNotice::getType, type);
        }
        wrapper.orderByDesc(CampusNotice::getCreateTime);
        return Result.success(campusNoticeService.page(page, wrapper));
    }

    /**
     * 管理员：新增/更新
     */
    @PostMapping("/save")
    public Result<String> save(@RequestBody CampusNotice notice) {
        if (notice.getId() == null) {
            // 新增时，如果未设置isEnabled，默认设置为1（启用）
            if (notice.getIsEnabled() == null) {
                notice.setIsEnabled(1);
            }
            campusNoticeService.save(notice);
            return Result.success("添加成功");
        } else {
            campusNoticeService.updateById(notice);
            return Result.success("更新成功");
        }
    }

    /**
     * 管理员：删除
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        campusNoticeService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 管理员：上架/下架
     */
    @PutMapping("/enable/{id}")
    public Result<String> enable(@PathVariable Long id) {
        CampusNotice notice = campusNoticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        notice.setIsEnabled(1);
        campusNoticeService.updateById(notice);
        return Result.success("上架成功");
    }

    /**
     * 管理员：下架
     */
    @PutMapping("/disable/{id}")
    public Result<String> disable(@PathVariable Long id) {
        CampusNotice notice = campusNoticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        notice.setIsEnabled(0);
        campusNoticeService.updateById(notice);
        return Result.success("下架成功");
    }
}
