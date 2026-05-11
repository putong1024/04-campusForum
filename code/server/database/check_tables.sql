-- 数据库表检查脚本
-- 用于检查所有表是否正确创建

-- 检查所有表是否存在
SELECT TABLE_NAME 
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = '2026_04_forum'
ORDER BY TABLE_NAME;

-- 检查关键表的字段
DESC errand;
DESC group_activity;
DESC lost_found;
DESC flea_market;
DESC post;
DESC comment;
DESC user;
DESC forum_section;

-- 如果表不存在或字段缺失，请执行 schema.sql 重新创建
