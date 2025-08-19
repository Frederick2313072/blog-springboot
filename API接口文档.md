# 博客系统后端API接口文档

## 📋 目录

- [1. 用户认证模块](#1-用户认证模块)
- [2. 用户资料管理模块](#2-用户资料管理模块)
- [3. 文章管理模块](#3-文章管理模块)
- [4. 文章互动模块](#4-文章互动模块)
- [5. 分类管理模块](#5-分类管理模块)
- [6. 标签管理模块](#6-标签管理模块)
- [7. 评论系统模块](#7-评论系统模块)
- [8. 文件管理模块](#8-文件管理模块)
- [9. 文章搜索模块](#9-文章搜索模块)
- [10. 异步任务模块](#10-异步任务模块)
- [11. WebSocket实时通讯模块](#11-websocket实时通讯模块)
- [12. 通用响应格式](#12-通用响应格式)

---

## 1. 用户认证模块

**路由前缀**: `/api/auth`

### 1.1 用户注册

```http
POST /api/auth/register
```

**请求体**:
```json
{
  "username": "string",     // 用户名
  "password": "string",     // 密码
  "email": "string",        // 邮箱
  "nickname": "string"      // 昵称（可选）
}
```

**响应**:
```json
{
  "success": true,
  "message": "注册成功",
  "data": null
}
```

### 1.2 用户登录

```http
POST /api/auth/login
```

**请求体**:
```json
{
  "username": "string",     // 用户名
  "password": "string"      // 密码
}
```

**响应**:
```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "token": "string",      // JWT令牌
    "userId": 1,            // 用户ID
    "username": "string",   // 用户名
    "nickname": "string",   // 昵称
    "email": "string",      // 邮箱
    "role": "string"        // 角色
  }
}
```

---

## 2. 用户资料管理模块

**路由前缀**: `/api/profile`

**认证要求**: 需要JWT令牌

### 2.1 获取当前用户资料

```http
GET /api/profile/me
Authorization: Bearer <token>
```

### 2.2 获取用户公开资料

```http
GET /api/profile/user/{userId}
```

### 2.3 更新个人资料

```http
PUT /api/profile/me
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "nickname": "string",
  "gender": "MALE|FEMALE|OTHER",
  "birthday": "2000-01-01",
  "phone": "string",
  "bio": "string",
  "location": "string",
  "website": "string",
  "socialLinks": {
    "github": "string",
    "weibo": "string"
  },
  "privacySettings": {
    "showEmail": false,
    "showPhone": false
  }
}
```

### 2.4 修改密码

```http
POST /api/profile/change-password
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "currentPassword": "string",
  "newPassword": "string",
  "confirmPassword": "string"
}
```

### 2.5 获取用户统计信息

```http
GET /api/profile/stats
Authorization: Bearer <token>
```

### 2.6 获取公开统计信息

```http
GET /api/profile/user/{userId}/stats
```

### 2.7 获取资料变更历史

```http
GET /api/profile/history?limit=20
Authorization: Bearer <token>
```

### 2.8 获取登录历史

```http
GET /api/profile/login-history?limit=20
Authorization: Bearer <token>
```

### 2.9 验证邮箱

```http
POST /api/profile/verify-email
Authorization: Bearer <token>
```

### 2.10 验证手机号

```http
POST /api/profile/verify-phone
Authorization: Bearer <token>
```

### 2.11 上传头像

```http
POST /api/profile/avatar
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

**请求体**:
- `avatar`: 文件（支持JPG、PNG、GIF、WebP，最大5MB）

### 2.12 删除头像

```http
DELETE /api/profile/avatar
Authorization: Bearer <token>
```

### 2.13 获取资料完成度分析

```http
GET /api/profile/completion-analysis
Authorization: Bearer <token>
```

---

## 3. 文章管理模块

**路由前缀**: `/api/articles`

### 3.1 获取所有文章

```http
GET /api/articles
```

### 3.2 分页查询文章

```http
GET /api/articles/page?page=1&size=10&keyword=spring&categoryId=1&authorId=1&status=PUBLISHED&orderBy=createTime&orderDirection=DESC
```

**查询参数**:
- `page`: 页码（默认1）
- `size`: 每页大小（默认10）
- `keyword`: 搜索关键词
- `categoryId`: 分类ID
- `authorId`: 作者ID
- `status`: 文章状态
- `orderBy`: 排序字段
- `orderDirection`: 排序方向

### 3.3 根据ID获取文章

```http
GET /api/articles/{id}
```

### 3.4 获取文章详情

```http
GET /api/articles/{id}/detail
```

### 3.5 创建文章

```http
POST /api/articles
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "title": "string",
  "summary": "string",
  "content": "string",
  "coverImage": "string",
  "authorId": 1,
  "categoryId": 1,
  "status": "DRAFT|PUBLISHED",
  "viewCount": 0,
  "likeCount": 0
}
```

### 3.6 创建带标签的文章

```http
POST /api/articles/with-tags
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "title": "string",
  "summary": "string",
  "content": "string",
  "coverImage": "string",
  "authorId": 1,
  "categoryId": 1,
  "status": "PUBLISHED",
  "tagIds": [1, 2, 3]
}
```

### 3.7 更新文章

```http
PUT /api/articles/{id}
Authorization: Bearer <token>
```

### 3.8 更新带标签的文章

```http
PUT /api/articles/{id}/with-tags
Authorization: Bearer <token>
```

### 3.9 删除文章

```http
DELETE /api/articles/{id}
Authorization: Bearer <token>
```

---

## 4. 文章互动模块

**路由前缀**: `/api/articles/interactions`

### 4.1 点赞/取消点赞文章

```http
POST /api/articles/interactions/{articleId}/like
Authorization: Bearer <token>
```

**响应**:
```json
{
  "success": true,
  "message": "点赞成功",
  "data": {
    "success": true,
    "actionType": "LIKE",
    "currentCount": 10,
    "currentUserStatus": true,
    "operationTime": "2025-08-18T21:49:45.229933"
  }
}
```

### 4.2 收藏/取消收藏文章

```http
POST /api/articles/interactions/{articleId}/favorite?folderName=技术文章
Authorization: Bearer <token>
```

**查询参数**:
- `folderName`: 收藏夹名称（可选）

### 4.3 分享文章

```http
POST /api/articles/interactions/{articleId}/share?platform=WECHAT
Authorization: Bearer <token>
```

**查询参数**:
- `platform`: 分享平台（WECHAT、WEIBO、QQ、LINK、DOUBAN、ZHIHU）

### 4.4 增加浏览量

```http
POST /api/articles/interactions/{articleId}/view
```

### 4.5 获取文章互动统计

```http
GET /api/articles/interactions/{articleId}/stats
Authorization: Bearer <token> (可选)
```

**响应**:
```json
{
  "success": true,
  "data": {
    "articleId": 1,
    "articleTitle": "Spring Boot入门指南",
    "viewCount": 100,
    "likeCount": 15,
    "favoriteCount": 8,
    "shareCount": 3,
    "commentCount": 5,
    "isLiked": true,
    "isFavorited": false,
    "recentLikers": ["张三", "李四"],
    "sharePlatformStats": {
      "WECHAT": 2,
      "WEIBO": 1
    }
  }
}
```

### 4.6 点赞/取消点赞评论

```http
POST /api/articles/interactions/comments/{commentId}/like
Authorization: Bearer <token>
```

### 4.7 获取用户互动历史

```http
GET /api/articles/interactions/users/{userId}/history?limit=20
Authorization: Bearer <token>
```

### 4.8 获取我的互动历史

```http
GET /api/articles/interactions/my-history?limit=20
Authorization: Bearer <token>
```

### 4.9 批量获取文章互动状态

```http
POST /api/articles/interactions/batch-status
Authorization: Bearer <token> (可选)
```

**请求体**:
```json
[1, 2, 3, 4, 5]
```

---

## 5. 分类管理模块

**路由前缀**: `/api/categories`

### 5.1 创建分类

```http
POST /api/categories
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "name": "string",
  "description": "string",
  "color": "#ff0000",
  "status": "ACTIVE"
}
```

### 5.2 更新分类

```http
PUT /api/categories/{id}
Authorization: Bearer <token>
```

### 5.3 删除分类

```http
DELETE /api/categories/{id}
Authorization: Bearer <token>
```

### 5.4 根据ID查询分类

```http
GET /api/categories/{id}
```

### 5.5 查询所有激活的分类

```http
GET /api/categories/active
```

### 5.6 分页查询分类

```http
GET /api/categories?page=1&size=10
```

---

## 6. 标签管理模块

**路由前缀**: `/api/tags`

### 6.1 创建标签

```http
POST /api/tags
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "name": "string",
  "color": "#00ff00",
  "status": "ACTIVE"
}
```

### 6.2 更新标签

```http
PUT /api/tags/{id}
Authorization: Bearer <token>
```

### 6.3 删除标签

```http
DELETE /api/tags/{id}
Authorization: Bearer <token>
```

### 6.4 根据ID查询标签

```http
GET /api/tags/{id}
```

### 6.5 查询所有激活的标签

```http
GET /api/tags/active
```

### 6.6 分页查询标签

```http
GET /api/tags?page=1&size=10
```

---

## 7. 评论系统模块

**路由前缀**: `/api/comments`

### 7.1 创建评论

```http
POST /api/comments
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "articleId": 1,
  "userId": 2,
  "parentId": null,
  "content": "string"
}
```

### 7.2 获取文章评论

```http
GET /api/comments/article/{articleId}?page=1&size=10
```

### 7.3 删除评论

```http
DELETE /api/comments/{id}
Authorization: Bearer <token>
```

### 7.4 分页查询评论

```http
GET /api/comments/page?page=1&size=10&articleId=1&userId=2&status=APPROVED
```

---

## 8. 文件管理模块

### 8.1 基础文件管理

**路由前缀**: `/api/files`

#### 8.1.1 通用文件上传

```http
POST /api/files/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

**请求体**:
- `file`: 文件
- `businessType`: 业务类型
- `uploadUserId`: 上传用户ID

#### 8.1.2 头像上传

```http
POST /api/files/upload/avatar
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

#### 8.1.3 文章封面上传

```http
POST /api/files/upload/article-cover
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

#### 8.1.4 根据ID获取文件信息

```http
GET /api/files/{id}
```

#### 8.1.5 分页查询文件

```http
GET /api/files?page=1&size=10&businessType=AVATAR&uploadUserId=1
```

#### 8.1.6 按业务类型查询文件

```http
GET /api/files/by-business-type?businessType=AVATAR&uploadUserId=1
```

#### 8.1.7 删除文件

```http
DELETE /api/files/{id}?userId=1
Authorization: Bearer <token>
```

#### 8.1.8 批量获取文件信息

```http
GET /api/files/batch-info?fileIds=1,2,3
```

#### 8.1.9 检查文件是否存在

```http
POST /api/files/check-exists
```

**请求体**:
```json
[1, 2, 3, 4, 5]
```

### 8.2 文件下载

**路由前缀**: `/files`

#### 8.2.1 下载文件

```http
GET /files/download/{fileId}
```

#### 8.2.2 预览文件

```http
GET /files/preview/{fileId}
```

### 8.3 批量文件操作

**路由前缀**: `/api/files/batch`

#### 8.3.1 批量上传

```http
POST /api/files/batch/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

#### 8.3.2 高级批量上传

```http
POST /api/files/batch/upload-advanced
Authorization: Bearer <token>
```

#### 8.3.3 批量删除

```http
DELETE /api/files/batch
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "fileIds": [1, 2, 3],
  "operatorUserId": 1,
  "forceDelete": false
}
```

#### 8.3.4 批量状态更新

```http
PATCH /api/files/batch/status
Authorization: Bearer <token>
```

#### 8.3.5 批量启用

```http
PATCH /api/files/batch/enable
Authorization: Bearer <token>
```

#### 8.3.6 批量禁用

```http
PATCH /api/files/batch/disable
Authorization: Bearer <token>
```

#### 8.3.7 高级查询

```http
POST /api/files/batch/query
Authorization: Bearer <token>
```

#### 8.3.8 根据ID批量获取

```http
POST /api/files/batch/get-by-ids
```

#### 8.3.9 文件统计

```http
GET /api/files/batch/stats
Authorization: Bearer <token>
```

---

## 9. 文章搜索模块

### 9.1 搜索功能

**路由前缀**: `/api/search`

#### 9.1.1 高级文章搜索

```http
POST /api/search/articles
```

**请求体**:
```json
{
  "keyword": "spring boot",
  "searchType": "COMPREHENSIVE",
  "page": 1,
  "size": 10,
  "categoryId": 1,
  "tagId": 2,
  "authorId": 3,
  "sortBy": "RELEVANCE",
  "sortOrder": "DESC",
  "startDate": "2025-01-01",
  "endDate": "2025-12-31"
}
```

#### 9.1.2 快速文章搜索

```http
GET /api/search/articles?keyword=spring&page=1&size=10
```

#### 9.1.3 搜索建议

```http
GET /api/search/suggestions?keyword=spr&limit=5
```

#### 9.1.4 用户搜索历史

```http
GET /api/search/history?userId=1&limit=10
```

#### 9.1.5 热门搜索词

```http
GET /api/search/hot-keywords?days=7&limit=10
```

#### 9.1.6 搜索自动补全

```http
GET /api/search/autocomplete?keyword=spr&limit=5
```

#### 9.1.7 清理搜索历史

```http
DELETE /api/search/history/cleanup?daysToKeep=30
Authorization: Bearer <token>
```

#### 9.1.8 按标题搜索

```http
GET /api/search/titles?keyword=spring&page=1&size=10
```

#### 9.1.9 按标签搜索

```http
GET /api/search/tags?keyword=java&page=1&size=10
```

#### 9.1.10 按分类搜索

```http
GET /api/search/categories?keyword=技术&page=1&size=10
```

### 9.2 搜索统计

**路由前缀**: `/api/search/statistics`

#### 9.2.1 搜索概览

```http
GET /api/search/statistics/overview
```

#### 9.2.2 热门关键词

```http
GET /api/search/statistics/top-keywords?limit=20
```

#### 9.2.3 最近热门

```http
GET /api/search/statistics/recent-hot?days=7&limit=10
```

#### 9.2.4 搜索趋势

```http
GET /api/search/statistics/trends?days=30
```

#### 9.2.5 关键词详情

```http
GET /api/search/statistics/keyword-detail?keyword=spring
```

#### 9.2.6 搜索活动统计

```http
GET /api/search/statistics/activity
```

#### 9.2.7 导出统计数据

```http
GET /api/search/statistics/export?limit=100
Authorization: Bearer <token>
```

#### 9.2.8 清理低频关键词

```http
DELETE /api/search/statistics/cleanup-low-frequency?minSearchCount=3
Authorization: Bearer <token>
```

---

## 10. 异步任务模块

### 10.1 任务管理

**路由前缀**: `/api/async-tasks`

#### 10.1.1 创建异步任务

```http
POST /api/async-tasks
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "taskType": "BATCH_UPLOAD",
  "userId": 1,
  "description": "批量上传文件",
  "estimatedTotal": 100,
  "executeImmediately": true,
  "priority": 1
}
```

#### 10.1.2 获取任务详情

```http
GET /api/async-tasks/{taskId}
Authorization: Bearer <token>
```

#### 10.1.3 获取任务进度

```http
GET /api/async-tasks/{taskId}/progress
Authorization: Bearer <token>
```

#### 10.1.4 取消任务

```http
POST /api/async-tasks/{taskId}/cancel
Authorization: Bearer <token>
```

#### 10.1.5 查询任务

```http
POST /api/async-tasks/query
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "userId": 1,
  "taskType": "BATCH_UPLOAD",
  "taskStatus": "RUNNING",
  "page": 1,
  "size": 10
}
```

#### 10.1.6 我的任务列表

```http
GET /api/async-tasks/my-tasks?page=1&size=10
Authorization: Bearer <token>
```

#### 10.1.7 活跃任务数

```http
GET /api/async-tasks/active-count
Authorization: Bearer <token>
```

#### 10.1.8 任务统计

```http
GET /api/async-tasks/stats
Authorization: Bearer <token>
```

#### 10.1.9 清理完成的任务

```http
DELETE /api/async-tasks/cleanup
Authorization: Bearer <token>
```

#### 10.1.10 批量取消任务

```http
POST /api/async-tasks/batch-cancel
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "taskIds": ["task-1", "task-2"],
  "userId": 1,
  "cancelReason": "用户取消"
}
```

### 10.2 异步批量文件操作

**路由前缀**: `/api/async-batch-files`

#### 10.2.1 异步批量上传

```http
POST /api/async-batch-files/upload
Authorization: Bearer <token>
```

#### 10.2.2 异步批量删除

```http
DELETE /api/async-batch-files
Authorization: Bearer <token>
```

#### 10.2.3 异步批量状态更新

```http
PATCH /api/async-batch-files/status
Authorization: Bearer <token>
```

#### 10.2.4 异步批量启用

```http
PATCH /api/async-batch-files/enable
Authorization: Bearer <token>
```

#### 10.2.5 异步批量禁用

```http
PATCH /api/async-batch-files/disable
Authorization: Bearer <token>
```

#### 10.2.6 执行异步批量操作

```http
POST /api/async-batch-files/execute
Authorization: Bearer <token>
```

---

## 11. WebSocket实时通讯模块

### 11.1 WebSocket连接

**连接端点**: `ws://localhost:8090/ws`

**支持协议**: STOMP

#### 11.1.1 用户认证

```javascript
// 发送消息到 /app/authenticate
{
  "token": "JWT令牌"
}
```

#### 11.1.2 心跳检测

```javascript
// 发送消息到 /app/heartbeat
{
  "timestamp": "2025-08-18T21:49:45.229933"
}
```

#### 11.1.3 任务订阅

```javascript
// 发送消息到 /app/subscribe-task
{
  "taskId": "task-123"
}
```

#### 11.1.4 订阅频道

```javascript
// 订阅用户私有频道
client.subscribe('/user/queue/notifications');

// 订阅任务进度频道
client.subscribe('/user/queue/task-progress');

// 订阅系统广播频道
client.subscribe('/topic/system');
```

### 11.2 WebSocket管理

**路由前缀**: `/api/websocket`

#### 11.2.1 WebSocket统计

```http
GET /api/websocket/stats
Authorization: Bearer <token>
```

#### 11.2.2 用户连接数

```http
GET /api/websocket/user-connections?userId=1
Authorization: Bearer <token>
```

#### 11.2.3 推送测试消息

```http
POST /api/websocket/push-test?userId=1&messageType=TEST&content=测试消息
Authorization: Bearer <token>
```

#### 11.2.4 广播测试消息

```http
POST /api/websocket/broadcast-test?messageType=BROADCAST_TEST&content=广播消息
Authorization: Bearer <token>
```

#### 11.2.5 系统通知

```http
POST /api/websocket/system-notification?userId=1&title=标题&content=内容&level=INFO
Authorization: Bearer <token>
```

#### 11.2.6 心跳测试

```http
POST /api/websocket/heartbeat
Authorization: Bearer <token>
```

#### 11.2.7 清理过期连接

```http
POST /api/websocket/cleanup
Authorization: Bearer <token>
```

---

## 12. 通用响应格式

### 12.1 成功响应

```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    // 具体数据
  }
}
```

### 12.2 失败响应

```json
{
  "success": false,
  "message": "错误描述",
  "data": null
}
```

### 12.3 分页响应

```json
{
  "success": true,
  "message": "查询成功",
  "data": {
    "records": [],          // 当前页数据
    "total": 100,           // 总记录数
    "pages": 10,            // 总页数
    "current": 1,           // 当前页
    "size": 10,             // 每页大小
    "hasPrevious": false,   // 是否有上一页
    "hasNext": true         // 是否有下一页
  }
}
```

### 12.4 认证错误

```json
{
  "success": false,
  "message": "未提供认证令牌",
  "data": null
}
```

---

## 13. 状态码说明

| HTTP状态码 | 说明 | 示例场景 |
|-----------|------|----------|
| 200 | 请求成功 | 正常的GET、POST请求 |
| 400 | 请求参数错误 | 必填字段缺失、格式错误 |
| 401 | 未认证 | JWT令牌无效或过期 |
| 403 | 权限不足 | 无权限访问资源 |
| 404 | 资源不存在 | 请求的文章、用户不存在 |
| 500 | 服务器内部错误 | 系统异常 |

---

## 14. JWT令牌使用

### 14.1 获取令牌

通过 `/api/auth/login` 接口登录后获取JWT令牌。

### 14.2 使用令牌

在需要认证的请求头中添加：

```http
Authorization: Bearer <your-jwt-token>
```

### 14.3 令牌刷新

令牌过期后需要重新登录获取新的令牌。

---

## 15. 文件上传说明

### 15.1 支持的文件类型

- **图片**: jpg, jpeg, png, gif, bmp, webp
- **文档**: pdf, txt, doc, docx, xls, xlsx, ppt, pptx
- **其他**: 根据业务类型配置

### 15.2 文件大小限制

- **单个文件**: 最大10MB
- **总请求大小**: 最大50MB

### 15.3 文件访问

上传成功后，文件可通过以下方式访问：

```http
GET /files/preview/{fileId}    # 预览
GET /files/download/{fileId}   # 下载
```

---

## 16. WebSocket消息格式

### 16.1 任务进度消息

```json
{
  "messageType": "TASK_PROGRESS",
  "content": {
    "taskId": "task-123",
    "taskType": "BATCH_UPLOAD",
    "taskStatus": "RUNNING",
    "progressPercent": 50,
    "totalCount": 100,
    "processedCount": 50,
    "successCount": 45,
    "failureCount": 5
  },
  "timestamp": "2025-08-18T21:49:45.229933"
}
```

### 16.2 系统通知消息

```json
{
  "messageType": "SYSTEM_NOTIFICATION",
  "content": {
    "title": "系统维护通知",
    "message": "系统将于今晚进行维护",
    "level": "WARNING",
    "userId": null
  },
  "timestamp": "2025-08-18T21:49:45.229933"
}
```

---

## 17. 错误处理

### 17.1 参数验证错误

```json
{
  "success": false,
  "message": "参数验证失败：标题不能为空",
  "data": null
}
```

### 17.2 业务逻辑错误

```json
{
  "success": false,
  "message": "用户名已存在",
  "data": null
}
```

### 17.3 系统错误

```json
{
  "success": false,
  "message": "系统内部错误，请稍后重试",
  "data": null
}
```

---

## 18. 版本信息

- **API版本**: v1.0
- **文档更新时间**: 2025-08-18
- **支持的HTTP版本**: HTTP/1.1, HTTP/2
- **字符编码**: UTF-8

---

## 19. 联系信息

如有问题，请联系开发团队或查看项目文档。

---

**注意事项**:
1. 所有时间格式均为ISO 8601标准（yyyy-MM-ddTHH:mm:ss.SSSSSS）
2. 所有接口都支持CORS跨域请求
3. 文件上传接口需要使用 `multipart/form-data` 格式
4. WebSocket连接需要先进行用户认证
5. 批量操作建议使用异步接口以获得更好的用户体验
