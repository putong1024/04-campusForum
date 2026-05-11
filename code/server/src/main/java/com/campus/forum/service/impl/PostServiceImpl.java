package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.ForumSection;
import com.campus.forum.entity.Post;
import com.campus.forum.entity.PostFavorite;
import com.campus.forum.entity.PostLike;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.CommentMapper;
import com.campus.forum.mapper.PostFavoriteMapper;
import com.campus.forum.mapper.PostLikeMapper;
import com.campus.forum.mapper.PostMapper;
import com.campus.forum.entity.Comment;
import com.campus.forum.service.ForumSectionService;
import com.campus.forum.service.PostService;
import com.campus.forum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    @Autowired
    private ForumSectionService sectionService;

    @Autowired
    private UserService userService;

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private PostFavoriteMapper postFavoriteMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public void publishPost(Post post, Long userId) {
        // 检查用户是否被禁言
        User user = userService.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() == 2) {
            // 检查禁言是否过期
            if (user.getMuteEndTime() != null && user.getMuteEndTime().isAfter(java.time.LocalDateTime.now())) {
                String timeStr = user.getMuteEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                throw new RuntimeException("您已被禁言，无法发布帖子" + 
                    (user.getMuteReason() != null ? "，原因：" + user.getMuteReason() : "") + 
                    "，解禁时间：" + timeStr);
            }
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("您的账号已被封禁，无法发布帖子");
        }
        
        ForumSection section = sectionService.getById(post.getSectionId());
        if (section == null || section.getIsEnabled() == 0) {
            throw new RuntimeException("板块不存在或已禁用");
        }
        // 无论是否匿名，都记录用户ID，这样发布者可以管理自己的帖子
        // 匿名只是对外隐藏，内部仍然需要记录发布者
        if (post.getIsAnonymous() == null) {
            post.setIsAnonymous(0); // 默认为非匿名
        }
        // 如果板块配置为强制匿名，则强制匿名（但仍然记录userId）
        if (section.getIsAnonymous() == 1) {
            post.setIsAnonymous(1);
        }
        // 无论是否匿名，都记录用户ID（确保userId不为null）
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        post.setUserId(userId); // 强制设置userId，覆盖前端可能传递的null值
        post.setStatus(0); // 待审核
        post.setAuditStatus(0);
        // 确保其他字段有默认值
        if (post.getViewCount() == null) {
            post.setViewCount(0);
        }
        if (post.getLikeCount() == null) {
            post.setLikeCount(0);
        }
        if (post.getCommentCount() == null) {
            post.setCommentCount(0);
        }
        save(post);
    }

    @Override
    public Page<Post> getPostPage(Long sectionId, Integer current, Integer size, String keyword, Long userId) {
        Page<Post> page = new Page<>(current, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (sectionId != null) {
            wrapper.eq(Post::getSectionId, sectionId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Post::getTitle, keyword)
                    .or().like(Post::getContent, keyword));
        }
        // 查询条件：
        // 1. 审核通过的帖子（status=1, auditStatus=1）：所有人都可以看到
        // 2. 待审核的帖子（status=0, auditStatus=0）：只有发布者自己可以看到
        wrapper.and(w -> {
            // 审核通过的帖子
            w.and(w1 -> w1.eq(Post::getStatus, 1).eq(Post::getAuditStatus, 1));
            // 或者：待审核的帖子，且是当前用户发布的
            if (userId != null) {
                w.or(w2 -> w2.eq(Post::getStatus, 0)
                        .eq(Post::getAuditStatus, 0)
                        .eq(Post::getUserId, userId));
            }
        });
        wrapper.ne(Post::getStatus, 3); // 不包含已删除的
        wrapper.orderByDesc(Post::getIsTop)
                .orderByDesc(Post::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public Page<Post> getPostPageWithSort(Long sectionId, Integer current, Integer size, String keyword, String sortType, Long userId) {
        Page<Post> page = new Page<>(current, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (sectionId != null) {
            wrapper.eq(Post::getSectionId, sectionId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Post::getTitle, keyword)
                    .or().like(Post::getContent, keyword));
        }
        // 查询条件：
        // 1. 审核通过的帖子（status=1, auditStatus=1）：所有人都可以看到
        // 2. 待审核的帖子（status=0, auditStatus=0）：只有发布者自己可以看到
        wrapper.and(w -> {
            // 审核通过的帖子
            w.and(w1 -> w1.eq(Post::getStatus, 1).eq(Post::getAuditStatus, 1));
            // 或者：待审核的帖子，且是当前用户发布的
            if (userId != null) {
                w.or(w2 -> w2.eq(Post::getStatus, 0)
                        .eq(Post::getAuditStatus, 0)
                        .eq(Post::getUserId, userId));
            }
        });
        wrapper.ne(Post::getStatus, 3); // 不包含已删除的
        
        // 根据排序类型设置排序
        if ("recommend".equals(sortType)) {
            // 推荐：使用推荐算法
            return getRecommendedPosts(sectionId, keyword, userId, current, size, wrapper);
        } else if ("hot".equals(sortType)) {
            // 热门：热门标记优先，然后按综合热度排序
            wrapper.orderByDesc(Post::getIsHot)
                    .orderByDesc(Post::getViewCount)
                    .orderByDesc(Post::getLikeCount)
                    .orderByDesc(Post::getCommentCount)
                    .orderByDesc(Post::getCreateTime);
        } else {
            // 最新：按创建时间倒序
            wrapper.orderByDesc(Post::getIsTop)
                    .orderByDesc(Post::getCreateTime);
        }
        
        return page(page, wrapper);
    }

    /**
     * 获取推荐帖子（使用推荐算法）
     */
    private Page<Post> getRecommendedPosts(Long sectionId, String keyword, Long userId, 
                                           Integer current, Integer size, 
                                           LambdaQueryWrapper<Post> baseWrapper) {
        // 先查询所有符合条件的帖子（不分页，用于计算推荐分数）
        List<Post> allPosts = list(baseWrapper);
        
        if (allPosts.isEmpty()) {
            return new Page<>(current, size);
        }

        // 获取用户板块偏好（如果用户已登录）
        final Map<Long, Double> sectionPreferenceMap;
        if (userId != null) {
            sectionPreferenceMap = getUserSectionPreference(userId);
        } else {
            sectionPreferenceMap = new HashMap<>();
        }

        // 计算每个帖子的推荐分数
        List<PostWithScore> postsWithScore = allPosts.stream()
                .map(post -> {
                    double score = calculateRecommendationScore(post, sectionPreferenceMap);
                    return new PostWithScore(post, score);
                })
                .sorted((a, b) -> Double.compare(b.score, a.score)) // 按分数降序排序
                .collect(Collectors.toList());

        // 手动分页
        int start = (current - 1) * size;
        List<Post> resultPosts = postsWithScore.stream()
                .skip(start)
                .limit(size)
                .map(pws -> pws.post)
                .collect(Collectors.toList());

        // 构建分页结果
        Page<Post> resultPage = new Page<>(current, size);
        resultPage.setRecords(resultPosts);
        resultPage.setTotal(postsWithScore.size());
        resultPage.setPages((int) Math.ceil((double) postsWithScore.size() / size));

        return resultPage;
    }

    /**
     * 获取用户的板块偏好
     * 基于用户点赞和收藏的帖子所属板块，计算每个板块的偏好权重
     */
    private Map<Long, Double> getUserSectionPreference(Long userId) {
        Map<Long, Double> sectionPreferenceMap = new HashMap<>();

        // 查询用户点赞的帖子
        LambdaQueryWrapper<PostLike> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(PostLike::getUserId, userId);
        List<PostLike> likes = postLikeMapper.selectList(likeWrapper);
        
        // 查询用户收藏的帖子
        LambdaQueryWrapper<PostFavorite> favoriteWrapper = new LambdaQueryWrapper<>();
        favoriteWrapper.eq(PostFavorite::getUserId, userId);
        List<PostFavorite> favorites = postFavoriteMapper.selectList(favoriteWrapper);

        // 统计每个板块的互动次数（点赞+收藏）
        Map<Long, Integer> sectionInteractionCount = new HashMap<>();
        
        // 处理点赞的帖子
        for (PostLike like : likes) {
            Post post = getById(like.getPostId());
            if (post != null && post.getSectionId() != null) {
                sectionInteractionCount.put(post.getSectionId(), 
                    sectionInteractionCount.getOrDefault(post.getSectionId(), 0) + 1);
            }
        }
        
        // 处理收藏的帖子（收藏权重更高）
        for (PostFavorite favorite : favorites) {
            Post post = getById(favorite.getPostId());
            if (post != null && post.getSectionId() != null) {
                sectionInteractionCount.put(post.getSectionId(), 
                    sectionInteractionCount.getOrDefault(post.getSectionId(), 0) + 2);
            }
        }

        // 计算偏好权重：互动次数越多，权重越高
        // 归一化处理，最高权重为2.5，最低为1.0
        int maxInteraction = sectionInteractionCount.values().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);

        if (maxInteraction > 0) {
            for (Map.Entry<Long, Integer> entry : sectionInteractionCount.entrySet()) {
                // 权重范围：1.0 - 2.5
                double weight = 1.0 + (entry.getValue() / (double) maxInteraction) * 1.5;
                sectionPreferenceMap.put(entry.getKey(), weight);
            }
        }

        return sectionPreferenceMap;
    }

    /**
     * 计算帖子的推荐分数
     */
    private double calculateRecommendationScore(Post post, Map<Long, Double> sectionPreferenceMap) {
        double score = 0.0;

        // 1. 置顶优先：置顶帖子额外加1000分
        if (post.getIsTop() != null && post.getIsTop() == 1) {
            score += 1000.0;
        }

        // 2. 基础热度分数
        int viewCount = post.getViewCount() != null ? post.getViewCount() : 0;
        int likeCount = post.getLikeCount() != null ? post.getLikeCount() : 0;
        int commentCount = post.getCommentCount() != null ? post.getCommentCount() : 0;
        
        // 热度分数 = 浏览量*0.1 + 点赞数*2 + 评论数*1.5
        double popularityScore = viewCount * 0.1 + likeCount * 2.0 + commentCount * 1.5;
        score += popularityScore;

        // 3. 时间衰减因子：新帖子权重更高
        if (post.getCreateTime() != null) {
            long daysSinceCreation = ChronoUnit.DAYS.between(post.getCreateTime(), LocalDateTime.now());
            // 时间衰减因子 = 1 / (1 + 天数*0.1)，新帖子接近1，老帖子接近0
            double timeDecay = 1.0 / (1.0 + daysSinceCreation * 0.1);
            score *= (1.0 + timeDecay * 0.5); // 时间因子影响0-50%
        }

        // 4. 板块偏好权重：如果用户偏好该板块，则增加权重
        if (post.getSectionId() != null && sectionPreferenceMap.containsKey(post.getSectionId())) {
            double preferenceWeight = sectionPreferenceMap.get(post.getSectionId());
            score *= preferenceWeight;
        }

        // 5. 热门标记额外加分
        if (post.getIsHot() != null && post.getIsHot() == 1) {
            score += 100.0;
        }

        return score;
    }

    /**
     * 帖子与推荐分数的包装类
     */
    private static class PostWithScore {
        Post post;
        double score;

        PostWithScore(Post post, double score) {
            this.post = post;
            this.score = score;
        }
    }

    @Override
    public Page<Post> getParticipatedPosts(Long userId, Integer current, Integer size) {
        // 查询用户评论过的帖子ID（去重）
        // 需要同时检查两种方式：
        // 1. 使用 postId 字段的旧评论（兼容旧接口）
        // 2. 使用 relatedId 和 relatedType = "post" 的新评论
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.eq(Comment::getUserId, userId)
                .eq(Comment::getStatus, 1)
                .and(w -> w.isNotNull(Comment::getPostId)  // 旧接口：postId 不为空
                        .or()
                        .and(w2 -> w2.eq(Comment::getRelatedType, "post")  // 新接口：relatedType = "post"
                                .isNotNull(Comment::getRelatedId)));
        
        List<Comment> comments = commentMapper.selectList(commentWrapper);
        
        // 提取帖子ID并去重
        Set<Long> postIdSet = new HashSet<>();
        for (Comment comment : comments) {
            // 优先使用 postId（旧接口或已兼容的评论）
            if (comment.getPostId() != null) {
                postIdSet.add(comment.getPostId());
            }
            // 如果 postId 为空，使用 relatedId（新接口，仅当 relatedType = "post" 时）
            else if (comment.getRelatedId() != null && "post".equals(comment.getRelatedType())) {
                postIdSet.add(comment.getRelatedId());
            }
        }
        
        if (postIdSet.isEmpty()) {
            return new Page<>(current, size, 0);
        }
        
        List<Long> postIdList = new ArrayList<>(postIdSet);
        
        // 查询帖子
        Page<Post> page = new Page<>(current, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Post::getId, postIdList)
                .ne(Post::getStatus, 3) // 不包含已删除的
                .orderByDesc(Post::getCreateTime);
        return page(page, wrapper);
    }
}
