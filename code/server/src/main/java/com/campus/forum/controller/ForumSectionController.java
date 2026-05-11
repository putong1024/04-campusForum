package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.entity.Errand;
import com.campus.forum.entity.FleaMarket;
import com.campus.forum.entity.ForumSection;
import com.campus.forum.entity.GroupActivity;
import com.campus.forum.entity.Post;
import com.campus.forum.entity.StudyService;
import com.campus.forum.service.ErrandService;
import com.campus.forum.service.FleaMarketService;
import com.campus.forum.service.ForumSectionService;
import com.campus.forum.service.GroupActivityService;
import com.campus.forum.service.PostService;
import com.campus.forum.service.StudyServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 板块控制器
 */
@RestController
@RequestMapping("/section")
public class ForumSectionController {

    @Autowired
    private ForumSectionService sectionService;
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private FleaMarketService fleaMarketService;
    
    @Autowired
    private GroupActivityService groupActivityService;
    
    @Autowired
    private StudyServiceService studyServiceService;
    
    @Autowired
    private ErrandService errandService;

    /**
     * 获取启用的板块列表（学生端）
     */
    @GetMapping("/enabled")
    public Result<List<ForumSection>> getEnabledSections() {
        List<ForumSection> sections = sectionService.getEnabledSections();
        
        // 计算每个板块的数量
        if (sections != null) {
            for (ForumSection section : sections) {
                String sectionName = section.getName();
                int count = 0;
                
                // 根据板块名称统计对应的表
                if ("跳蚤市场".equals(sectionName)) {
                    // 统计跳蚤市场（只统计上架的，status=1）
                    count = (int) fleaMarketService.count(
                        new LambdaQueryWrapper<FleaMarket>()
                            .eq(FleaMarket::getStatus, 1)
                    );
                } else if ("组局".equals(sectionName)) {
                    // 统计组局（只统计招募中的，status=1）
                    count = (int) groupActivityService.count(
                        new LambdaQueryWrapper<GroupActivity>()
                            .eq(GroupActivity::getStatus, 1)
                    );
                } else if ("学习服务".equals(sectionName)) {
                    // 统计学习服务（只统计正常的，status=1）
                    count = (int) studyServiceService.count(
                        new LambdaQueryWrapper<StudyService>()
                            .eq(StudyService::getStatus, 1)
                    );
                } else if ("跑腿".equals(sectionName)) {
                    // 统计跑腿（只统计进行中的，status=1）
                    count = (int) errandService.count(
                        new LambdaQueryWrapper<Errand>()
                            .eq(Errand::getStatus, 1)
                    );
                } else {
                    // 普通板块，统计帖子数（只统计审核通过的帖子）
                    count = (int) postService.count(
                        new LambdaQueryWrapper<Post>()
                            .eq(Post::getSectionId, section.getId())
                            .eq(Post::getStatus, 1) // 正常状态
                            .eq(Post::getAuditStatus, 1) // 审核通过
                    );
                }
                section.setPostCount(count);
            }
        }
        
        return Result.success(sections);
    }

    /**
     * 管理员：板块列表
     */
    @GetMapping("/list")
    public Result<Page<ForumSection>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<ForumSection> page = new Page<>(current, size);
        LambdaQueryWrapper<ForumSection> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ForumSection::getSortOrder);
        Page<ForumSection> result = sectionService.page(page, wrapper);
        
        // 计算每个板块的帖子数（只统计审核通过的帖子）
        if (result.getRecords() != null) {
            for (ForumSection section : result.getRecords()) {
                long postCount = postService.count(
                    new LambdaQueryWrapper<Post>()
                        .eq(Post::getSectionId, section.getId())
                        .eq(Post::getStatus, 1) // 正常状态
                        .eq(Post::getAuditStatus, 1) // 审核通过
                );
                section.setPostCount((int) postCount);
            }
        }
        
        return Result.success(result);
    }

    /**
     * 新增板块
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody ForumSection section) {
        sectionService.save(section);
        return Result.success("添加成功");
    }

    /**
     * 修改板块
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody ForumSection section) {
        sectionService.updateById(section);
        return Result.success("修改成功");
    }

    /**
     * 删除板块
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        sectionService.removeById(id);
        return Result.success("删除成功");
    }
}
