-- 一次性修复user表的所有字段
-- 根据User.java实体类，确保所有字段都存在

USE `2026_04_forum`;

-- 如果表不存在，先创建完整表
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

-- 如果表已存在，逐个添加缺失的字段
-- 注意：如果字段已存在会报错，可以忽略

-- 添加student_id字段
ALTER TABLE `user` ADD COLUMN `student_id` VARCHAR(50) UNIQUE COMMENT '学号' AFTER `id`;

-- 添加email字段
ALTER TABLE `user` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;

-- 添加phone字段（当前缺失）
ALTER TABLE `user` ADD COLUMN `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;

-- 添加mute_end_time字段
ALTER TABLE `user` ADD COLUMN `mute_end_time` DATETIME COMMENT '禁言结束时间' AFTER `status`;

-- 添加mute_reason字段
ALTER TABLE `user` ADD COLUMN `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`;

-- 添加post_count字段
ALTER TABLE `user` ADD COLUMN `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`;

-- 添加comment_count字段
ALTER TABLE `user` ADD COLUMN `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`;

-- 添加follower_count字段
ALTER TABLE `user` ADD COLUMN `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`;

-- 添加following_count字段
ALTER TABLE `user` ADD COLUMN `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;

-- 添加索引（如果不存在会报错，可以忽略）
CREATE INDEX `idx_student_id` ON `user` (`student_id`);
CREATE INDEX `idx_username` ON `user` (`username`);
CREATE INDEX `idx_status` ON `user` (`status`);

-- 验证修复结果
SELECT '=== 修复完成，user表字段检查 ===' AS '检查项';
DESC `user`;

-- 检查字段数量（应该是18个字段）
SELECT '=== 字段数量检查 ===' AS '检查项';
SELECT COUNT(*) AS '字段数量（应该为18）'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = '2026_04_forum' 
  AND TABLE_NAME = 'user';
