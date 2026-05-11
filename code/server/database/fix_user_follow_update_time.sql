-- 为 user_follow 表添加 update_time 字段
-- 如果字段已存在会报错，可以忽略

ALTER TABLE `user_follow` 
ADD COLUMN IF NOT EXISTS `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;

-- 如果上面的语句不支持 IF NOT EXISTS，可以使用下面的方式（先检查再添加）
-- 注意：MySQL 5.7 及以下版本不支持 IF NOT EXISTS，需要手动检查
