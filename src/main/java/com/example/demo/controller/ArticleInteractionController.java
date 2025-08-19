package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.*;
import com.example.demo.service.ArticleInteractionService;
import com.example.demo.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles/interactions")
@CrossOrigin(origins = "http://localhost:5173")
public class ArticleInteractionController {
    
    private final ArticleInteractionService interactionService;
    
    public ArticleInteractionController(ArticleInteractionService interactionService) {
        this.interactionService = interactionService;
    }
    
    /**
     * 点赞或取消点赞文章
     */
    @PostMapping("/{articleId}/like")
    public ApiResponse<InteractionResultDTO> toggleArticleLike(@PathVariable Long articleId,
                                                              HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        InteractionResultDTO result = interactionService.toggleArticleLike(articleId, userId);
        
        if (result.getSuccess()) {
            return ApiResponse.success(result, result.getMessage());
        } else {
            return ApiResponse.fail(result.getMessage());
        }
    }
    
    /**
     * 收藏或取消收藏文章
     */
    @PostMapping("/{articleId}/favorite")
    public ApiResponse<InteractionResultDTO> toggleArticleFavorite(@PathVariable Long articleId,
                                                                  @RequestParam(required = false) String folderName,
                                                                  HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        InteractionResultDTO result = interactionService.toggleArticleFavorite(articleId, userId, folderName);
        
        if (result.getSuccess()) {
            return ApiResponse.success(result, result.getMessage());
        } else {
            return ApiResponse.fail(result.getMessage());
        }
    }
    
    /**
     * 分享文章
     */
    @PostMapping("/{articleId}/share")
    public ApiResponse<InteractionResultDTO> shareArticle(@PathVariable Long articleId,
                                                         @RequestParam String platform,
                                                         HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        InteractionResultDTO result = interactionService.shareArticle(articleId, userId, platform, ipAddress, userAgent);
        
        if (result.getSuccess()) {
            return ApiResponse.success(result, result.getMessage());
        } else {
            return ApiResponse.fail(result.getMessage());
        }
    }
    
    /**
     * 增加文章浏览量（无需登录）
     */
    @PostMapping("/{articleId}/view")
    public ApiResponse<Void> incrementViewCount(@PathVariable Long articleId) {
        interactionService.incrementArticleViewCount(articleId);
        return ApiResponse.success(null, "浏览量已更新");
    }
    
    /**
     * 获取文章互动统计
     */
    @GetMapping("/{articleId}/stats")
    public ApiResponse<ArticleInteractionStatsDTO> getArticleStats(@PathVariable Long articleId,
                                                                  HttpServletRequest request) {
        // 尝试获取当前用户ID（可能未登录）
        Long currentUserId = null;
        try {
            currentUserId = getCurrentUserId(request);
        } catch (Exception e) {
            // 用户未登录，继续处理
        }
        
        ArticleInteractionStatsDTO stats = interactionService.getArticleInteractionStats(articleId, currentUserId);
        if (stats != null) {
            return ApiResponse.success(stats);
        } else {
            return ApiResponse.fail("文章不存在");
        }
    }
    
    /**
     * 点赞或取消点赞评论
     */
    @PostMapping("/comments/{commentId}/like")
    public ApiResponse<InteractionResultDTO> toggleCommentLike(@PathVariable Long commentId,
                                                              HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        InteractionResultDTO result = interactionService.toggleCommentLike(commentId, userId);
        
        if (result.getSuccess()) {
            return ApiResponse.success(result, result.getMessage());
        } else {
            return ApiResponse.fail(result.getMessage());
        }
    }
    
    /**
     * 获取用户互动历史
     */
    @GetMapping("/users/{userId}/history")
    public ApiResponse<UserInteractionHistoryDTO> getUserInteractionHistory(@PathVariable Long userId,
                                                                           @RequestParam(defaultValue = "20") Integer limit,
                                                                           HttpServletRequest request) {
        // 检查权限：只有用户本人或管理员可以查看完整互动历史
        Long currentUserId = getCurrentUserId(request);
        if (!currentUserId.equals(userId) && !isAdmin(request)) {
            return ApiResponse.fail("无权限查看该用户的互动历史");
        }
        
        UserInteractionHistoryDTO history = interactionService.getUserInteractionHistory(userId, limit);
        if (history != null) {
            return ApiResponse.success(history);
        } else {
            return ApiResponse.fail("用户不存在");
        }
    }
    
    /**
     * 获取我的互动历史
     */
    @GetMapping("/my-history")
    public ApiResponse<UserInteractionHistoryDTO> getMyInteractionHistory(@RequestParam(defaultValue = "20") Integer limit,
                                                                         HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        UserInteractionHistoryDTO history = interactionService.getUserInteractionHistory(userId, limit);
        
        if (history != null) {
            return ApiResponse.success(history);
        } else {
            return ApiResponse.fail("获取互动历史失败");
        }
    }
    
    /**
     * 批量获取文章互动状态（用于文章列表页面）
     */
    @PostMapping("/batch-status")
    public ApiResponse<java.util.Map<Long, ArticleInteractionStatsDTO>> getBatchArticleInteractionStatus(
            @RequestBody java.util.List<Long> articleIds,
            HttpServletRequest request) {
        
        // 尝试获取当前用户ID
        Long currentUserId = null;
        try {
            currentUserId = getCurrentUserId(request);
        } catch (Exception e) {
            // 用户未登录，继续处理
        }
        
        java.util.Map<Long, ArticleInteractionStatsDTO> resultMap = new java.util.HashMap<>();
        
        for (Long articleId : articleIds) {
            ArticleInteractionStatsDTO stats = interactionService.getArticleInteractionStats(articleId, currentUserId);
            if (stats != null) {
                resultMap.put(articleId, stats);
            }
        }
        
        return ApiResponse.success(resultMap);
    }
    
    /**
     * 从请求中获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("未提供认证令牌");
        }
        
        String token = authHeader.substring(7);
        try {
            return JwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            throw new RuntimeException("无效的认证令牌");
        }
    }
    
    /**
     * 检查当前用户是否为管理员
     */
    private boolean isAdmin(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return false;
            }
            
            String token = authHeader.substring(7);
            String role = JwtUtil.getRoleFromToken(token);
            return "ADMIN".equals(role);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}

