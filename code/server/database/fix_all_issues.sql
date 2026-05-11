-- 修复所有问题的SQL脚本
-- 执行前请先备份数据库！

-- 1. 修复post_like表：添加update_time字段
-- 如果字段已存在会报错，可以忽略
ALTER TABLE `post_like` 
ADD COLUMN `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' 
AFTER `create_time`;

-- 2. 修复post_favorite表：添加update_time字段
-- 如果字段已存在会报错，可以忽略
ALTER TABLE `post_favorite` 
ADD COLUMN `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间' 
AFTER `create_time`;

-- 注意：
-- 1. 如果字段已存在，执行会报错，可以忽略该错误
-- 2. 匿名帖子和匿名评论的user_id现在会在代码中自动记录，不需要手动更新历史数据
-- 3. 新的匿名帖子/评论会自动记录userId，旧的匿名帖子/评论如果user_id为NULL，发布者将无法管理
