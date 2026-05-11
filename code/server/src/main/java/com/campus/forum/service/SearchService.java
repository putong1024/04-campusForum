package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.SearchResult;

import java.util.List;

/**
 * 全局搜索服务接口
 */
public interface SearchService {
    /**
     * 全局搜索
     * @param keyword 关键词
     * @param types 搜索类型（可选，为空则搜索所有类型）：post, lost_found, flea_market, errand, group_activity, study_service
     * @param current 当前页
     * @param size 每页大小
     * @param userId 当前用户ID（可为null）
     * @return 搜索结果分页
     */
    Page<SearchResult> search(String keyword, List<String> types, Integer current, Integer size, Long userId);
}
