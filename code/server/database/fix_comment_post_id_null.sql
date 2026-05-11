-- 修复comment表的post_id字段，允许为NULL，以支持跳蚤市场等非帖子类型的评论
USE `2026_04_forum`;

-- 修改post_id字段，允许为NULL
ALTER TABLE `comment` MODIFY COLUMN `post_id` BIGINT NULL COMMENT '帖子ID（兼容旧接口，当relatedType为post时使用）';
