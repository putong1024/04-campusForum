-- 重新创建所有表的脚本
-- 警告：此脚本会删除所有现有数据！
-- 仅在开发环境使用，生产环境请谨慎！

USE `2026_04_forum`;

-- 删除所有表（按依赖关系顺序）
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `system_statistics`;
DROP TABLE IF EXISTS `message`;
DROP TABLE IF EXISTS `campus_notice`;
DROP TABLE IF EXISTS `study_service`;
DROP TABLE IF EXISTS `group_activity_participant`;
DROP TABLE IF EXISTS `group_activity`;
DROP TABLE IF EXISTS `errand`;
DROP TABLE IF EXISTS `flea_market`;
DROP TABLE IF EXISTS `lost_found`;
DROP TABLE IF EXISTS `comment_like`;
DROP TABLE IF EXISTS `comment`;
DROP TABLE IF EXISTS `post_favorite`;
DROP TABLE IF EXISTS `post_like`;
DROP TABLE IF EXISTS `post`;
DROP TABLE IF EXISTS `forum_section`;
DROP TABLE IF EXISTS `user_follow`;
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS `admin`;

SET FOREIGN_KEY_CHECKS = 1;

-- 重新执行schema.sql创建所有表
-- 注意：在MySQL命令行中执行时，使用 SOURCE 命令
-- SOURCE server/database/schema.sql;

-- 或者直接在这里包含schema.sql的内容
-- （由于schema.sql内容较长，建议使用SOURCE命令）
