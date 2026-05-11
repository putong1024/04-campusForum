package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.FleaMarket;

public interface FleaMarketService extends IService<FleaMarket> {
    /**
     * 发布物品
     */
    void publish(FleaMarket fleaMarket, Long userId);

    /**
     * 分页查询
     * @param current 当前页
     * @param size 每页大小
     * @param keyword 关键词
     * @param userId 当前用户ID（可为null，用于判断是否显示下架信息）
     */
    Page<FleaMarket> getPage(Integer current, Integer size, String keyword, Long userId);
}
