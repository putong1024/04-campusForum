-- 完整的数据库检查和修复脚本
-- 检查所有表是否存在，字段是否完整

USE `2026_04_forum`;

-- ============================================
-- 1. 检查并修复user表
-- ============================================
-- 如果表不存在，创建表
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

-- 如果表已存在，添加缺失的字段（如果字段已存在会报错，可以忽略）
-- 注意：MySQL 5.7不支持IF NOT EXISTS，需要手动检查或忽略错误

-- 添加student_id（如果不存在）
-- 如果报错Duplicate column，说明已存在，继续执行
ALTER TABLE `user` ADD COLUMN `student_id` VARCHAR(50) UNIQUE COMMENT '学号' AFTER `id`;

-- 添加其他字段
ALTER TABLE `user` 
ADD COLUMN `mute_end_time` DATETIME COMMENT '禁言结束时间' AFTER `status`,
ADD COLUMN `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`,
ADD COLUMN `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`,
ADD COLUMN `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`,
ADD COLUMN `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`,
ADD COLUMN `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;

-- ============================================
-- 2. 验证所有表
-- ============================================
SELECT '检查表数量' AS '检查项';
SELECT COUNT(*) AS '表数量' FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = '2026_04_forum';
-- 应该返回18

SELECT '检查user表字段' AS '检查项';
DESC `user`;

-- ============================================
-- 3. 如果其他表也有问题，执行完整schema
-- ============================================
-- 如果发现其他表也有字段缺失问题，执行：
-- SOURCE server/database/schema.sql;

-- ============================================
-- 4. 验证修复结果
-- ============================================
SELECT '修复完成！请检查上面的表结构' AS '提示';
