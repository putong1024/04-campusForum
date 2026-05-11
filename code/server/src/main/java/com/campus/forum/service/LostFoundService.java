package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.LostFound;

public interface LostFoundService extends IService<LostFound> {
    /**
     * 发布失物招领信息
     */
    void publish(LostFound lostFound, Long userId);

    /**
     * 分页查询
     * @param type 类型：1-失物，2-招领
     * @param current 当前页
     * @param size 每页大小
     * @param userId 当前用户ID（可为null，用于判断是否显示隐藏信息）
     */
    Page<LostFound> getPage(Integer type, Integer current, Integer size, Long userId);
}
