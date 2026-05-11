# 校园论坛前端

## 技术栈
- Vue 3.4.0
- Vue Router 4.2.5
- Pinia 2.1.7
- Element Plus 2.4.4
- Axios 1.6.2
- Vite 5.0.11

## 项目结构
```
front/
├── src/
│   ├── api/           # API接口
│   ├── components/    # 组件
│   ├── layouts/       # 布局组件
│   ├── router/        # 路由配置
│   ├── store/         # 状态管理
│   ├── utils/         # 工具函数
│   └── views/         # 页面组件
│       ├── admin/     # 管理端页面
│       └── user/      # 学生端页面
├── index.html
├── package.json
└── vite.config.js
```

## 安装依赖
```bash
npm install
```

## 开发运行
```bash
npm run dev
```

## 构建生产
```bash
npm run build
```

## 功能说明
- 学生端：登录、注册、首页、板块浏览、发帖、评论等
- 管理端：用户管理、板块管理、帖子审核、评论管理等
