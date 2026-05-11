-- 系统性修复所有表的字段
-- 根据实体类定义，确保所有字段都存在
-- 如果字段已存在会报错，可以忽略

USE `2026_04_forum`;

-- ============================================
-- 1. user表 - 学生用户表
-- ============================================
-- 必需字段：id, student_id, username, password, nickname, avatar, signature, 
--          email, phone, status, mute_end_time, mute_reason, post_count, 
--          comment_count, follower_count, following_count, create_time, update_time

-- 逐个添加字段（如果已存在会报错，可以忽略）
ALTER TABLE `user` ADD COLUMN `student_id` VARCHAR(50) UNIQUE COMMENT '学号' AFTER `id`;
ALTER TABLE `user` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;
ALTER TABLE `user` ADD COLUMN `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;
ALTER TABLE `user` ADD COLUMN `mute_end_time` DATETIME COMMENT '禁言结束时间' AFTER `status`;
ALTER TABLE `user` ADD COLUMN `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`;
ALTER TABLE `user` ADD COLUMN `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`;
ALTER TABLE `user` ADD COLUMN `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`;
ALTER TABLE `user` ADD COLUMN `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`;
ALTER TABLE `user` ADD COLUMN `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;

-- ============================================
-- 2. admin表 - 管理员表
-- ============================================
-- 必需字段：id, username, password, real_name, email, phone, status, create_time, update_time
ALTER TABLE `admin` ADD COLUMN `real_name` VARCHAR(50) COMMENT '真实姓名' AFTER `password`;
ALTER TABLE `admin` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `real_name`;
ALTER TABLE `admin` ADD COLUMN `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;

-- ============================================
-- 3. post表 - 帖子表
-- ============================================
-- 必需字段：id, section_id, user_id, title, content, images, is_anonymous, status,
--          audit_status, audit_reason, view_count, like_count, comment_count,
--          is_top, is_hot, create_time, update_time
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
-- 4. comment表 - 评论表
-- ============================================
-- 必需字段：id, post_id, user_id, parent_id, content, is_anonymous, status, like_count, create_time, update_time
ALTER TABLE `comment` ADD COLUMN `post_id` BIGINT NOT NULL COMMENT '帖子ID' AFTER `id`;
ALTER TABLE `comment` ADD COLUMN `user_id` BIGINT COMMENT '用户ID' AFTER `post_id`;
ALTER TABLE `comment` ADD COLUMN `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID' AFTER `user_id`;
ALTER TABLE `comment` ADD COLUMN `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名' AFTER `content`;
ALTER TABLE `comment` ADD COLUMN `like_count` INT DEFAULT 0 COMMENT '点赞数' AFTER `status`;

-- ============================================
-- 5. forum_section表 - 板块表
-- ============================================
-- 必需字段：id, name, description, icon, type, is_anonymous, is_enabled, sort_order, post_count, create_time, update_time
ALTER TABLE `forum_section` ADD COLUMN `icon` VARCHAR(255) COMMENT '板块图标' AFTER `description`;
ALTER TABLE `forum_section` ADD COLUMN `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否强制匿名' AFTER `type`;
ALTER TABLE `forum_section` ADD COLUMN `is_enabled` TINYINT DEFAULT 1 COMMENT '是否启用' AFTER `is_anonymous`;
ALTER TABLE `forum_section` ADD COLUMN `sort_order` INT DEFAULT 0 COMMENT '排序顺序' AFTER `is_enabled`;
ALTER TABLE `forum_section` ADD COLUMN `post_count` INT DEFAULT 0 COMMENT '帖子数量' AFTER `sort_order`;

-- ============================================
-- 6. lost_found表 - 失物招领表
-- ============================================
-- 必需字段：id, user_id, type, item_name, location, description, images, contact, status, create_time, update_time
ALTER TABLE `lost_found` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '用户ID' AFTER `id`;
ALTER TABLE `lost_found` ADD COLUMN `item_name` VARCHAR(200) NOT NULL COMMENT '物品名称' AFTER `type`;
ALTER TABLE `lost_found` ADD COLUMN `location` VARCHAR(200) COMMENT '丢失/拾取地点' AFTER `item_name`;
ALTER TABLE `lost_found` ADD COLUMN `images` TEXT COMMENT '图片URL列表' AFTER `description`;
ALTER TABLE `lost_found` ADD COLUMN `contact` VARCHAR(200) COMMENT '联系方式' AFTER `images`;

