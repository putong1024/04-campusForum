-- 添加讨论贴板块
-- 讨论贴：功能与表白墙相同，支持匿名选择，但不强制匿名

INSERT INTO `forum_section` (`name`, `description`, `icon`, `type`, `is_anonymous`, `is_enabled`, `sort_order`, `post_count`, `create_time`, `update_time`)
VALUES ('讨论贴', '自由讨论，可选择匿名或实名', NULL, 2, 0, 1, 8, 0, NOW(), NOW());
