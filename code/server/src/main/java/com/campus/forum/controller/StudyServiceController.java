package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.StudyService;
import com.campus.forum.service.StudyServiceService;
import com.campus.forum.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 学习服务控制器
 */
@RestController
@RequestMapping("/study-service")
public class StudyServiceController {

    @Autowired
    private StudyServiceService studyServiceService;

    /**
     * 发布学习服务
     */
    @PostMapping("/publish")
    public Result<String> publish(@RequestBody StudyService studyService, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            studyServiceService.publish(studyService, userId);
            return Result.success("发布成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<Page<StudyService>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String category) {
        return Result.success(studyServiceService.getPage(type, category, current, size));
    }

    /**
     * 获取详情
     */
    @GetMapping("/{id}")
    public Result<StudyService> getById(@PathVariable Long id) {
        StudyService service = studyServiceService.getById(id);
        if (service != null) {
            // 增加浏览量
            service.setViewCount(service.getViewCount() + 1);
            studyServiceService.updateById(service);
        }
        return Result.success(service);
    }

    /**
     * 管理员：列表查询
     */
    @GetMapping("/list")
    public Result<Page<StudyService>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type) {
        Page<StudyService> page = new Page<>(current, size);
        LambdaQueryWrapper<StudyService> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(StudyService::getType, type);
        }
        wrapper.orderByDesc(StudyService::getCreateTime);
        return Result.success(studyServiceService.page(page, wrapper));
    }

    /**
     * 更新学习服务
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody StudyService studyService, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            studyServiceService.update(studyService, userId);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 隐藏学习服务
     */
    @PutMapping("/hide/{id}")
    public Result<String> hide(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            StudyService service = studyServiceService.getById(id);
            if (service == null) {
                return Result.error("学习服务不存在");
            }
            if (!service.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            service.setStatus(2); // 已隐藏
            studyServiceService.updateById(service);
            return Result.success("已隐藏");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 展示学习服务
     */
    @PutMapping("/show/{id}")
    public Result<String> show(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = UserContext.getUserId();
            StudyService service = studyServiceService.getById(id);
            if (service == null) {
                return Result.error("学习服务不存在");
            }
            if (!service.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            service.setStatus(1); // 正常（展示）
            studyServiceService.updateById(service);
            return Result.success("已展示");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除学习服务
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        try {
            Long userId = UserContext.getUserId();
            studyServiceService.delete(id, userId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 下载文件（增加下载次数）
     */
    @PostMapping("/download/{id}")
    public Result<String> download(@PathVariable Long id) {
        try {
            studyServiceService.increaseDownloadCount(id);
            return Result.success("下载成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
