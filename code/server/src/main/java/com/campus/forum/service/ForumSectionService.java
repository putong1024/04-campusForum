package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.ForumSection;

import java.util.List;

public interface ForumSectionService extends IService<ForumSection> {
    /**
     * 获取启用的板块列表
     */
    List<ForumSection> getEnabledSections();
}
