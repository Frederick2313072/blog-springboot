// 数据服务包装器 - 支持模拟数据和真实API的切换
import { config } from "./config";
import { articleService } from "./services/article.service";
import { categoryService } from "./services/category.service";
import { authService } from "./services/auth.service";
import { Article, Category, User, PageResponse, ApiResponse } from "@/types";

// 模拟数据
const mockArticles: Article[] = [
  {
    id: 1,
    title: "探索极简主义生活的艺术",
    content: "在这个信息爆炸的时代，极简主义不仅是一种生活方式，更是一种内心的净化...",
    summary: "从物质的简化到精神的专注，探讨如何在现代社会中实践极简主义，找到内心的平静与生活的本质。",
    coverImage: "https://images.unsplash.com/photo-1560472354-b33ff0c44a43?w=800&h=400&fit=crop",
    status: "published",
    viewCount: 1523,
    likeCount: 89,
    favoriteCount: 34,
    shareCount: 12,
    author: {
      id: 1,
      username: "jane_writer",
      email: "jane@example.com",
      nickname: "简·作家",
      avatar: "https://images.unsplash.com/photo-1494790108755-2616b612b786?w=100&h=100&fit=crop&crop=face",
      bio: "生活美学作家",
      createdAt: "2024-01-01T00:00:00Z",
      updatedAt: "2024-01-01T00:00:00Z"
    },
    category: {
      id: 1,
      name: "生活方式",
      description: "探索现代生活的美学与哲学",
      articleCount: 15
    },
    tags: [
      { id: 1, name: "极简主义", articleCount: 8 },
      { id: 2, name: "生活哲学", articleCount: 12 }
    ],
    createdAt: "2024-01-15T10:30:00Z",
    updatedAt: "2024-01-15T10:30:00Z"
  },
  {
    id: 2,
    title: "手工艺品背后的温度",
    content: "每一件手工艺品都承载着匠人的情感和时间的痕迹...",
    summary: "深入了解传统手工艺的制作过程，感受匠人精神在现代社会中的传承与创新。",
    coverImage: "https://images.unsplash.com/photo-1452690700222-8a2a1a109f4c?w=800&h=400&fit=crop",
    status: "published",
    viewCount: 987,
    likeCount: 67,
    favoriteCount: 23,
    shareCount: 8,
    author: {
      id: 2,
      username: "craft_master",
      email: "craft@example.com",
      nickname: "工艺大师",
      avatar: "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&h=100&fit=crop&crop=face",
      bio: "传统工艺传承者",
      createdAt: "2024-01-01T00:00:00Z",
      updatedAt: "2024-01-01T00:00:00Z"
    },
    category: {
      id: 2,
      name: "艺术创作",
      description: "传统与现代艺术的碰撞",
      articleCount: 8
    },
    tags: [
      { id: 3, name: "手工艺", articleCount: 6 },
      { id: 4, name: "传统文化", articleCount: 10 }
    ],
    createdAt: "2024-01-10T14:20:00Z",
    updatedAt: "2024-01-10T14:20:00Z"
  }
];

const mockCategories: Category[] = [
  { id: 1, name: "生活方式", description: "探索现代生活的美学与哲学", articleCount: 15 },
  { id: 2, name: "艺术创作", description: "传统与现代艺术的碰撞", articleCount: 8 },
  { id: 3, name: "文化思考", description: "深度文化内容分享", articleCount: 12 },
  { id: 4, name: "自然生活", description: "回归自然的生活方式", articleCount: 6 }
];

// 模拟API响应格式
const createMockResponse = <T>(data: T): ApiResponse<T> => ({
  success: true,
  message: "操作成功",
  data,
  timestamp: new Date().toISOString()
});

const createMockPageResponse = <T>(data: T[], page = 0, size = 10): ApiResponse<PageResponse<T>> => ({
  success: true,
  message: "操作成功",
  data: {
    content: data.slice(page * size, (page + 1) * size),
    pageNumber: page,
    pageSize: size,
    totalElements: data.length,
    totalPages: Math.ceil(data.length / size),
    first: page === 0,
    last: page >= Math.ceil(data.length / size) - 1
  },
  timestamp: new Date().toISOString()
});

// 延迟函数，模拟网络请求
const delay = (ms: number) => new Promise(resolve => setTimeout(resolve, ms));

