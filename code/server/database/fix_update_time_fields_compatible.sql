-- ============================================
-- 修复所有缺少 update_time 字段的表（兼容旧版 MySQL）
-- ============================================
-- 解决错误：java.sql.SQLSyntaxErrorException: Unknown column 'update_time' in 'field list'
-- 
-- 说明：以下表继承了 BaseEntity，但数据库表中缺少 update_time 字段
-- 此版本兼容 MySQL 5.7+（不使用 IF NOT EXISTS）
-- ============================================

USE `2026_04_forum`;

-- 注意：如果字段已存在会报错 "Duplicate column name 'update_time'"，这是正常的，可以忽略

-- 1. 修复 comment_like 表
ALTER TABLE `comment_like` 
ADD COLUMN `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 2. 修复 group_activity_participant 表
ALTER TABLE `group_activity_participant` 
ADD COLUMN `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 3. 修复 message 表
ALTER TABLE `message` 
ADD COLUMN `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 4. 修复 post_favorite 表
ALTER TABLE `post_favorite` 
ADD COLUMN `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 5. 修复 post_like 表
ALTER TABLE `post_like` 
ADD COLUMN `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 6. 修复 user_follow 表
ALTER TABLE `user_follow` 
ADD COLUMN `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- ============================================
-- 验证修复结果
-- ============================================
-- 执行以下命令验证字段是否添加成功：
-- DESC comment_like;
-- DESC group_activity_participant;
-- DESC message;
-- DESC post_favorite;
-- DESC post_like;
-- DESC user_follow;
