-- ============================================
-- 修复 message 表缺少 update_time 字段的问题
-- ============================================
-- 解决错误：Unknown column 'update_time' in 'field list'
-- ============================================

USE `2026_04_forum`;

-- 检查并添加 update_time 字段
-- 注意：如果字段已存在会报错 "Duplicate column name 'update_time'"，可以忽略

ALTER TABLE `message` 
ADD COLUMN `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' AFTER `create_time`;

-- 验证修复结果
-- DESC `message`;
