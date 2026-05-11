package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.GroupActivity;

public interface GroupActivityService extends IService<GroupActivity> {
    /**
     * 发布组局
     */
    void publish(GroupActivity activity, Long userId);

    /**
     * 参与组局
     */
    void participate(Long activityId, Long userId);

    /**
     * 分页查询
     */
    Page<GroupActivity> getPage(Integer category, Integer current, Integer size, Long userId);

    /**
     * 更新组局
     */
    void update(GroupActivity activity, Long userId);

    /**
     * 删除组局
     */
    void delete(Long id, Long userId);
}
