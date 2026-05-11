package com.campus.forum.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.forum.entity.CampusNotice;

public interface CampusNoticeService extends IService<CampusNotice> {
    /**
     * 根据类型获取启用的公告
     */
    CampusNotice getByType(Integer type);
}
