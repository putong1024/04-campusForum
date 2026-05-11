-- 实体类与数据库表字段对比检查
-- 检查所有表的字段是否与实体类定义一致

USE `2026_04_forum`;

-- ============================================
-- 1. user表字段检查
-- ============================================
SELECT '=== user表字段检查 ===' AS '检查项';
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = '2026_04_forum' 
  AND TABLE_NAME = 'user'
ORDER BY ORDINAL_POSITION;

-- 应该包含的字段（根据User.java）：
-- id, student_id, username, password, nickname, avatar, signature,
-- email, phone, status, mute_end_time, mute_reason, post_count,
-- comment_count, follower_count, following_count, create_time, update_time

-- ============================================
-- 2. admin表字段检查
-- ============================================
SELECT '=== admin表字段检查 ===' AS '检查项';
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = '2026_04_forum' 
  AND TABLE_NAME = 'admin'
ORDER BY ORDINAL_POSITION;

-- ============================================
-- 3. post表字段检查
-- ============================================
SELECT '=== post表字段检查 ===' AS '检查项';
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = '2026_04_forum' 
  AND TABLE_NAME = 'post'
ORDER BY ORDINAL_POSITION;

-- ============================================
-- 4. comment表字段检查
-- ============================================
SELECT '=== comment表字段检查 ===' AS '检查项';
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = '2026_04_forum' 
  AND TABLE_NAME = 'comment'
ORDER BY ORDINAL_POSITION;

-- ============================================
-- 5. 所有表字段统计
-- ============================================
SELECT '=== 所有表字段统计 ===' AS '检查项';
SELECT 
    TABLE_NAME AS '表名',
    COUNT(*) AS '字段数量',
    GROUP_CONCAT(COLUMN_NAME ORDER BY ORDINAL_POSITION SEPARATOR ', ') AS '字段列表'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = '2026_04_forum'
GROUP BY TABLE_NAME
ORDER BY TABLE_NAME;