// 数据服务接口
export const dataService = {
  // 文章相关
  articles: {
    async getAll(params: { page?: number; size?: number; categoryId?: number; keyword?: string; sortBy?: string } = {}) {
      if (config.api.enableMockData) {
        await delay(800); // 模拟网络延迟
        let filteredArticles = [...mockArticles];
        
        // 简单的关键词过滤
        if (params.keyword) {
          filteredArticles = filteredArticles.filter(article => 
            article.title.includes(params.keyword!) || article.summary.includes(params.keyword!)
          );
        }
        
        // 分类过滤
        if (params.categoryId) {
          filteredArticles = filteredArticles.filter(article => article.category.id === params.categoryId);
        }
        
        return createMockPageResponse(filteredArticles, params.page || 0, params.size || 10);
      }
      return articleService.getArticles(params);
    },

    async getById(id: number) {
      if (config.api.enableMockData) {
        await delay(500);
        const article = mockArticles.find(a => a.id === id);
        if (article) {
          return createMockResponse(article);
        }
        throw new Error("文章不存在");
      }
      return articleService.getArticleById(id);
    },

    async getLatest(limit = 10) {
      if (config.api.enableMockData) {
        await delay(600);
        return createMockResponse(mockArticles.slice(0, limit));
      }
      return articleService.getLatestArticles(limit);
    },

    async getPopular(limit = 10) {
      if (config.api.enableMockData) {
        await delay(600);
        // 按浏览量排序
        const sorted = [...mockArticles].sort((a, b) => b.viewCount - a.viewCount);
        return createMockResponse(sorted.slice(0, limit));
      }
      return articleService.getPopularArticles(limit);
    },

    async getByCategory(categoryId: number, params: { page?: number; size?: number } = {}) {
      if (config.api.enableMockData) {
        await delay(700);
        const filtered = mockArticles.filter(article => article.category.id === categoryId);
        return createMockPageResponse(filtered, params.page || 0, params.size || 10);
      }
      return articleService.getArticlesByCategory(categoryId, params);
    }
  },

  // 分类相关
  categories: {
    async getAll() {
      if (config.api.enableMockData) {
        await delay(400);
        return createMockResponse(mockCategories);
      }
      return categoryService.getCategories();
    },

    async getById(id: number) {
      if (config.api.enableMockData) {
        await delay(300);
        const category = mockCategories.find(c => c.id === id);
        if (category) {
          return createMockResponse(category);
        }
        throw new Error("分类不存在");
      }
      return categoryService.getCategoryById(id);
    }
  },

  // 认证相关
  auth: {
    async login(credentials: { username: string; password: string }) {
      if (config.api.enableMockData) {
        await delay(1000);
        // 模拟登录验证
        if (credentials.username === "admin" && credentials.password === "password") {
          const mockUser: User = {
            id: 1,
            username: "admin",
            email: "admin@example.com",
            nickname: "管理员",
            avatar: "https://images.unsplash.com/photo-1494790108755-2616b612b786?w=100&h=100&fit=crop&crop=face",
            bio: "系统管理员",
            createdAt: "2024-01-01T00:00:00Z",
            updatedAt: "2024-01-01T00:00:00Z"
          };
          return createMockResponse({
            token: "mock-jwt-token-12345",
            user: mockUser
          });
        }
        throw new Error("用户名或密码错误");
      }
      return authService.login(credentials);
    },

    async register(data: { username: string; email: string; password: string }) {
      if (config.api.enableMockData) {
        await delay(1200);
        // 模拟注册成功
        const mockUser: User = {
          id: Date.now(),
          username: data.username,
          email: data.email,
          nickname: data.username,
          avatar: "https://images.unsplash.com/photo-1494790108755-2616b612b786?w=100&h=100&fit=crop&crop=face",
          bio: "",
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString()
        };
        return createMockResponse(mockUser);
      }
      return authService.register(data);
    },

    async getCurrentUser() {
      if (config.api.enableMockData) {
        await delay(300);
        // 检查是否有token
        const token = localStorage.getItem('token');
        if (!token) {
          throw new Error("未登录");
        }
        const mockUser: User = {
          id: 1,
          username: "admin",
          email: "admin@example.com",
          nickname: "管理员",
          avatar: "https://images.unsplash.com/photo-1494790108755-2616b612b786?w=100&h=100&fit=crop&crop=face",
          bio: "系统管理员",
          createdAt: "2024-01-01T00:00:00Z",
          updatedAt: "2024-01-01T00:00:00Z"
        };
        return createMockResponse(mockUser);
      }
      return authService.getCurrentUser();
    }
  }
};

export default dataService;
