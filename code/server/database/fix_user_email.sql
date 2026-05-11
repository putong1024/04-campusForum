-- 快速修复user表的email字段
-- 如果遇到email字段缺失错误，执行此脚本

USE `2026_04_forum`;

-- 添加email字段（如果已存在会报错，可以忽略）
ALTER TABLE `user` 
ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;

-- 验证
DESC `user`;
