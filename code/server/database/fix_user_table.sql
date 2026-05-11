-- 修复user表结构
-- 如果表已存在但字段不完整，执行此脚本修复

USE `2026_04_forum`;

-- 检查表是否存在
-- 如果不存在，先执行schema.sql创建表

-- 如果表存在但字段缺失，执行以下ALTER语句添加字段

-- 检查并添加student_id字段
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `student_id` VARCHAR(50) UNIQUE COMMENT '学号' AFTER `id`;

-- 检查并添加其他可能缺失的字段
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `mute_end_time` DATETIME COMMENT '禁言结束时间（NULL表示永久禁言）' AFTER `status`,
ADD COLUMN IF NOT EXISTS `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`,
ADD COLUMN IF NOT EXISTS `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`,
ADD COLUMN IF NOT EXISTS `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`,
ADD COLUMN IF NOT EXISTS `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`,
ADD COLUMN IF NOT EXISTS `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;

-- 添加索引（如果不存在）
CREATE INDEX IF NOT EXISTS `idx_student_id` ON `user` (`student_id`);
CREATE INDEX IF NOT EXISTS `idx_username` ON `user` (`username`);
CREATE INDEX IF NOT EXISTS `idx_status` ON `user` (`status`);
