# 一键修复user表所有字段

## 当前问题
user表缺少多个字段：email, phone, student_id 等

## 立即执行（复制粘贴即可）

在MySQL中执行以下SQL：

```sql
USE `2026_04_forum`;

-- 添加所有缺失的字段（如果字段已存在会报错，可以忽略）
ALTER TABLE `user` ADD COLUMN `student_id` VARCHAR(50) UNIQUE COMMENT '学号' AFTER `id`;
ALTER TABLE `user` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;
ALTER TABLE `user` ADD COLUMN `phone` VARCHAR(20) COMMENT '手机号' AFTER `email`;
ALTER TABLE `user` ADD COLUMN `mute_end_time` DATETIME COMMENT '禁言结束时间' AFTER `status`;
ALTER TABLE `user` ADD COLUMN `mute_reason` VARCHAR(500) COMMENT '禁言原因' AFTER `mute_end_time`;
ALTER TABLE `user` ADD COLUMN `post_count` INT DEFAULT 0 COMMENT '发帖数量' AFTER `mute_reason`;
ALTER TABLE `user` ADD COLUMN `comment_count` INT DEFAULT 0 COMMENT '评论数量' AFTER `post_count`;
ALTER TABLE `user` ADD COLUMN `follower_count` INT DEFAULT 0 COMMENT '粉丝数量' AFTER `comment_count`;
ALTER TABLE `user` ADD COLUMN `following_count` INT DEFAULT 0 COMMENT '关注数量' AFTER `follower_count`;

-- 验证
DESC `user`;
```

## 或者执行脚本

```sql
USE `2026_04_forum`;
SOURCE server/database/quick_add_all_fields.sql;
```

## 验证修复

执行后，应该看到user表有18个字段：
- id
- student_id ✅
- username
- password
- nickname
- avatar
- signature
- email ✅
- phone ✅
- status
- mute_end_time ✅
- mute_reason ✅
- post_count ✅
- comment_count ✅
- follower_count ✅
- following_count ✅
- create_time
- update_time

## 修复后

1. 重启后端服务
2. 测试用户登录功能

## 注意事项

- 如果字段已存在，会报错 `Duplicate column name`，这是正常的，可以忽略
- 建议一次性执行所有ALTER语句，确保所有字段都存在
