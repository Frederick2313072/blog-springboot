# 🚀 快速开始 - API集成

## 📋 集成方案概述

我已经为您准备了完整的API集成解决方案，支持模拟数据和真实API之间的无缝切换。

## 🎯 三种使用模式

### 1. 模拟数据模式 (推荐开发初期)
- ✅ 无需后端连接
- ✅ 即开即用
- ✅ 完整的UI功能演示

### 2. 真实API模式
- 🔗 连接Spring Boot后端
- 📡 真实数据交互
- 🔄 完整CRUD操作

### 3. 混合模式
- 🎛️ 部分功能使用API
- 🔧 逐步迁移到真实数据

## ⚡ 快速开始

### Step 1: 创建环境配置
```bash
cd frontend
cp ENV_EXAMPLE.md .env.local
```

在 `.env.local` 中设置：
```env
# 模拟数据模式（开发初期）
NEXT_PUBLIC_ENABLE_MOCK_DATA=true
NEXT_PUBLIC_API_URL=http://localhost:8080

# 或者真实API模式（后端就绪后）
NEXT_PUBLIC_ENABLE_MOCK_DATA=false
NEXT_PUBLIC_API_URL=http://localhost:8080
```

### Step 2: 启动应用
```bash
npm run dev
```

### Step 3: 测试API连接
访问：http://localhost:3000/api-test

## 🔧 文件结构

```
frontend/src/
├── lib/
│   ├── config.ts              # 应用配置
│   ├── data-service.ts        # 数据服务包装器
│   ├── api.ts                 # Axios配置
│   └── services/              # API服务层
├── app/
│   ├── api-test/             # API测试页面
│   └── page-with-api.tsx.example # 集成示例
└── ...
```

## 📖 使用示例

### 在组件中使用数据服务

```typescript
import { dataService } from "@/lib/data-service";
import { useState, useEffect } from "react";

export default function MyComponent() {
  const [articles, setArticles] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        // 自动根据配置选择模拟数据或真实API
        const response = await dataService.articles.getLatest(10);
        if (response.success) {
          setArticles(response.data);
        }
      } catch (error) {
        console.error("获取数据失败:", error);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  // ... 渲染逻辑
}
```

## 🎛️ 模式切换

### 从模拟数据切换到真实API

1. **确保后端运行**
   ```bash
   cd myblog
   mvn spring-boot:run
   ```

2. **修改环境变量**
   ```env
   NEXT_PUBLIC_ENABLE_MOCK_DATA=false
   ```

3. **重启前端**
   ```bash
   npm run dev
   ```

4. **测试连接**
   访问：http://localhost:3000/api-test

## 📄 关键文件说明

### `src/lib/data-service.ts`
- 🔄 统一的数据访问接口
- 🎛️ 自动模式切换
- 📊 模拟数据定义
- ⚡ 网络延迟模拟

### `src/lib/config.ts`
- ⚙️ 应用配置中心
- 🔧 功能开关管理
- 🌍 环境变量读取

### `src/app/api-test/page.tsx`
- 🧪 API连接测试
- 📊 测试结果展示
- 🔍 调试信息显示

## 🐛 故障排除

### 模拟数据模式问题
- 确认 `NEXT_PUBLIC_ENABLE_MOCK_DATA=true`
- 重启开发服务器

### 真实API模式问题
- 检查后端服务状态 (http://localhost:8080)
- 查看浏览器控制台网络请求
- 使用API测试页面诊断

### 环境变量不生效
```bash
# 删除缓存并重启
rm -rf .next
npm run dev
```

## 📚 完整文档

- `API_INTEGRATION_GUIDE.md` - 详细集成指南
- `page-with-api.tsx.example` - 完整页面示例
- `SETUP.md` - 项目设置说明

## 🎯 推荐开发流程

1. **阶段1: 前端开发** (模拟数据模式)
   - 设置 `NEXT_PUBLIC_ENABLE_MOCK_DATA=true`
   - 完成UI开发和交互逻辑

2. **阶段2: API集成** (混合模式)
   - 后端API准备就绪
   - 逐步切换到真实API

3. **阶段3: 全面集成** (真实API模式)
   - 设置 `NEXT_PUBLIC_ENABLE_MOCK_DATA=false`
   - 全量测试和优化

## 💡 提示

- 开发时可以随时在两种模式间切换
- 模拟数据帮助前端独立开发
- API测试页面协助问题诊断
- 所有配置都通过环境变量管理

立即开始您的API集成之旅！🚀
