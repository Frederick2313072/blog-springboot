export interface User {
  id: number;
  username: string;
  email: string;
  nickname?: string;
  avatar?: string;
  bio?: string;
  createdAt: string;
  updatedAt: string;
}

export interface Article {
  id: number;
  title: string;
  content: string;
  summary?: string;
  coverImage?: string;
  status: string;
  viewCount: number;
  likeCount: number;
  favoriteCount: number;
  shareCount: number;
  author: User;
  category: Category;
  tags: Tag[];
  createdAt: string;
  updatedAt: string;
}

export interface Category {
  id: number;
  name: string;
  description?: string;
  color?: string;
  articleCount?: number;
}

export interface Tag {
  id: number;
  name: string;
  color?: string;
  articleCount?: number;
}

export interface Comment {
  id: number;
  content: string;
  author: User;
  articleId: number;
  parentId?: number;
  likeCount: number;
  replies?: Comment[];
  createdAt: string;
  updatedAt: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
  pageSize: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface ApiResponse<T> {
  code: number;
  message: string;
  data?: T;
  success: boolean;
}

export interface SearchResult {
  articles: Article[];
  categories: Category[];
  tags: Tag[];
  totalResults: number;
}

export interface UserStats {
  articlesCount: number;
  likesCount: number;
  favoritesCount: number;
  commentsCount: number;
}

