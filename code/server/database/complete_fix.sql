-- 完整的数据库修复脚本
-- 确保所有表的所有字段都存在
-- 如果字段已存在会报错，可以忽略

USE `2026_04_forum`;

-- ============================================
-- 1. 修复user表（学生用户表）
-- ============================================
-- 如果表不存在，先创建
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

-- 如果表已存在，添加缺失的字段
-- 注意：如果字段已存在会报错，可以忽略

-- 添加所有可能缺失的字段（逐个添加，避免一个失败影响其他）
ALTER TABLE `user` ADD COLUMN `student_id` VARCHAR(50) UNIQUE COMMENT '学号' AFTER `id`;
ALTER TABLE `user` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;
ALTER TABLE `user` ADD COLUMN `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;
ALTER TABLE `user` ADD COLUMN `mute_end_time` DATETIME COMMENT '禁言结束时间' AFTER `status`;
ALTER TABLE `user` ADD COLUMN `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`;
ALTER TABLE `user` ADD COLUMN `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`;
ALTER TABLE `user` ADD COLUMN `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`;
ALTER TABLE `user` ADD COLUMN `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`;
ALTER TABLE `user` ADD COLUMN `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;

-- 添加索引
CREATE INDEX `idx_student_id` ON `user` (`student_id`);
CREATE INDEX `idx_username` ON `user` (`username`);
CREATE INDEX `idx_status` ON `user` (`status`);

-- ============================================
-- 2. 修复admin表（管理员表）
-- ============================================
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

ALTER TABLE `admin` ADD COLUMN `real_name` VARCHAR(50) COMMENT '真实姓名' AFTER `password`;
ALTER TABLE `admin` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `real_name`;
ALTER TABLE `admin` ADD COLUMN `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;

-- ============================================
-- 3. 修复post表（帖子表）
-- ============================================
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

ALTER TABLE `post` ADD COLUMN `section_id` BIGINT NOT NULL COMMENT '板块ID' AFTER `id`;
ALTER TABLE `post` ADD COLUMN `user_id` BIGINT COMMENT '用户ID' AFTER `section_id`;
ALTER TABLE `post` ADD COLUMN `images` TEXT COMMENT '图片URL列表' AFTER `content`;
ALTER TABLE `post` ADD COLUMN `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名' AFTER `images`;
ALTER TABLE `post` ADD COLUMN `audit_status` TINYINT DEFAULT 0 COMMENT '审核状态' AFTER `status`;
ALTER TABLE `post` ADD COLUMN `audit_reason` VARCHAR(500) COMMENT '审核原因' AFTER `audit_status`;
ALTER TABLE `post` ADD COLUMN `view_count` INT DEFAULT 0 COMMENT '浏览量' AFTER `audit_reason`;
ALTER TABLE `post` ADD COLUMN `like_count` INT DEFAULT 0 COMMENT '点赞数' AFTER `view_count`;
ALTER TABLE `post` ADD COLUMN `comment_count` INT DEFAULT 0 COMMENT '评论数' AFTER `like_count`;
ALTER TABLE `post` ADD COLUMN `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶' AFTER `comment_count`;
ALTER TABLE `post` ADD COLUMN `is_hot` TINYINT DEFAULT 0 COMMENT '是否热门' AFTER `is_top`;

-- ============================================
-- 4. 修复comment表（评论表）
-- ============================================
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

ALTER TABLE `comment` ADD COLUMN `post_id` BIGINT NOT NULL COMMENT '帖子ID' AFTER `id`;
ALTER TABLE `comment` ADD COLUMN `user_id` BIGINT COMMENT '用户ID' AFTER `post_id`;
ALTER TABLE `comment` ADD COLUMN `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID' AFTER `user_id`;
ALTER TABLE `comment` ADD COLUMN `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名' AFTER `content`;
ALTER TABLE `comment` ADD COLUMN `like_count` INT DEFAULT 0 COMMENT '点赞数' AFTER `status`;

-- ============================================
-- 5. 修复forum_section表（板块表）
-- ============================================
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

ALTER TABLE `forum_section` ADD COLUMN `icon` VARCHAR(255) COMMENT '板块图标' AFTER `description`;
ALTER TABLE `forum_section` ADD COLUMN `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否强制匿名' AFTER `type`;
ALTER TABLE `forum_section` ADD COLUMN `is_enabled` TINYINT DEFAULT 1 COMMENT '是否启用' AFTER `is_anonymous`;
ALTER TABLE `forum_section` ADD COLUMN `sort_order` INT DEFAULT 0 COMMENT '排序顺序' AFTER `is_enabled`;
ALTER TABLE `forum_section` ADD COLUMN `post_count` INT DEFAULT 0 COMMENT '帖子数量' AFTER `sort_order`;

-- ============================================
-- 6. 修复其他关键表
-- ============================================

