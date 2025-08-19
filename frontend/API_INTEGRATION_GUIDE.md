# 前端与后端API集成指南

## 📋 概述

本指南详细说明如何将前端应用与Spring Boot后端API进行集成，从模拟数据切换到真实API调用。

## 🔧 当前架构

### API服务层结构
```
src/lib/
├── api.ts                   # Axios配置和拦截器
└── services/
    ├── article.service.ts   # 文章相关API
    ├── auth.service.ts      # 认证相关API
    └── category.service.ts  # 分类相关API
```

### 已配置的功能
- ✅ Axios HTTP客户端
- ✅ JWT token自动管理
- ✅ 请求/响应拦截器
- ✅ 错误处理机制
- ✅ TypeScript类型定义

## 🚀 集成步骤

### 1. 环境配置

#### 创建环境变量文件
在 `frontend/.env.local` 中设置API地址：

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
NEXT_PUBLIC_APP_NAME=Kinfolk博客
```

#### 验证API配置
当前配置在 `src/lib/api.ts`：
```typescript
const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';
```

### 2. 后端API端点映射

#### 文章相关API
| 前端服务方法 | HTTP方法 | 后端端点 | 描述 |
|-------------|----------|----------|------|
| `getArticles()` | GET | `/api/articles` | 获取文章列表 |
| `getArticleById(id)` | GET | `/api/articles/{id}` | 获取文章详情 |
| `getPopularArticles()` | GET | `/api/articles/popular` | 热门文章 |
| `createArticle()` | POST | `/api/articles` | 创建文章 |
| `updateArticle()` | PUT | `/api/articles/{id}` | 更新文章 |
| `deleteArticle()` | DELETE | `/api/articles/{id}` | 删除文章 |

#### 认证相关API
| 前端服务方法 | HTTP方法 | 后端端点 | 描述 |
|-------------|----------|----------|------|
| `login()` | POST | `/api/auth/login` | 用户登录 |
| `register()` | POST | `/api/auth/register` | 用户注册 |
| `getCurrentUser()` | GET | `/api/auth/me` | 获取当前用户 |
| `logout()` | POST | `/api/auth/logout` | 用户登出 |

#### 分类相关API
| 前端服务方法 | HTTP方法 | 后端端点 | 描述 |
|-------------|----------|----------|------|
| `getCategories()` | GET | `/api/categories` | 获取分类列表 |
| `getCategoryById()` | GET | `/api/categories/{id}` | 获取分类详情 |

### 3. 数据格式对照

#### API响应格式
后端统一响应格式（基于 `ApiResponse.java`）：
```typescript
interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}
```

#### 分页响应格式
```typescript
interface PageResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}
```

### 4. 从模拟数据切换到真实API

#### 当前状态
所有页面组件都使用硬编码的模拟数据：
```typescript
const mockArticles = [
  { id: 1, title: "...", ... },
  // ...更多模拟数据
];
```

#### 切换步骤

##### Step 1: 修改页面组件使用API
将静态数据替换为API调用：

```typescript
// 之前 - 使用模拟数据
const mockArticles = [...];

// 之后 - 使用API
import { articleService } from "@/lib/services/article.service";
import { useState, useEffect } from "react";

const [articles, setArticles] = useState<Article[]>([]);
const [loading, setLoading] = useState(true);

useEffect(() => {
  const fetchArticles = async () => {
    try {
      const response = await articleService.getLatestArticles(6);
      if (response.success) {
        setArticles(response.data);
      }
    } catch (error) {
      console.error("获取文章失败:", error);
    } finally {
      setLoading(false);
    }
  };

  fetchArticles();
}, []);
```

##### Step 2: 添加加载状态
```typescript
if (loading) {
  return <div>加载中...</div>;
}

if (articles.length === 0) {
  return <div>暂无文章</div>;
}
```

### 5. 具体页面集成示例

#### 首页 (src/app/page.tsx)
需要调用的API：
- `articleService.getLatestArticles()` - 获取最新文章
- `categoryService.getCategories()` - 获取分类列表

#### 文章列表页 (src/app/articles/page.tsx)
需要调用的API：
- `articleService.getArticles()` - 分页获取文章
- 支持搜索、筛选参数

#### 文章详情页 (src/app/articles/[id]/page.tsx)
需要调用的API：
- `articleService.getArticleById(id)` - 获取文章详情
- 评论相关API（需要后端实现）

#### 认证页面
- `/auth/login` - 调用 `authService.login()`
- `/auth/register` - 调用 `authService.register()`

### 6. 错误处理

#### API错误处理
```typescript
try {
  const response = await articleService.getArticles();
  if (response.success) {
    setArticles(response.data.content);
  } else {
    throw new Error(response.message);
  }
} catch (error) {
  console.error("API调用失败:", error);
  // 显示错误提示
  setError("获取数据失败，请稍后重试");
}
```

#### 全局错误处理
已在 `src/lib/api.ts` 中配置：
- 401错误自动跳转登录页
- Token过期自动清除

### 7. 认证流程集成

#### JWT Token管理
```typescript
// 登录成功后
const loginResponse = await authService.login(credentials);
if (loginResponse.success) {
  localStorage.setItem('token', loginResponse.data.token);
  // Token会自动添加到后续请求中
}
```

#### 用户状态管理
使用 `AuthContext` 管理用户状态：
```typescript
const { user, login, logout, isAuthenticated } = useAuth();
```

### 8. 测试API集成

#### 本地测试步骤

1. **启动后端服务**
   ```bash
   cd myblog
   mvn spring-boot:run
   ```
   确保后端运行在 `http://localhost:8080`

2. **启动前端开发服务器**
   ```bash
   cd frontend
   npm run dev
   ```

3. **检查API连接**
   - 打开浏览器开发者工具
   - 查看Network选项卡
   - 验证API请求是否正确发送

#### 测试清单
- [ ] 首页加载文章列表
- [ ] 文章详情页显示内容
- [ ] 用户登录/注册功能
- [ ] 搜索和筛选功能
- [ ] 分页功能
- [ ] 错误处理机制

### 9. 性能优化

#### 数据缓存
考虑使用 React Query 或 SWR：
```bash
npm install @tanstack/react-query
```

#### 懒加载
对于大型列表使用虚拟滚动：
```bash
npm install react-window
```

### 10. 部署配置

#### 生产环境变量
```env
NEXT_PUBLIC_API_URL=https://your-api-domain.com
```

#### Docker配置
如果使用Docker，确保前后端网络连接正确。

## 🔍 故障排除

### 常见问题

1. **CORS错误**
   - 确保后端配置了正确的CORS策略
   - 检查 `WebConfig.java` 中的CORS配置

2. **404错误**
   - 验证API端点路径是否正确
   - 检查后端控制器映射路径

3. **401认证错误**
   - 检查JWT token是否正确传递
   - 验证token是否过期

4. **网络连接问题**
   - 确认后端服务运行状态
   - 检查防火墙设置

### 调试技巧
```typescript
// 添加请求日志
api.interceptors.request.use(request => {
  console.log('API请求:', request.url, request.data);
  return request;
});

// 添加响应日志
api.interceptors.response.use(response => {
  console.log('API响应:', response.data);
  return response;
});
```

## 📞 下一步

1. 确保后端API正常运行
2. 逐个页面替换模拟数据
3. 测试所有功能
4. 添加错误处理和加载状态
5. 性能优化和用户体验提升

API集成框架已就绪，您可以开始逐步替换模拟数据！
