package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.ForumSection;
import com.campus.forum.mapper.ForumSectionMapper;
import com.campus.forum.service.ForumSectionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ForumSectionServiceImpl extends ServiceImpl<ForumSectionMapper, ForumSection> implements ForumSectionService {

    @Override
    public List<ForumSection> getEnabledSections() {
        return list(new LambdaQueryWrapper<ForumSection>()
                .eq(ForumSection::getIsEnabled, 1)
                .orderByAsc(ForumSection::getSortOrder));
    }
}
