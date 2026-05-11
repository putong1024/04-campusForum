package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.SearchResult;
import com.campus.forum.entity.*;
import com.campus.forum.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 全局搜索服务实现
 */
@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private PostService postService;

    @Autowired
    private LostFoundService lostFoundService;

    @Autowired
    private FleaMarketService fleaMarketService;

    @Autowired
    private ErrandService errandService;

    @Autowired
    private GroupActivityService groupActivityService;

    @Autowired
    private StudyServiceService studyServiceService;

    @Override
    public Page<SearchResult> search(String keyword, List<String> types, Integer current, Integer size, Long userId) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new Page<>(current, size);
        }

        keyword = keyword.trim();
        List<SearchResult> allResults = new ArrayList<>();

        // 如果没有指定类型，搜索所有类型
        if (types == null || types.isEmpty()) {
            types = Arrays.asList("post", "lost_found", "flea_market", "errand", "group_activity", "study_service");
        }

        // 搜索帖子
        if (types.contains("post")) {
            allResults.addAll(searchPosts(keyword, userId));
        }

        // 搜索失物招领
        if (types.contains("lost_found")) {
            allResults.addAll(searchLostFound(keyword, userId));
        }

        // 搜索跳蚤市场
        if (types.contains("flea_market")) {
            allResults.addAll(searchFleaMarket(keyword, userId));
        }

        // 搜索跑腿
        if (types.contains("errand")) {
            allResults.addAll(searchErrand(keyword, userId));
        }

        // 搜索组局
        if (types.contains("group_activity")) {
            allResults.addAll(searchGroupActivity(keyword, userId));
        }

        // 搜索学习服务
        if (types.contains("study_service")) {
            allResults.addAll(searchStudyService(keyword, userId));
        }

        // 按创建时间倒序排序
        allResults.sort((a, b) -> {
            if (a.getCreateTime() == null && b.getCreateTime() == null) return 0;
            if (a.getCreateTime() == null) return 1;
            if (b.getCreateTime() == null) return -1;
            return b.getCreateTime().compareTo(a.getCreateTime());
        });

        // 手动分页
        int total = allResults.size();
        int start = (current - 1) * size;
        int end = Math.min(start + size, total);
        List<SearchResult> pageResults = start < total ? allResults.subList(start, end) : new ArrayList<>();

        // 创建分页对象
        Page<SearchResult> page = new Page<>(current, size);
        page.setRecords(pageResults);
        page.setTotal(total);
        page.setPages((total + size - 1) / size);

        return page;
    }

    /**
     * 搜索帖子
     */
    private List<SearchResult> searchPosts(String keyword, Long userId) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(Post::getTitle, keyword)
                .or().like(Post::getContent, keyword));
        // 查询条件：审核通过的帖子，或者待审核的帖子（如果是发布者自己）
        wrapper.and(w -> {
            w.and(w1 -> w1.eq(Post::getStatus, 1).eq(Post::getAuditStatus, 1));
            if (userId != null) {
                w.or(w2 -> w2.eq(Post::getStatus, 0)
                        .eq(Post::getAuditStatus, 0)
                        .eq(Post::getUserId, userId));
            }
        });
        wrapper.ne(Post::getStatus, 3);
        wrapper.orderByDesc(Post::getCreateTime);
        wrapper.last("LIMIT 100"); // 限制查询数量，避免过多

        List<Post> posts = postService.list(wrapper);
        return posts.stream().map(post -> {
            SearchResult result = new SearchResult();
            result.setType("post");
            result.setTypeName("帖子");
            result.setId(post.getId());
            result.setTitle(post.getTitle());
            result.setContent(post.getContent());
            result.setSummary(getSummary(post.getContent(), 150));
            result.setCreateTime(post.getCreateTime());
            result.setImages(post.getImages());
            result.setStatus(post.getStatus());
            result.setViewCount(post.getViewCount());
            result.setLikeCount(post.getLikeCount());
            result.setCommentCount(post.getCommentCount());
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 搜索失物招领
     */
    private List<SearchResult> searchLostFound(String keyword, Long userId) {
        LambdaQueryWrapper<LostFound> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(LostFound::getItemName, keyword)
                .or().like(LostFound::getDescription, keyword));
        
        if (userId != null) {
            wrapper.and(w -> {
                w.eq(LostFound::getStatus, 1);
                w.or(w2 -> w2.eq(LostFound::getStatus, 3)
                        .eq(LostFound::getUserId, userId));
            });
        } else {
            wrapper.eq(LostFound::getStatus, 1);
        }
        wrapper.orderByDesc(LostFound::getCreateTime);
        wrapper.last("LIMIT 100");

        List<LostFound> items = lostFoundService.list(wrapper);
        return items.stream().map(item -> {
            SearchResult result = new SearchResult();
            result.setType("lost_found");
            result.setTypeName(item.getType() == 1 ? "失物" : "招领");
            result.setId(item.getId());
            result.setTitle(item.getItemName());
            result.setContent(item.getDescription());
            result.setSummary(getSummary(item.getDescription(), 150));
            result.setCreateTime(item.getCreateTime());
            result.setImages(item.getImages());
            result.setStatus(item.getStatus());
            
            // 额外信息：位置、联系方式
            Map<String, Object> extra = new HashMap<>();
            extra.put("location", item.getLocation());
            extra.put("type", item.getType());
            result.setExtraInfo(convertToJson(extra));
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 搜索跳蚤市场
     */
    private List<SearchResult> searchFleaMarket(String keyword, Long userId) {
        LambdaQueryWrapper<FleaMarket> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(FleaMarket::getItemName, keyword)
                .or().like(FleaMarket::getDescription, keyword));
        
        if (userId != null) {
            wrapper.and(w -> {
                w.eq(FleaMarket::getStatus, 1);
                w.or(w2 -> w2.eq(FleaMarket::getStatus, 2)
                        .eq(FleaMarket::getUserId, userId));
            });
        } else {
            wrapper.eq(FleaMarket::getStatus, 1);
        }
        wrapper.orderByDesc(FleaMarket::getCreateTime);
        wrapper.last("LIMIT 100");

        List<FleaMarket> items = fleaMarketService.list(wrapper);
        return items.stream().map(item -> {
            SearchResult result = new SearchResult();
            result.setType("flea_market");
            result.setTypeName("跳蚤市场");
            result.setId(item.getId());
            result.setTitle(item.getItemName());
            result.setContent(item.getDescription());
            result.setSummary(getSummary(item.getDescription(), 150));
            result.setCreateTime(item.getCreateTime());
            result.setImages(item.getImages());
            result.setStatus(item.getStatus());
            
            // 额外信息：价格
            Map<String, Object> extra = new HashMap<>();
            extra.put("price", item.getPrice());
            result.setExtraInfo(convertToJson(extra));
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 搜索跑腿
     */
    private List<SearchResult> searchErrand(String keyword, Long userId) {
        LambdaQueryWrapper<Errand> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(Errand::getTitle, keyword)
                .or().like(Errand::getDescription, keyword));
        
        if (userId != null) {
            wrapper.and(w -> {
                w.eq(Errand::getStatus, 1);
                w.or(w2 -> w2.eq(Errand::getStatus, 4)
                        .eq(Errand::getUserId, userId));
                w.or(w3 -> w3.eq(Errand::getStatus, 3)
                        .eq(Errand::getUserId, userId));
            });
        } else {
            wrapper.eq(Errand::getStatus, 1);
        }
        wrapper.orderByDesc(Errand::getCreateTime);
        wrapper.last("LIMIT 100");

        List<Errand> errands = errandService.list(wrapper);
        return errands.stream().map(errand -> {
            SearchResult result = new SearchResult();
            result.setType("errand");
            result.setTypeName(errand.getType() == 1 ? "跑腿需求" : "跑腿服务");
            result.setId(errand.getId());
            result.setTitle(errand.getTitle());
            result.setContent(errand.getDescription());
            result.setSummary(getSummary(errand.getDescription(), 150));
            result.setCreateTime(errand.getCreateTime());
            result.setImages(errand.getImages());
            result.setStatus(errand.getStatus());
            
            // 额外信息：位置、费用、截止时间
            Map<String, Object> extra = new HashMap<>();
            extra.put("location", errand.getLocation());
            extra.put("fee", errand.getFee());
            extra.put("deadline", errand.getDeadline());
            extra.put("type", errand.getType());
            result.setExtraInfo(convertToJson(extra));
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 搜索组局
     */
    private List<SearchResult> searchGroupActivity(String keyword, Long userId) {
        LambdaQueryWrapper<GroupActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(GroupActivity::getTitle, keyword)
                .or().like(GroupActivity::getDescription, keyword));
        wrapper.eq(GroupActivity::getStatus, 1); // 只查询招募中的
        wrapper.orderByDesc(GroupActivity::getCreateTime);
        wrapper.last("LIMIT 100");

        List<GroupActivity> activities = groupActivityService.list(wrapper);
        return activities.stream().map(activity -> {
            SearchResult result = new SearchResult();
            result.setType("group_activity");
            result.setTypeName("组局");
            result.setId(activity.getId());
            result.setTitle(activity.getTitle());
            result.setContent(activity.getDescription());
            result.setSummary(getSummary(activity.getDescription(), 150));
            result.setCreateTime(activity.getCreateTime());
            result.setStatus(activity.getStatus());
            
            // 额外信息：位置、活动时间、参与人数
            Map<String, Object> extra = new HashMap<>();
            extra.put("location", activity.getLocation());
            extra.put("activityTime", activity.getActivityTime());
            extra.put("currentParticipants", activity.getCurrentParticipants());
            extra.put("maxParticipants", activity.getMaxParticipants());
            extra.put("category", activity.getCategory());
            result.setExtraInfo(convertToJson(extra));
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 搜索学习服务
     */
    private List<SearchResult> searchStudyService(String keyword, Long userId) {
        LambdaQueryWrapper<StudyService> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(StudyService::getTitle, keyword)
                .or().like(StudyService::getContent, keyword));
        wrapper.eq(StudyService::getStatus, 1); // 只查询正常的
        wrapper.orderByDesc(StudyService::getCreateTime);
        wrapper.last("LIMIT 100");

        List<StudyService> services = studyServiceService.list(wrapper);
        return services.stream().map(service -> {
            SearchResult result = new SearchResult();
            result.setType("study_service");
            result.setTypeName("学习服务");
            result.setId(service.getId());
            result.setTitle(service.getTitle());
            result.setContent(service.getContent());
            result.setSummary(getSummary(service.getContent(), 150));
            result.setCreateTime(service.getCreateTime());
            result.setImages(service.getImages());
            result.setStatus(service.getStatus());
            result.setViewCount(service.getViewCount());
            result.setLikeCount(service.getLikeCount());
            
            // 额外信息：类型、分类
            Map<String, Object> extra = new HashMap<>();
            extra.put("type", service.getType());
            extra.put("category", service.getCategory());
            extra.put("downloadCount", service.getDownloadCount());
            result.setExtraInfo(convertToJson(extra));
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 获取内容摘要
     */
    private String getSummary(String content, int maxLength) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        // 移除HTML标签（如果有）
        String text = content.replaceAll("<[^>]+>", "");
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    /**
     * 简单的JSON转换（用于extraInfo）
     */
    private String convertToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                sb.append(",");
            }
            sb.append("\"").append(entry.getKey()).append("\":");
            Object value = entry.getValue();
            if (value == null) {
                sb.append("null");
            } else if (value instanceof String) {
                sb.append("\"").append(value).append("\"");
            } else {
                sb.append(value);
            }
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}
