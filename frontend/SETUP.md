# Kinfolk 博客前端 - 快速启动指南

## 🚀 项目概述

这是一个基于 Next.js 14 构建的现代化博客前端应用，具有以下特性：

- ✨ 现代化设计风格
- 🌙 深色/浅色主题切换
- 📱 完全响应式设计
- 🔍 实时搜索功能
- 💬 评论系统
- 👤 用户认证
- 🏷️ 分类和标签管理

## 📋 环境要求

- Node.js 18.17+ 
- npm 或 yarn 或 pnpm

## 🛠️ 安装和启动

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

项目将在 http://localhost:3000 启动

### 3. 构建生产版本

```bash
npm run build
npm start
```

## 🔧 配置说明

### 后端API地址配置

在 `src/lib/api.ts` 中修改API基础地址：

```typescript
const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';
```

默认连接到 `http://localhost:8080`，请确保您的Spring Boot后端在此地址运行。

### 环境变量 (可选)

创建 `.env.local` 文件：

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
NEXT_PUBLIC_APP_NAME=Kinfolk博客
```

## 📁 项目结构

```
src/
├── app/                    # Next.js App Router 页面
│   ├── articles/          # 文章相关页面
│   ├── auth/              # 登录/注册页面
│   ├── categories/        # 分类页面
│   ├── profile/           # 用户资料
│   └── ...
├── components/            # React 组件
│   ├── layout/           # 布局组件
│   ├── ui/               # Shadcn UI 组件
│   └── ...
├── lib/                  # 工具函数
│   └── services/         # API 服务
├── types/                # TypeScript 类型
└── contexts/             # React Context
```

## 🔗 与后端集成

前端已准备好与您的Spring Boot后端集成：

1. **API服务层** - 位于 `src/lib/services/`
2. **类型定义** - 位于 `src/types/index.ts`
3. **认证处理** - JWT token 自动管理
4. **错误处理** - 统一的错误处理机制

### 主要API端点

- `GET /api/articles` - 获取文章列表
- `GET /api/articles/{id}` - 获取文章详情
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/categories` - 获取分类列表

## 🎨 主要功能页面

- **首页** (/) - 精选文章和网站统计
- **文章列表** (/articles) - 带搜索和筛选的文章浏览
- **文章详情** (/articles/[id]) - 完整文章内容和评论
- **分类浏览** (/categories) - 按分类浏览内容
- **用户资料** (/profile) - 个人信息和文章管理
- **写文章** (/write) - 文章创作界面
- **登录/注册** (/auth/login, /auth/register) - 用户认证

## 🔍 开发说明

### 组件使用规范

1. **Server Components** - 默认使用，无需客户端交互
2. **Client Components** - 需要交互时添加 `"use client"`
3. **样式** - 使用 Tailwind CSS 类名
4. **图标** - 使用 Lucide React

### 数据获取

目前使用模拟数据，您可以：

1. 在 `src/lib/services/` 中取消注释真实API调用
2. 替换模拟数据为真实API响应
3. 添加加载状态和错误处理

## 🐛 故障排除

### 图片加载问题

如果遇到图片加载问题，检查 `next.config.ts` 中的 `images.remotePatterns` 配置。

### API连接问题

1. 确保后端服务运行在 http://localhost:8080
2. 检查控制台网络请求
3. 验证API端点和数据格式

### 依赖问题

```bash
# 清除依赖并重新安装
rm -rf node_modules package-lock.json
npm install
```

## 📞 联系支持

如有问题，请检查：
1. 控制台错误信息
2. 网络请求状态
3. 后端服务运行状态

项目已准备就绪，可以开始开发和集成！

