-- 立即修复email字段
-- 执行此脚本修复user表的email字段

USE `2026_04_forum`;

-- 添加email字段
ALTER TABLE `user` 
ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;

-- 验证
DESC `user`;
