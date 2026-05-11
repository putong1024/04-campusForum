# 校园论坛后端服务

## 技术栈
- Spring Boot 3.2.0
- MyBatis-Plus 3.5.5
- MySQL 8.0+
- JWT认证
- Java 17

## 项目结构
```
server/
├── src/main/java/com/campus/forum/
│   ├── common/          # 通用类（Result、BaseEntity等）
│   ├── config/          # 配置类
│   ├── controller/      # 控制器层
│   ├── entity/          # 实体类
│   ├── interceptor/     # 拦截器
│   ├── mapper/          # Mapper接口
│   ├── service/         # 服务层
│   └── util/            # 工具类
├── src/main/resources/
│   └── application.yml  # 配置文件
└── database/            # 数据库脚本
```

## 数据库配置
1. 创建数据库：`2026_04_forum`
2. 执行 `database/schema.sql` 创建表结构
3. 执行 `database/init_data.sql` 初始化数据
4. 修改 `application.yml` 中的数据库连接信息

## 启动说明
1. 确保MySQL已启动
2. 修改 `application.yml` 中的数据库配置
3. 运行 `ForumApplication.java`
4. 服务启动在 `http://localhost:8080/api`

## API接口说明
- 管理员登录：POST `/api/admin/login`
- 用户登录：POST `/api/user/login`
- 用户注册：POST `/api/user/register`
- 其他接口需要携带Token：`Authorization: Bearer {token}`

## 默认管理员账号
- 用户名：admin
- 密码：admin123（需要修改）
