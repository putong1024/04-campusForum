-- 为errand表添加images字段，支持图片和视频上传
USE `2026_04_forum`;

-- 添加images字段
ALTER TABLE `errand` ADD COLUMN `images` TEXT COMMENT '图片/视频URL列表（JSON格式）' AFTER `contact`;
