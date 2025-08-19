import { api } from "@/lib/api";
import { User, ApiResponse } from "@/types";

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  user: User;
}

export const authService = {
  async login(data: LoginRequest) {
    const response = await api.post<ApiResponse<LoginResponse>>("/api/auth/login", data);
    return response.data;
  },

  async register(data: RegisterRequest) {
    const response = await api.post<ApiResponse<User>>("/api/auth/register", data);
    return response.data;
  },

  async logout() {
    const response = await api.post<ApiResponse<void>>("/api/auth/logout");
    return response.data;
  },

  async getCurrentUser() {
    const response = await api.get<ApiResponse<User>>("/api/auth/me");
    return response.data;
  },

  async refreshToken() {
    const response = await api.post<ApiResponse<{ token: string }>>("/api/auth/refresh");
    return response.data;
  },

  async changePassword(data: {
    oldPassword: string;
    newPassword: string;
  }) {
    const response = await api.post<ApiResponse<void>>("/api/auth/change-password", data);
    return response.data;
  },

  async resetPassword(email: string) {
    const response = await api.post<ApiResponse<void>>("/api/auth/reset-password", { email });
    return response.data;
  }
};

