# 立即修复email字段

## 当前错误
`Unknown column 'email' in 'field list'`

## 最快修复（1条SQL）

在MySQL中执行：

```sql
USE `2026_04_forum`;
ALTER TABLE `user` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `signature`;
```

## 完整修复（推荐）

如果user表还缺少其他字段，执行完整修复：

```sql
USE `2026_04_forum`;
SOURCE server/database/fix_all_user_fields.sql;
```

这个脚本会：
- ✅ 添加email字段
- ✅ 添加其他可能缺失的字段（student_id, phone, mute_end_time等）
- ✅ 添加必要的索引

## 验证修复

```sql
-- 检查user表结构
DESC `user`;

-- 应该看到email字段在第8个位置（在signature之后）
```

## 修复后

1. **重启后端服务**
2. **测试用户登录功能**

## 如果还有其他字段错误

如果修复后还有其他字段错误（如phone, student_id等），执行：

```sql
SOURCE server/database/fix_all_user_fields.sql;
```

或者执行系统性修复所有表：

```sql
SOURCE server/database/systematic_fix.sql;
```

## 注意事项

- 如果字段已存在，ALTER语句会报错 `Duplicate column name`，这是正常的，可以忽略
- 建议执行完整修复，避免后续出现类似错误
