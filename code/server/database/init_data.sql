-- 初始化数据

-- 插入默认管理员账号（密码：admin123，实际使用时需要加密）
-- 注意：实际部署时需要修改密码
INSERT INTO `admin` (`username`, `password`, `real_name`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8p6wPa', '系统管理员', 1);

-- 插入默认板块
INSERT INTO `forum_section` (`name`, `description`, `type`, `is_anonymous`, `is_enabled`, `sort_order`) VALUES
('表白墙', '匿名表白，传递心意', 2, 1, 1, 1),
('跳蚤市场', '二手物品交易', 1, 0, 1, 2),
('跑腿', '跑腿需求与服务', 1, 0, 1, 3),
('组局', '拼车、游戏、外出组局', 1, 0, 1, 4),
('学习服务', '资料分享、答疑、经验交流', 1, 0, 1, 5),
('校园公告', '校历、校车时间、校园地图', 1, 0, 1, 6),
('失物招领', '失物与招领信息', 1, 0, 1, 7);
