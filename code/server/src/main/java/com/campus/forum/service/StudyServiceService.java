package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.StudyService;

public interface StudyServiceService extends IService<StudyService> {
    /**
     * 发布学习服务
     */
    void publish(StudyService studyService, Long userId);

    /**
     * 更新学习服务
     */
    void update(StudyService studyService, Long userId);

    /**
     * 分页查询
     */
    Page<StudyService> getPage(Integer type, String category, Integer current, Integer size);

    /**
     * 删除学习服务
     */
    void delete(Long id, Long userId);

    /**
     * 增加下载次数
     */
    void increaseDownloadCount(Long id);
}
