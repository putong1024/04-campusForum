package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.CampusNotice;
import com.campus.forum.mapper.CampusNoticeMapper;
import com.campus.forum.service.CampusNoticeService;
import org.springframework.stereotype.Service;

@Service
public class CampusNoticeServiceImpl extends ServiceImpl<CampusNoticeMapper, CampusNotice> implements CampusNoticeService {

    @Override
    public CampusNotice getByType(Integer type) {
        return lambdaQuery()
                .eq(CampusNotice::getType, type)
                .eq(CampusNotice::getIsEnabled, 1)
                .orderByDesc(CampusNotice::getUpdateTime)
                .last("LIMIT 1")
                .one();
    }
}
