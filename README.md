# 💬 校园论坛社区 (04-campusForum)

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.x-brightgreen)
![WeChat](https://img.shields.io/badge/WeChat%20Mini%20Program-2.x-07C160)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

一个基于微信小程序的校园论坛社区，支持发帖、评论、私聊、搜索等功能。

## ✨ 功能特性

- 📝 **发帖功能** - 支持富文本发帖、图片上传
- 💬 **评论互动** - 帖子评论、回复、点赞
- 🔍 **全局搜索** - 帖子搜索、用户搜索
- 📧 **私聊功能** - 用户间一对一私信沟通
- 👤 **用户系统** - 注册、登录、个人资料管理
- 🏷️ **分类浏览** - 按版块分类浏览帖子
- 🔔 **消息通知** - 评论/回复/私信通知

## 🛠️ 技术栈

### 后端
- **框架**: Spring Boot 2.x
- **持久层**: MyBatis / MyBatis-Plus
- **数据库**: MySQL 8.0
- **安全**: JWT Token 认证
- **文件存储**: 本地存储

### 前端
- **平台**: 微信小程序
- **UI 框架**: WeUI / Vant Weapp
- **开发工具**: 微信开发者工具

## 🚀 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- 微信开发者工具

### 后端启动

```bash
cd code/server
# 导入数据库
# 修改 application.yml 中的数据库配置
mvn spring-boot:run
```

### 前端启动

```bash
# 使用微信开发者工具打开 code/front 目录
# 修改 utils/config.js 中的 API 地址
# 编译预览
```

## 📁 项目结构

```
├── code/
│   ├── server/           # Spring Boot 后端
│   └── front/            # 微信小程序前端
├── doc/                  # 项目文档
├── README.md
└── 项目启动指南.md
```

## 📄 License

MIT License
