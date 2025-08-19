import { api } from "@/lib/api";
import { Article, PageResponse, ApiResponse } from "@/types";

export const articleService = {
  async getArticles(params: {
    page?: number;
    size?: number;
    categoryId?: number;
    keyword?: string;
    sortBy?: string;
  }) {
    const response = await api.get<ApiResponse<PageResponse<Article>>>("/api/articles", {
      params
    });
    return response.data;
  },

  async getArticleById(id: number) {
    const response = await api.get<ApiResponse<Article>>(`/api/articles/${id}`);
    return response.data;
  },

  async getPopularArticles(limit = 10) {
    const response = await api.get<ApiResponse<Article[]>>("/api/articles/popular", {
      params: { limit }
    });
    return response.data;
  },

  async getLatestArticles(limit = 10) {
    const response = await api.get<ApiResponse<Article[]>>("/api/articles/latest", {
      params: { limit }
    });
    return response.data;
  },

  async getArticlesByCategory(categoryId: number, params: {
    page?: number;
    size?: number;
  }) {
    const response = await api.get<ApiResponse<PageResponse<Article>>>(
      `/api/articles/category/${categoryId}`, 
      { params }
    );
    return response.data;
  },

  async getArticlesByTag(tagId: number, params: {
    page?: number;
    size?: number;
  }) {
    const response = await api.get<ApiResponse<PageResponse<Article>>>(
      `/api/articles/tag/${tagId}`, 
      { params }
    );
    return response.data;
  },

  async searchArticles(params: {
    keyword: string;
    page?: number;
    size?: number;
    categoryId?: number;
    tagIds?: number[];
  }) {
    const response = await api.post<ApiResponse<PageResponse<Article>>>(
      "/api/articles/search", 
      params
    );
    return response.data;
  },

  async createArticle(data: {
    title: string;
    content: string;
    summary?: string;
    coverImage?: string;
    categoryId: number;
    tagIds: number[];
    status: string;
  }) {
    const response = await api.post<ApiResponse<Article>>("/api/articles", data);
    return response.data;
  },

  async updateArticle(id: number, data: Partial<{
    title: string;
    content: string;
    summary?: string;
    coverImage?: string;
    categoryId: number;
    tagIds: number[];
    status: string;
  }>) {
    const response = await api.put<ApiResponse<Article>>(`/api/articles/${id}`, data);
    return response.data;
  },

  async deleteArticle(id: number) {
    const response = await api.delete<ApiResponse<void>>(`/api/articles/${id}`);
    return response.data;
  }
};

