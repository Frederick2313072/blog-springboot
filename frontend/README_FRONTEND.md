# Kinfolk 博客前端

基于Next.js 14构建的现代化博客前端应用，使用TypeScript、Tailwind CSS和Shadcn UI组件。

## 功能特性

- 🎨 现代化设计，响应式布局
- 🌙 深色/浅色主题切换
- 📱 移动端优化
- 🔍 文章搜索和筛选
- 📝 文章发布和编辑
- 💬 评论系统
- 👤 用户认证和个人资料
- 🏷️ 分类和标签管理
- ⚡ 性能优化

## 技术栈

- **框架**: Next.js 14 (App Router)
- **语言**: TypeScript
- **样式**: Tailwind CSS
- **组件库**: Shadcn UI
- **状态管理**: React Context
- **HTTP客户端**: Axios
- **图标**: Lucide React
- **动画**: Framer Motion
- **主题**: next-themes
- **日期处理**: date-fns

## 快速开始

### 安装依赖

```bash
npm install
```

### 环境变量

创建 `.env.local` 文件：

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
NEXT_PUBLIC_APP_NAME=Kinfolk博客
NEXT_PUBLIC_APP_DESCRIPTION=现代化的博客平台，分享生活、艺术与文化
```

### 启动开发服务器

```bash
npm run dev
```

应用将在 http://localhost:3000 启动

### 构建生产版本

```bash
npm run build
npm start
```

## 项目结构

```
src/
├── app/                    # Next.js App Router页面
│   ├── articles/          # 文章相关页面
│   ├── auth/              # 认证页面
│   ├── categories/        # 分类页面
│   ├── tags/              # 标签页面
│   ├── profile/           # 用户资料页面
│   └── write/             # 文章编辑页面
├── components/            # React组件
│   ├── layout/           # 布局组件
│   ├── ui/               # Shadcn UI组件
│   └── ...               # 其他业务组件
├── contexts/             # React Context
├── lib/                  # 工具函数和配置
│   └── services/         # API服务层
├── types/                # TypeScript类型定义
└── styles/               # 全局样式
```

## 主要页面

- **首页** (`/`) - 网站首页，展示精选文章和统计信息
- **文章列表** (`/articles`) - 所有文章的列表页面，支持搜索和筛选
- **文章详情** (`/articles/[id]`) - 文章详细内容页面，包含评论功能
- **分类** (`/categories`) - 文章分类浏览页面
- **标签** (`/tags`) - 标签云和标签统计页面
- **用户资料** (`/profile`) - 用户个人资料和文章管理
- **写文章** (`/write`) - 文章创作和编辑页面
- **登录/注册** (`/auth/login`, `/auth/register`) - 用户认证页面

## 组件说明

### 布局组件
- `MainLayout` - 主要页面布局
- `Header` - 顶部导航栏
- `Footer` - 底部信息

### 业务组件
- `ArticleCard` - 文章卡片组件
- `ArticleInteractions` - 文章互动组件（点赞、收藏、分享）
- `CommentSection` - 评论区组件
- `SearchBar` - 搜索栏组件
- `Pagination` - 分页组件

### API集成

项目使用Axios进行API调用，相关服务位于 `src/lib/services/` 目录：

- `article.service.ts` - 文章相关API
- `auth.service.ts` - 认证相关API
- `category.service.ts` - 分类相关API

## 开发说明

1. 所有组件使用函数式组件和TypeScript
2. 优先使用Server Components，仅在需要客户端交互时使用 `"use client"`
3. 样式使用Tailwind CSS，组件基于Shadcn UI
4. 状态管理使用React Context和useState
5. 表单验证和错误处理待完善

## 后端集成

前端已准备好与Java Spring Boot后端集成，API接口地址可通过环境变量配置。主要API端点包括：

- `/api/articles` - 文章管理
- `/api/auth` - 用户认证
- `/api/categories` - 分类管理
- `/api/tags` - 标签管理
- `/api/comments` - 评论管理

## 部署

项目可部署到Vercel、Netlify等平台，确保正确配置环境变量。

