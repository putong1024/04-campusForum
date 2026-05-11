# 立即修复user表所有字段

## 当前错误
- `Unknown column 'email' in 'field list'` ✅ 已修复
- `Unknown column 'phone' in 'field list'` ⚠️ 当前问题

## 问题分析

user表缺少多个字段，需要一次性添加所有缺失的字段。

## 立即执行修复（推荐）

执行以下SQL，一次性修复user表的所有字段：

```sql
USE `2026_04_forum`;

-- 添加所有缺失的字段
ALTER TABLE `user` ADD COLUMN `student_id` VARCHAR(50) UNIQUE COMMENT '学号' AFTER `id`;
ALTER TABLE `user` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;
ALTER TABLE `user` ADD COLUMN `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;
ALTER TABLE `user` ADD COLUMN `mute_end_time` DATETIME COMMENT '禁言结束时间' AFTER `status`;
ALTER TABLE `user` ADD COLUMN `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`;
ALTER TABLE `user` ADD COLUMN `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`;
ALTER TABLE `user` ADD COLUMN `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`;
ALTER TABLE `user` ADD COLUMN `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`;
ALTER TABLE `user` ADD COLUMN `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;
```

**或者执行修复脚本**：

```sql
USE `2026_04_forum`;
SOURCE server/database/fix_user_all_fields.sql;
```

## 验证修复

```sql
-- 检查user表结构
DESC `user`;

-- 应该看到所有18个字段：
-- id, student_id, username, password, nickname, avatar, signature,
-- email, phone, status, mute_end_time, mute_reason, post_count,
-- comment_count, follower_count, following_count, create_time, update_time
```

## 修复后

1. **重启后端服务**
2. **测试用户登录功能**
3. **如果还有其他表的字段错误，执行系统性修复**

## 如果还有其他字段错误

如果修复后还有其他表的字段错误，执行：

```sql
SOURCE server/database/systematic_fix.sql;
```

这会修复所有18张表的字段。

## 注意事项

- 如果字段已存在，ALTER语句会报错 `Duplicate column name`，这是正常的，可以忽略
- 建议一次性执行所有ALTER语句，确保所有字段都存在
- 修复后记得重启后端服务
