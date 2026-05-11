package com.campus.forum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.Result;
import com.campus.forum.common.SearchResult;
import com.campus.forum.service.SearchService;
import com.campus.forum.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 全局搜索控制器
 */
@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    /**
     * 全局搜索
     * @param keyword 关键词
     * @param types 搜索类型（可选，多个用逗号分隔）：post, lost_found, flea_market, errand, group_activity, study_service
     * @param current 当前页
     * @param size 每页大小
     * @return 搜索结果
     */
    @GetMapping("/global")
    public Result<Page<SearchResult>> globalSearch(
            @RequestParam String keyword,
            @RequestParam(required = false) String types,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Long userId = UserContext.getUserId(); // 可能为null
            
            List<String> typeList = null;
            if (types != null && !types.trim().isEmpty()) {
                typeList = Arrays.asList(types.split(","));
            }
            
            Page<SearchResult> results = searchService.search(keyword, typeList, current, size, userId);
            return Result.success(results);
        } catch (Exception e) {
            return Result.error("搜索失败：" + e.getMessage());
        }
    }
}
