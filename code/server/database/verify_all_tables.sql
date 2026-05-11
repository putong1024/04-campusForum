-- 验证所有表的字段完整性
-- 检查所有表是否存在，字段是否完整

USE `2026_04_forum`;

-- 1. 检查表数量
SELECT '=== 检查表数量 ===' AS '检查项';
SELECT COUNT(*) AS '表数量（应该为18）' 
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = '2026_04_forum';

-- 2. 列出所有表
SELECT '=== 所有表列表 ===' AS '检查项';
SHOW TABLES;

-- 3. 检查user表字段
SELECT '=== user表字段 ===' AS '检查项';
DESC `user`;

-- 4. 检查user表是否包含所有必需字段
SELECT '=== user表字段检查 ===' AS '检查项';
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = '2026_04_forum' 
  AND TABLE_NAME = 'user'
ORDER BY ORDINAL_POSITION;

-- 5. 检查关键表
SELECT '=== admin表字段 ===' AS '检查项';
DESC `admin`;

SELECT '=== post表字段 ===' AS '检查项';
DESC `post`;

SELECT '=== comment表字段 ===' AS '检查项';
DESC `comment`;

-- 6. 检查所有表的字段数量
SELECT '=== 各表字段数量 ===' AS '检查项';
SELECT 
    TABLE_NAME AS '表名',
    COUNT(*) AS '字段数量'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = '2026_04_forum'
GROUP BY TABLE_NAME
ORDER BY TABLE_NAME;