-- lost_found表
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

ALTER TABLE `lost_found` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '用户ID' AFTER `id`;
ALTER TABLE `lost_found` ADD COLUMN `item_name` VARCHAR(200) NOT NULL COMMENT '物品名称' AFTER `type`;
ALTER TABLE `lost_found` ADD COLUMN `location` VARCHAR(200) COMMENT '丢失/拾取地点' AFTER `item_name`;
ALTER TABLE `lost_found` ADD COLUMN `images` TEXT COMMENT '图片URL列表' AFTER `description`;
ALTER TABLE `lost_found` ADD COLUMN `contact` VARCHAR(200) COMMENT '联系方式' AFTER `images`;

-- errand表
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

ALTER TABLE `errand` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '发布用户ID' AFTER `id`;
ALTER TABLE `errand` ADD COLUMN `location` VARCHAR(200) COMMENT '地点' AFTER `description`;
ALTER TABLE `errand` ADD COLUMN `deadline` DATETIME COMMENT '截止时间' AFTER `location`;
ALTER TABLE `errand` ADD COLUMN `fee` DECIMAL(10, 2) COMMENT '费用' AFTER `deadline`;
ALTER TABLE `errand` ADD COLUMN `contact` VARCHAR(200) COMMENT '联系方式' AFTER `fee`;

-- group_activity表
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

ALTER TABLE `group_activity` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '发起用户ID' AFTER `id`;
ALTER TABLE `group_activity` ADD COLUMN `location` VARCHAR(200) COMMENT '地点' AFTER `description`;
ALTER TABLE `group_activity` ADD COLUMN `activity_time` DATETIME COMMENT '活动时间' AFTER `location`;
ALTER TABLE `group_activity` ADD COLUMN `max_participants` INT COMMENT '最大参与人数' AFTER `activity_time`;
ALTER TABLE `group_activity` ADD COLUMN `current_participants` INT DEFAULT 0 COMMENT '当前参与人数' AFTER `max_participants`;
ALTER TABLE `group_activity` ADD COLUMN `contact` VARCHAR(200) COMMENT '联系方式' AFTER `current_participants`;

-- flea_market表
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

ALTER TABLE `flea_market` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '用户ID' AFTER `id`;
ALTER TABLE `flea_market` ADD COLUMN `item_name` VARCHAR(200) NOT NULL COMMENT '物品名称' AFTER `user_id`;
ALTER TABLE `flea_market` ADD COLUMN `images` TEXT COMMENT '图片URL列表' AFTER `price`;
ALTER TABLE `flea_market` ADD COLUMN `contact` VARCHAR(200) COMMENT '联系方式' AFTER `images`;

-- study_service表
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

ALTER TABLE `study_service` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '用户ID' AFTER `id`;
ALTER TABLE `study_service` ADD COLUMN `files` TEXT COMMENT '文件URL列表' AFTER `content`;
ALTER TABLE `study_service` ADD COLUMN `images` TEXT COMMENT '图片URL列表' AFTER `files`;
ALTER TABLE `study_service` ADD COLUMN `category` VARCHAR(50) COMMENT '分类' AFTER `images`;
ALTER TABLE `study_service` ADD COLUMN `view_count` INT DEFAULT 0 COMMENT '浏览量' AFTER `category`;
ALTER TABLE `study_service` ADD COLUMN `like_count` INT DEFAULT 0 COMMENT '点赞数' AFTER `view_count`;
ALTER TABLE `study_service` ADD COLUMN `download_count` INT DEFAULT 0 COMMENT '下载量' AFTER `like_count`;

-- campus_notice表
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

ALTER TABLE `campus_notice` ADD COLUMN `file_url` VARCHAR(500) COMMENT '文件URL' AFTER `content`;
ALTER TABLE `campus_notice` ADD COLUMN `image_url` VARCHAR(500) COMMENT '图片URL' AFTER `file_url`;
ALTER TABLE `campus_notice` ADD COLUMN `is_enabled` TINYINT DEFAULT 1 COMMENT '是否启用' AFTER `image_url`;

-- message表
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

ALTER TABLE `message` ADD COLUMN `from_user_id` BIGINT COMMENT '发送用户ID' AFTER `id`;
ALTER TABLE `message` ADD COLUMN `to_user_id` BIGINT NOT NULL COMMENT '接收用户ID' AFTER `from_user_id`;
ALTER TABLE `message` ADD COLUMN `related_id` BIGINT COMMENT '关联ID' AFTER `type`;
ALTER TABLE `message` ADD COLUMN `is_read` TINYINT DEFAULT 0 COMMENT '是否已读' AFTER `content`;

-- ============================================
-- 验证修复结果
-- ============================================
SELECT '修复完成！请检查表结构' AS '提示';
SELECT '检查user表字段' AS '检查项';
DESC `user`;
