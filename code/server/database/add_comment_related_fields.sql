-- 为comment表添加relatedId和relatedType字段，支持通用评论功能
USE `2026_04_forum`;

-- 添加relatedId字段
ALTER TABLE `comment` ADD COLUMN `related_id` BIGINT COMMENT '关联ID（帖子ID、跳蚤市场ID等）' AFTER `post_id`;

-- 添加relatedType字段
ALTER TABLE `comment` ADD COLUMN `related_type` VARCHAR(50) COMMENT '关联类型：post、flea_market等' AFTER `related_id`;

-- 为旧数据设置默认值（将postId复制到relatedId，relatedType设置为post）
UPDATE `comment` SET `related_id` = `post_id`, `related_type` = 'post' WHERE `related_id` IS NULL;
