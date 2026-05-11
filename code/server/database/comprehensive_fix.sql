-- ============================================
-- 全面数据库修复脚本
-- ============================================
-- 修复所有可能的字段缺失问题，包括：
-- 1. update_time 字段缺失
-- 2. 其他可能缺失的字段
-- ============================================

USE `2026_04_forum`;

-- ============================================
-- 第一部分：修复 update_time 字段
-- ============================================
-- 以下表继承了 BaseEntity，但数据库表中缺少 update_time 字段

-- 1. 修复 comment_like 表
ALTER TABLE `comment_like` 
ADD COLUMN IF NOT EXISTS `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 2. 修复 group_activity_participant 表
ALTER TABLE `group_activity_participant` 
ADD COLUMN IF NOT EXISTS `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 3. 修复 message 表
ALTER TABLE `message` 
ADD COLUMN IF NOT EXISTS `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 4. 修复 post_favorite 表
ALTER TABLE `post_favorite` 
ADD COLUMN IF NOT EXISTS `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 5. 修复 post_like 表
ALTER TABLE `post_like` 
ADD COLUMN IF NOT EXISTS `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 6. 修复 user_follow 表
ALTER TABLE `user_follow` 
ADD COLUMN IF NOT EXISTS `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- ============================================
-- 第二部分：修复 user 表可能缺失的字段
-- ============================================

-- 注意：MySQL 8.0.19+ 支持 IF NOT EXISTS，旧版本可能需要手动处理错误
-- 如果字段已存在，会报错，可以忽略

-- 添加 student_id 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `student_id` VARCHAR(50) COMMENT '学号' AFTER `id`;

-- 添加 email 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;

-- 添加 phone 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;

-- 添加 mute_end_time 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `mute_end_time` DATETIME COMMENT '禁言结束时间' AFTER `status`;

-- 添加 mute_reason 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`;

-- 添加 post_count 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`;

-- 添加 comment_count 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`;

-- 添加 follower_count 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`;

-- 添加 following_count 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;

-- 添加 create_time 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间';

-- 添加 update_time 字段（如果不存在）
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- ============================================
-- 第三部分：添加必要的索引
-- ============================================

-- 为 user 表的 student_id 添加唯一索引（如果不存在）
CREATE UNIQUE INDEX IF NOT EXISTS `student_id` ON `user` (`student_id`);

-- 为 user 表的 student_id 添加普通索引（如果唯一索引已存在，这个会失败，可以忽略）
CREATE INDEX IF NOT EXISTS `idx_student_id` ON `user` (`student_id`);

-- ============================================
-- 验证修复结果
-- ============================================
-- 执行以下命令验证字段是否添加成功：

-- 检查 update_time 字段
-- SELECT TABLE_NAME, COLUMN_NAME 
-- FROM INFORMATION_SCHEMA.COLUMNS 
-- WHERE TABLE_SCHEMA = '2026_04_forum' 
--   AND COLUMN_NAME = 'update_time'
--   AND TABLE_NAME IN ('comment_like', 'group_activity_participant', 'message', 'post_favorite', 'post_like', 'user_follow');

-- 检查 user 表所有字段
-- DESC `user`;

-- ============================================
-- 注意事项
-- ============================================
-- 1. MySQL 8.0.19+ 支持 IF NOT EXISTS 语法
-- 2. 如果使用旧版本 MySQL，需要手动处理 "Duplicate column name" 错误
-- 3. 如果字段已存在，ALTER TABLE 会报错，这是正常的，可以忽略
-- 4. 建议在执行前备份数据库
