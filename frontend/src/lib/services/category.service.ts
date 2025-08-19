import { api } from "@/lib/api";
import { Category, ApiResponse } from "@/types";

export const categoryService = {
  async getCategories() {
    const response = await api.get<ApiResponse<Category[]>>("/api/categories");
    return response.data;
  },

  async getCategoryById(id: number) {
    const response = await api.get<ApiResponse<Category>>(`/api/categories/${id}`);
    return response.data;
  },

  async createCategory(data: {
    name: string;
    description?: string;
    color?: string;
  }) {
    const response = await api.post<ApiResponse<Category>>("/api/categories", data);
    return response.data;
  },

  async updateCategory(id: number, data: Partial<{
    name: string;
    description?: string;
    color?: string;
  }>) {
    const response = await api.put<ApiResponse<Category>>(`/api/categories/${id}`, data);
    return response.data;
  },

  async deleteCategory(id: number) {
    const response = await api.delete<ApiResponse<void>>(`/api/categories/${id}`);
    return response.data;
  }
};

