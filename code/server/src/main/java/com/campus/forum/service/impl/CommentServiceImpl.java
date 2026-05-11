package com.campus.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.forum.entity.Comment;
import com.campus.forum.entity.Message;
import com.campus.forum.entity.Post;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.CommentMapper;
import com.campus.forum.mapper.UserMapper;
import com.campus.forum.service.CommentService;
import com.campus.forum.service.MessageService;
import com.campus.forum.service.PostService;
import com.campus.forum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.format.DateTimeFormatter;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private PostService postService;

    @Autowired
    private UserService userService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void addComment(Comment comment, Long userId) {
        // 检查用户是否被禁言
        User user = userService.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() == 2) {
            // 检查禁言是否过期
            if (user.getMuteEndTime() != null && user.getMuteEndTime().isAfter(java.time.LocalDateTime.now())) {
                String timeStr = user.getMuteEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                throw new RuntimeException("您已被禁言，无法发表评论" + 
                    (user.getMuteReason() != null ? "，原因：" + user.getMuteReason() : "") + 
                    "，解禁时间：" + timeStr);
            }
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("您的账号已被封禁，无法发表评论");
        }
        
        Post post = postService.getById(comment.getPostId());
        if (post == null || post.getStatus() != 1) {
            throw new RuntimeException("帖子不存在或已下架");
        }
        // 为了兼容新接口，同时设置relatedId和relatedType
        if (comment.getRelatedId() == null) {
            comment.setRelatedId(comment.getPostId());
        }
        if (comment.getRelatedType() == null) {
            comment.setRelatedType("post");
        }
        // 无论是否匿名，都记录用户ID，这样用户可以删除自己的评论
        // 匿名只是对外隐藏，内部仍然需要记录发布者
        if (comment.getIsAnonymous() == null) {
            comment.setIsAnonymous(0);
        }
        // 处理parentId：如果未设置或为null，默认为0（顶级评论）
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        // 如果parentId不为0，验证父评论是否存在
        Comment parentComment = null;
        if (comment.getParentId() != 0) {
            parentComment = getById(comment.getParentId());
            if (parentComment == null || parentComment.getStatus() != 1) {
                throw new RuntimeException("父评论不存在或已删除");
            }
            // 确保父评论的关联信息与子评论一致
            if (comment.getRelatedId() == null) {
                comment.setRelatedId(parentComment.getRelatedId());
            }
            if (comment.getRelatedType() == null) {
                comment.setRelatedType(parentComment.getRelatedType());
            }
        }
        // 无论是否匿名，都记录用户ID
        comment.setUserId(userId);
        comment.setStatus(1);
        save(comment);
        // 更新帖子评论数
        post.setCommentCount(post.getCommentCount() + 1);
        postService.updateById(post);
        
        // 如果是回复评论（parentId不为0），给父评论作者发送@提醒消息
        if (parentComment != null && parentComment.getUserId() != null) {
            Long parentCommentUserId = parentComment.getUserId();
            // 如果父评论的作者不是当前用户，发送@提醒消息
            if (!parentCommentUserId.equals(userId)) {
                User fromUser = userService.getById(userId);
                String fromUserName = fromUser != null ? fromUser.getNickname() : "匿名用户";
                
                Message replyMessage = new Message();
                replyMessage.setFromUserId(userId);
                replyMessage.setToUserId(parentCommentUserId);
                replyMessage.setType(2); // @提醒
                replyMessage.setRelatedId(post.getId());
                replyMessage.setContent(fromUserName + " 回复了你的评论：" + comment.getContent());
                replyMessage.setIsRead(0);
                messageService.sendMessage(replyMessage);
            }
        }
        
        // 解析@用户并发送提醒
        parseAndSendMentionNotifications(comment, userId, post.getId());
    }

    @Override
    public void addCommentByRelated(Comment comment, Long userId) {
        // 检查用户是否被禁言
        User user = userService.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() == 2) {
            // 检查禁言是否过期
            if (user.getMuteEndTime() != null && user.getMuteEndTime().isAfter(java.time.LocalDateTime.now())) {
                String timeStr = user.getMuteEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                throw new RuntimeException("您已被禁言，无法发表评论" + 
                    (user.getMuteReason() != null ? "，原因：" + user.getMuteReason() : "") + 
                    "，解禁时间：" + timeStr);
            }
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("您的账号已被封禁，无法发表评论");
        }
        
        // 设置关联信息
        comment.setRelatedId(comment.getRelatedId());
        comment.setRelatedType(comment.getRelatedType());
        // 为了兼容，也设置postId（如果是post类型）
        if ("post".equals(comment.getRelatedType())) {
            comment.setPostId(comment.getRelatedId());
        } else {
            // 如果不是post类型，设置postId为null，避免数据库报错
            comment.setPostId(null);
        }
        
        if (comment.getIsAnonymous() == null) {
            comment.setIsAnonymous(0);
        }
        // 处理parentId：如果未设置或为null，默认为0（顶级评论）
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        // 如果parentId不为0，验证父评论是否存在
        Comment parentComment = null;
        if (comment.getParentId() != 0) {
            parentComment = getById(comment.getParentId());
            if (parentComment == null || parentComment.getStatus() != 1) {
                throw new RuntimeException("父评论不存在或已删除");
            }
            // 确保父评论的关联信息与子评论一致
            if (comment.getRelatedId() == null) {
                comment.setRelatedId(parentComment.getRelatedId());
            }
            if (comment.getRelatedType() == null) {
                comment.setRelatedType(parentComment.getRelatedType());
            }
        }
        comment.setUserId(userId);
        comment.setStatus(1);
        save(comment);
        
        // 如果是帖子评论，更新帖子评论数
        if ("post".equals(comment.getRelatedType())) {
            Post post = postService.getById(comment.getRelatedId());
            if (post != null) {
                post.setCommentCount(post.getCommentCount() + 1);
                postService.updateById(post);
            }
            
            // 如果是回复评论（parentId不为0），给父评论作者发送@提醒消息
            if (parentComment != null && parentComment.getUserId() != null) {
                Long parentCommentUserId = parentComment.getUserId();
                // 如果父评论的作者不是当前用户，发送@提醒消息
                if (!parentCommentUserId.equals(userId)) {
                    User fromUser = userService.getById(userId);
                    String fromUserName = fromUser != null ? fromUser.getNickname() : "匿名用户";
                    
                    Message replyMessage = new Message();
                    replyMessage.setFromUserId(userId);
                    replyMessage.setToUserId(parentCommentUserId);
                    replyMessage.setType(2); // @提醒
                    replyMessage.setRelatedId(comment.getRelatedId());
                    replyMessage.setContent(fromUserName + " 回复了你的评论：" + comment.getContent());
                    replyMessage.setIsRead(0);
                    messageService.sendMessage(replyMessage);
                }
            }
            
            // 解析@用户并发送提醒
            parseAndSendMentionNotifications(comment, userId, comment.getRelatedId());
        }
    }

    @Override
    public Page<Comment> getCommentPage(Long postId, Integer current, Integer size) {
        Page<Comment> page = new Page<>(current, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getPostId, postId)
                .eq(Comment::getStatus, 1)
                .eq(Comment::getParentId, 0) // 只查询顶级评论
                .orderByDesc(Comment::getCreateTime);
        Page<Comment> result = page(page, wrapper);
        // 填充用户信息和子评论
        fillUserInfo(result.getRecords());
        fillChildrenComments(result.getRecords(), postId, "post");
        return result;
    }

    @Override
    public Page<Comment> getCommentPageByRelated(Long relatedId, String relatedType, Integer current, Integer size) {
        Page<Comment> page = new Page<>(current, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getRelatedId, relatedId)
                .eq(Comment::getRelatedType, relatedType)
                .eq(Comment::getStatus, 1)
                .eq(Comment::getParentId, 0) // 只查询顶级评论
                .orderByDesc(Comment::getCreateTime);
        Page<Comment> result = page(page, wrapper);
        // 填充用户信息和子评论
        fillUserInfo(result.getRecords());
        fillChildrenComments(result.getRecords(), relatedId, relatedType);
        return result;
    }
    
    /**
     * 填充评论的用户信息
     */
    private void fillUserInfo(java.util.List<Comment> comments) {
        if (comments == null || comments.isEmpty()) {
            return;
        }
        for (Comment comment : comments) {
            if (comment.getUserId() != null) {
                User user = userService.getById(comment.getUserId());
                comment.setUser(user);
            }
        }
    }
    
    /**
     * 填充评论的子评论（回复）
     * 支持递归查询所有层级的子评论
     */
    private void fillChildrenComments(java.util.List<Comment> parentComments, Long relatedId, String relatedType) {
        if (parentComments == null || parentComments.isEmpty()) {
            return;
        }
        
        // 收集所有需要查询的评论ID（包括顶级评论和所有子评论）
        java.util.Set<Long> allCommentIds = new java.util.HashSet<>();
        for (Comment comment : parentComments) {
            allCommentIds.add(comment.getId());
        }
        
        // 递归查询所有子评论
        java.util.List<Comment> allChildren = new java.util.ArrayList<>();
        java.util.Set<Long> processedIds = new java.util.HashSet<>();
        
        // 第一轮：查询顶级评论的直接子评论
        java.util.List<Long> currentLevelIds = new java.util.ArrayList<>(allCommentIds);
        
        while (!currentLevelIds.isEmpty()) {
            LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(Comment::getParentId, currentLevelIds)
                    .eq(Comment::getStatus, 1)
                    .orderByAsc(Comment::getCreateTime);
            
            java.util.List<Comment> children = list(wrapper);
            
            // 准备下一轮查询的ID
            java.util.List<Long> nextLevelIds = new java.util.ArrayList<>();
            for (Comment child : children) {
                if (!processedIds.contains(child.getId())) {
                    allChildren.add(child);
                    allCommentIds.add(child.getId());
                    processedIds.add(child.getId());
                    nextLevelIds.add(child.getId());
                }
            }
            
            currentLevelIds = nextLevelIds;
        }
        
        // 填充子评论的用户信息
        fillUserInfo(allChildren);
        
        // 为每个父评论设置子评论列表
        java.util.Map<Long, java.util.List<Comment>> childrenMap = new java.util.HashMap<>();
        for (Comment child : allChildren) {
            Long parentId = child.getParentId();
            childrenMap.computeIfAbsent(parentId, k -> new java.util.ArrayList<>()).add(child);
        }
        
        // 递归设置子评论
        setChildrenRecursively(parentComments, childrenMap);
    }
    
    /**
     * 递归设置子评论
     */
    private void setChildrenRecursively(java.util.List<Comment> comments, java.util.Map<Long, java.util.List<Comment>> childrenMap) {
        for (Comment comment : comments) {
            java.util.List<Comment> children = childrenMap.get(comment.getId());
            if (children != null && !children.isEmpty()) {
                comment.setChildren(children);
                // 递归设置子评论的子评论
                setChildrenRecursively(children, childrenMap);
            } else {
                comment.setChildren(new java.util.ArrayList<>());
            }
        }
    }

    /**
     * 解析@用户并发送提醒消息
     * @格式：@用户名 或 @学号
     */
    private void parseAndSendMentionNotifications(Comment comment, Long fromUserId, Long postId) {
        if (comment.getContent() == null || comment.getContent().isEmpty()) {
            return;
        }
        
        // 使用正则表达式匹配@用户名或@学号
        // 格式：@用户名 或 @学号（支持中文、英文、数字）
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("@([\\u4e00-\\u9fa5a-zA-Z0-9]+)");
        java.util.regex.Matcher matcher = pattern.matcher(comment.getContent());
        
        java.util.Set<Long> mentionedUserIds = new java.util.HashSet<>();
        
        while (matcher.find()) {
            String mention = matcher.group(1); // 提取@后面的内容
            
            // 通过用户名或学号查找用户
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.and(w -> w.eq(User::getUsername, mention)
                    .or().eq(User::getStudentId, mention)
                    .or().eq(User::getNickname, mention));
            
            User mentionedUser = userMapper.selectOne(wrapper);
            if (mentionedUser != null && !mentionedUser.getId().equals(fromUserId)) {
                mentionedUserIds.add(mentionedUser.getId());
            }
        }
        
        // 发送@提醒消息
        User fromUser = userService.getById(fromUserId);
        String fromUserName = fromUser != null ? fromUser.getNickname() : "匿名用户";
        
        for (Long mentionedUserId : mentionedUserIds) {
            Message message = new Message();
            message.setFromUserId(fromUserId);
            message.setToUserId(mentionedUserId);
            message.setType(2); // @提醒
            message.setRelatedId(postId);
            message.setContent(fromUserName + " 在评论中@了你：" + comment.getContent());
            message.setIsRead(0);
            messageService.sendMessage(message);
        }
    }
}
