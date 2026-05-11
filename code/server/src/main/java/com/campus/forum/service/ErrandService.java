package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.Errand;

public interface ErrandService extends IService<Errand> {
    /**
     * 发布跑腿需求/服务
     */
    void publish(Errand errand, Long userId);

    /**
     * 分页查询（自动检查过期）
     * @param type 类型：1-需求，2-服务
     * @param current 当前页
     * @param size 每页大小
     * @param userId 当前用户ID（可为null，用于判断是否显示过期信息）
     */
    Page<Errand> getPage(Integer type, Integer current, Integer size, Long userId);

    /**
     * 更新跑腿需求/服务
     */
    void update(Errand errand, Long userId);

    /**
     * 删除跑腿需求/服务
     */
    void delete(Long id, Long userId);

    /**
     * 检查并处理过期需求
     */
    void checkAndExpire();
}
