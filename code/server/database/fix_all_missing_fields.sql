-- 修复所有可能缺失的字段
-- 根据实体类检查，确保所有字段都存在

USE `2026_04_forum`;

-- ============================================
-- user表 - 添加所有可能缺失的字段
-- ============================================
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `student_id` VARCHAR(50) UNIQUE COMMENT '学号' AFTER `id`;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `mute_end_time` DATETIME COMMENT '禁言结束时间' AFTER `status`;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;

-- 注意：MySQL 5.7不支持 IF NOT EXISTS，如果报错说明字段已存在，可以忽略
-- MySQL 8.0+支持 IF NOT EXISTS

-- 如果MySQL版本不支持IF NOT EXISTS，使用以下方式（忽略错误）：
-- ALTER TABLE `user` ADD COLUMN `student_id` VARCHAR(50) UNIQUE COMMENT '学号' AFTER `id`;
-- ALTER TABLE `user` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;
-- ALTER TABLE `user` ADD COLUMN `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;
-- ALTER TABLE `user` ADD COLUMN `mute_end_time` DATETIME COMMENT '禁言结束时间' AFTER `status`;
-- ALTER TABLE `user` ADD COLUMN `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`;
-- ALTER TABLE `user` ADD COLUMN `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`;
-- ALTER TABLE `user` ADD COLUMN `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`;
-- ALTER TABLE `user` ADD COLUMN `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`;
-- ALTER TABLE `user` ADD COLUMN `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;

-- ============================================
-- 验证
-- ============================================
DESC `user`;
