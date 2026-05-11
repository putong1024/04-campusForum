-- 校园论坛数据库设计
-- 数据库名：2026_04_forum

-- 1. 管理员表
CREATE TABLE IF NOT EXISTS `admin` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `email` VARCHAR(100) COMMENT '邮箱',
  `phone` VARCHAR(20) COMMENT '手机号',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_username` (`username`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 2. 学生用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  `student_id` VARCHAR(50) UNIQUE COMMENT '学号',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
  `nickname` VARCHAR(50) NOT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) COMMENT '头像URL',
  `signature` VARCHAR(200) COMMENT '个性签名',
  `email` VARCHAR(100) COMMENT '邮箱',
  `phone` VARCHAR(20) COMMENT '手机号',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-封禁，1-正常，2-禁言',
  `mute_end_time` DATETIME COMMENT '禁言结束时间（NULL表示永久禁言）',
  `mute_reason` VARCHAR(500) COMMENT '禁言原因',
  `post_count` INT DEFAULT 0 COMMENT '发帖数量',
  `comment_count` INT DEFAULT 0 COMMENT '评论数量',
  `follower_count` INT DEFAULT 0 COMMENT '粉丝数量',
  `following_count` INT DEFAULT 0 COMMENT '关注数量',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_student_id` (`student_id`),
  INDEX `idx_username` (`username`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生用户表';

-- 3. 用户关注关系表
CREATE TABLE IF NOT EXISTS `user_follow` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `follow_user_id` BIGINT NOT NULL COMMENT '关注的用户ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY `uk_user_follow` (`user_id`, `follow_user_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_follow_user_id` (`follow_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注关系表';

-- 4. 论坛板块表
CREATE TABLE IF NOT EXISTS `forum_section` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '板块ID',
  `name` VARCHAR(100) NOT NULL COMMENT '板块名称',
  `description` VARCHAR(500) COMMENT '板块描述',
  `icon` VARCHAR(255) COMMENT '板块图标',
  `type` TINYINT DEFAULT 1 COMMENT '板块类型：1-普通板块，2-表白墙板块',
  `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否强制匿名：0-否，1-是',
  `is_enabled` TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
  `post_count` INT DEFAULT 0 COMMENT '帖子数量',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_type` (`type`),
  INDEX `idx_is_enabled` (`is_enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛板块表';

-- 5. 帖子表
CREATE TABLE IF NOT EXISTS `post` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子ID',
  `section_id` BIGINT NOT NULL COMMENT '板块ID',
  `user_id` BIGINT COMMENT '用户ID（匿名帖子为NULL）',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `images` TEXT COMMENT '图片URL列表（JSON格式）',
  `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-待审核，1-正常，2-下架，3-删除',
  `audit_status` TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核，1-通过，2-拒绝',
  `audit_reason` VARCHAR(500) COMMENT '审核原因',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT DEFAULT 0 COMMENT '评论数',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
  `is_hot` TINYINT DEFAULT 0 COMMENT '是否热门：0-否，1-是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_section_id` (`section_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_audit_status` (`audit_status`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

-- 6. 帖子点赞表
CREATE TABLE IF NOT EXISTS `post_like` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `post_id` BIGINT NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
  INDEX `idx_post_id` (`post_id`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';

-- 7. 帖子收藏表
CREATE TABLE IF NOT EXISTS `post_favorite` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `post_id` BIGINT NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
  INDEX `idx_post_id` (`post_id`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子收藏表';

-- 8. 评论表
CREATE TABLE IF NOT EXISTS `comment` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
  `post_id` BIGINT NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT COMMENT '用户ID（匿名评论为NULL）',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID（0表示顶级评论）',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-删除，1-正常',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_post_id` (`post_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_parent_id` (`parent_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 9. 评论点赞表
CREATE TABLE IF NOT EXISTS `comment_like` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `comment_id` BIGINT NOT NULL COMMENT '评论ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
  INDEX `idx_comment_id` (`comment_id`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表';

-- 10. 失物招领表
CREATE TABLE IF NOT EXISTS `lost_found` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `type` TINYINT NOT NULL COMMENT '类型：1-失物，2-招领',
  `item_name` VARCHAR(200) NOT NULL COMMENT '物品名称',
  `location` VARCHAR(200) COMMENT '丢失/拾取地点',
  `description` TEXT COMMENT '物品描述',
  `images` TEXT COMMENT '图片URL列表（JSON格式）',
  `contact` VARCHAR(200) COMMENT '联系方式',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-招领中，2-已找回，3-已下架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_type` (`type`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物招领表';

-- 11. 跳蚤市场表
CREATE TABLE IF NOT EXISTS `flea_market` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `item_name` VARCHAR(200) NOT NULL COMMENT '物品名称',
  `description` TEXT COMMENT '物品描述',
  `price` DECIMAL(10, 2) COMMENT '价格',
  `images` TEXT COMMENT '图片URL列表（JSON格式）',
  `contact` VARCHAR(200) COMMENT '联系方式',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-上架，2-下架，3-删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跳蚤市场表';

-- 12. 跑腿需求表
CREATE TABLE IF NOT EXISTS `errand` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '发布用户ID',
  `type` TINYINT NOT NULL COMMENT '类型：1-需求，2-服务',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `description` TEXT COMMENT '描述',
  `location` VARCHAR(200) COMMENT '地点',
  `deadline` DATETIME COMMENT '截止时间',
  `fee` DECIMAL(10, 2) COMMENT '费用',
  `contact` VARCHAR(200) COMMENT '联系方式',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-进行中，2-已完成，3-已取消',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_type` (`type`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跑腿需求表';

-- 13. 组局表
CREATE TABLE IF NOT EXISTS `group_activity` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '发起用户ID',
  `category` TINYINT NOT NULL COMMENT '类别：1-拼车，2-游戏组局，3-外出组局，4-其他',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `description` TEXT COMMENT '描述',
  `location` VARCHAR(200) COMMENT '地点',
  `activity_time` DATETIME COMMENT '活动时间',
  `max_participants` INT COMMENT '最大参与人数',
  `current_participants` INT DEFAULT 0 COMMENT '当前参与人数',
  `contact` VARCHAR(200) COMMENT '联系方式',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-招募中，2-已满员，3-已结束，4-已取消',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_category` (`category`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组局表';

-- 14. 组局参与表
CREATE TABLE IF NOT EXISTS `group_activity_participant` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `activity_id` BIGINT NOT NULL COMMENT '组局ID',
  `user_id` BIGINT NOT NULL COMMENT '参与用户ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '参与时间',
  UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
  INDEX `idx_activity_id` (`activity_id`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组局参与表';

-- 15. 学习服务表
CREATE TABLE IF NOT EXISTS `study_service` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `type` TINYINT NOT NULL COMMENT '类型：1-资料分享，2-答疑专区，3-经验分享',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `files` TEXT COMMENT '文件URL列表（JSON格式）',
  `images` TEXT COMMENT '图片URL列表（JSON格式）',
  `category` VARCHAR(50) COMMENT '分类（如：课件、复习资料、选课经验、考试经验等）',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `download_count` INT DEFAULT 0 COMMENT '下载量',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-正常，2-下架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_type` (`type`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习服务表';

-- 16. 校园公告表
CREATE TABLE IF NOT EXISTS `campus_notice` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `type` TINYINT NOT NULL COMMENT '类型：1-校历，2-校车时间，3-校园地图',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `file_url` VARCHAR(500) COMMENT '文件URL',
  `image_url` VARCHAR(500) COMMENT '图片URL',
  `is_enabled` TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_type` (`type`),
  INDEX `idx_is_enabled` (`is_enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校园公告表';

-- 17. 消息表
CREATE TABLE IF NOT EXISTS `message` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
  `from_user_id` BIGINT COMMENT '发送用户ID（系统消息为NULL）',
  `to_user_id` BIGINT NOT NULL COMMENT '接收用户ID',
  `type` TINYINT NOT NULL COMMENT '消息类型：1-私信，2-@提醒，3-点赞，4-评论，5-系统通知',
  `related_id` BIGINT COMMENT '关联ID（帖子ID、评论ID等）',
  `content` TEXT COMMENT '消息内容',
  `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_to_user_id` (`to_user_id`),
  INDEX `idx_type` (`type`),
  INDEX `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- 18. 系统统计表（可选，用于缓存统计数据）
CREATE TABLE IF NOT EXISTS `system_statistics` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `user_count` INT DEFAULT 0 COMMENT '用户总数',
  `post_count` INT DEFAULT 0 COMMENT '帖子总数',
  `comment_count` INT DEFAULT 0 COMMENT '评论总数',
  `section_count` INT DEFAULT 0 COMMENT '板块总数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY `uk_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统统计表';