-- ============================================
-- 7. errand表 - 跑腿需求表
-- ============================================
-- 必需字段：id, user_id, type, title, description, location, deadline, fee, contact, status, create_time, update_time
ALTER TABLE `errand` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '发布用户ID' AFTER `id`;
ALTER TABLE `errand` ADD COLUMN `location` VARCHAR(200) COMMENT '地点' AFTER `description`;
ALTER TABLE `errand` ADD COLUMN `deadline` DATETIME COMMENT '截止时间' AFTER `location`;
ALTER TABLE `errand` ADD COLUMN `fee` DECIMAL(10, 2) COMMENT '费用' AFTER `deadline`;
ALTER TABLE `errand` ADD COLUMN `contact` VARCHAR(200) COMMENT '联系方式' AFTER `fee`;

-- ============================================
-- 8. group_activity表 - 组局表
-- ============================================
-- 必需字段：id, user_id, category, title, description, location, activity_time, 
--          max_participants, current_participants, contact, status, create_time, update_time
ALTER TABLE `group_activity` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '发起用户ID' AFTER `id`;
ALTER TABLE `group_activity` ADD COLUMN `location` VARCHAR(200) COMMENT '地点' AFTER `description`;
ALTER TABLE `group_activity` ADD COLUMN `activity_time` DATETIME COMMENT '活动时间' AFTER `location`;
ALTER TABLE `group_activity` ADD COLUMN `max_participants` INT COMMENT '最大参与人数' AFTER `activity_time`;
ALTER TABLE `group_activity` ADD COLUMN `current_participants` INT DEFAULT 0 COMMENT '当前参与人数' AFTER `max_participants`;
ALTER TABLE `group_activity` ADD COLUMN `contact` VARCHAR(200) COMMENT '联系方式' AFTER `current_participants`;

-- ============================================
-- 9. flea_market表 - 跳蚤市场表
-- ============================================
-- 必需字段：id, user_id, item_name, description, price, images, contact, status, create_time, update_time
ALTER TABLE `flea_market` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '用户ID' AFTER `id`;
ALTER TABLE `flea_market` ADD COLUMN `item_name` VARCHAR(200) NOT NULL COMMENT '物品名称' AFTER `user_id`;
ALTER TABLE `flea_market` ADD COLUMN `images` TEXT COMMENT '图片URL列表' AFTER `price`;
ALTER TABLE `flea_market` ADD COLUMN `contact` VARCHAR(200) COMMENT '联系方式' AFTER `images`;

-- ============================================
-- 10. study_service表 - 学习服务表
-- ============================================
-- 必需字段：id, user_id, type, title, content, files, images, category, 
--          view_count, like_count, download_count, status, create_time, update_time
ALTER TABLE `study_service` ADD COLUMN `user_id` BIGINT NOT NULL COMMENT '用户ID' AFTER `id`;
ALTER TABLE `study_service` ADD COLUMN `files` TEXT COMMENT '文件URL列表' AFTER `content`;
ALTER TABLE `study_service` ADD COLUMN `images` TEXT COMMENT '图片URL列表' AFTER `files`;
ALTER TABLE `study_service` ADD COLUMN `category` VARCHAR(50) COMMENT '分类' AFTER `images`;
ALTER TABLE `study_service` ADD COLUMN `view_count` INT DEFAULT 0 COMMENT '浏览量' AFTER `category`;
ALTER TABLE `study_service` ADD COLUMN `like_count` INT DEFAULT 0 COMMENT '点赞数' AFTER `view_count`;
ALTER TABLE `study_service` ADD COLUMN `download_count` INT DEFAULT 0 COMMENT '下载量' AFTER `like_count`;

-- ============================================
-- 11. campus_notice表 - 校园公告表
-- ============================================
-- 必需字段：id, type, title, content, file_url, image_url, is_enabled, create_time, update_time
ALTER TABLE `campus_notice` ADD COLUMN `file_url` VARCHAR(500) COMMENT '文件URL' AFTER `content`;
ALTER TABLE `campus_notice` ADD COLUMN `image_url` VARCHAR(500) COMMENT '图片URL' AFTER `file_url`;
ALTER TABLE `campus_notice` ADD COLUMN `is_enabled` TINYINT DEFAULT 1 COMMENT '是否启用' AFTER `image_url`;

-- ============================================
-- 12. message表 - 消息表
-- ============================================
-- 必需字段：id, from_user_id, to_user_id, type, related_id, content, is_read, create_time
ALTER TABLE `message` ADD COLUMN `from_user_id` BIGINT COMMENT '发送用户ID' AFTER `id`;
ALTER TABLE `message` ADD COLUMN `to_user_id` BIGINT NOT NULL COMMENT '接收用户ID' AFTER `from_user_id`;
ALTER TABLE `message` ADD COLUMN `related_id` BIGINT COMMENT '关联ID' AFTER `type`;
ALTER TABLE `message` ADD COLUMN `is_read` TINYINT DEFAULT 0 COMMENT '是否已读' AFTER `content`;

-- ============================================
-- 验证修复结果
-- ============================================
SELECT '修复完成！请检查表结构' AS '提示';
SELECT 'user表结构：' AS '检查';
DESC `user`;
