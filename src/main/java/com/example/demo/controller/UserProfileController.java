package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.*;
import com.example.demo.entity.UserLoginHistory;
import com.example.demo.entity.UserProfileHistory;
import com.example.demo.service.FileService;
import com.example.demo.service.UserProfileService;
import com.example.demo.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "http://localhost:5173")
public class UserProfileController {
    
    private final UserProfileService userProfileService;
    private final FileService fileService;
    
    public UserProfileController(UserProfileService userProfileService, FileService fileService) {
        this.userProfileService = userProfileService;
        this.fileService = fileService;
    }
    
    /**
     * 获取当前用户的个人资料
     */
    @GetMapping("/me")
    public ApiResponse<UserProfileDTO> getMyProfile(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        
        Optional<UserProfileDTO> profile = userProfileService.getUserProfile(userId);
        if (profile.isPresent()) {
            return ApiResponse.success(profile.get());
        } else {
            return ApiResponse.fail("用户不存在");
        }
    }
    
    /**
     * 获取指定用户的公开资料
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<UserProfileDTO> getUserPublicProfile(@PathVariable Long userId) {
        Optional<UserProfileDTO> profile = userProfileService.getUserPublicProfile(userId);
        if (profile.isPresent()) {
            return ApiResponse.success(profile.get());
        } else {
            return ApiResponse.fail("用户不存在");
        }
    }
    
    /**
     * 更新个人资料
     */
    @PutMapping("/me")
    public ApiResponse<UserProfileDTO> updateMyProfile(@Valid @RequestBody UserProfileUpdateDTO updateDTO,
                                                      HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        try {
            UserProfileDTO updatedProfile = userProfileService.updateUserProfile(userId, updateDTO, ipAddress, userAgent);
            return ApiResponse.success(updatedProfile, "个人资料更新成功");
        } catch (RuntimeException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }
    
    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody PasswordChangeDTO passwordChangeDTO,
                                          HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        try {
            userProfileService.changePassword(userId, passwordChangeDTO, ipAddress, userAgent);
            return ApiResponse.success(null, "密码修改成功");
        } catch (RuntimeException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }
    
    /**
     * 获取用户统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<UserStatsDTO> getUserStats(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        
        UserStatsDTO stats = userProfileService.getUserStats(userId);
        return ApiResponse.success(stats);
    }
    
    /**
     * 获取指定用户的公开统计信息
     */
    @GetMapping("/user/{userId}/stats")
    public ApiResponse<UserStatsDTO> getUserPublicStats(@PathVariable Long userId) {
        UserStatsDTO stats = userProfileService.getUserStats(userId);
        
        // 过滤敏感信息，只显示公开统计
        UserStatsDTO publicStats = new UserStatsDTO();
        publicStats.setUserId(userId);
        publicStats.setArticleCount(stats.getArticleCount());
        publicStats.setPublishedArticleCount(stats.getPublishedArticleCount());
        publicStats.setCommentCount(stats.getCommentCount());
        publicStats.setUserLevel(stats.getUserLevel());
        publicStats.setActivityScore(stats.getActivityScore());
        
        return ApiResponse.success(publicStats);
    }
    
    /**
     * 获取个人资料变更历史
     */
    @GetMapping("/history")
    public ApiResponse<List<UserProfileHistory>> getProfileHistory(@RequestParam(defaultValue = "20") Integer limit,
                                                                  HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        
        List<UserProfileHistory> history = userProfileService.getUserProfileHistory(userId, limit);
        return ApiResponse.success(history);
    }
    
    /**
     * 获取登录历史
     */
    @GetMapping("/login-history")
    public ApiResponse<List<UserLoginHistory>> getLoginHistory(@RequestParam(defaultValue = "20") Integer limit,
                                                              HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        
        List<UserLoginHistory> history = userProfileService.getUserLoginHistory(userId, limit);
        return ApiResponse.success(history);
    }
    
    /**
     * 验证邮箱
     */
    @PostMapping("/verify-email")
    public ApiResponse<Void> verifyEmail(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        try {
            userProfileService.verifyEmail(userId, ipAddress, userAgent);
            return ApiResponse.success(null, "邮箱验证成功");
        } catch (RuntimeException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }
    
    /**
     * 验证手机号
     */
    @PostMapping("/verify-phone")
    public ApiResponse<Void> verifyPhone(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        try {
            userProfileService.verifyPhone(userId, ipAddress, userAgent);
            return ApiResponse.success(null, "手机号验证成功");
        } catch (RuntimeException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }
    
    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public ApiResponse<UserProfileDTO> uploadAvatar(@RequestParam("avatar") MultipartFile avatarFile,
                                                   HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        // 验证头像文件
        AvatarUploadDTO avatarUploadDTO = new AvatarUploadDTO();
        avatarUploadDTO.setAvatarFile(avatarFile);
        avatarUploadDTO.setUserId(userId);
        
        if (!avatarUploadDTO.isValidAvatarFile()) {
            return ApiResponse.fail("头像文件无效，请上传JPG、PNG、GIF或WebP格式的图片，大小不超过5MB");
        }
        
        try {
            // 使用FileService上传文件
            FileResponseDTO uploadResult = fileService.uploadFile(avatarFile, "AVATAR", userId);
            
            // 更新用户头像
            String avatarUrl = uploadResult.getAccessUrl();
            UserProfileDTO updatedProfile = userProfileService.updateAvatar(userId, avatarUrl, ipAddress, userAgent);
            
            return ApiResponse.success(updatedProfile, "头像上传成功");
        } catch (Exception e) {
            return ApiResponse.fail("头像上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除头像
     */
    @DeleteMapping("/avatar")
    public ApiResponse<UserProfileDTO> deleteAvatar(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        try {
            // 移除用户头像
            UserProfileDTO updatedProfile = userProfileService.updateAvatar(userId, null, ipAddress, userAgent);
            
            return ApiResponse.success(updatedProfile, "头像删除成功");
        } catch (RuntimeException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }
    
    /**
     * 获取用户资料完成度分析
     */
    @GetMapping("/completion-analysis")
    public ApiResponse<Object> getProfileCompletionAnalysis(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        
        Optional<UserProfileDTO> profile = userProfileService.getUserProfile(userId);
        if (!profile.isPresent()) {
            return ApiResponse.fail("用户不存在");
        }
        
        UserProfileDTO userProfile = profile.get();
        
        // 分析资料完成情况
        java.util.Map<String, Object> analysis = new java.util.HashMap<>();
        analysis.put("completionPercent", userProfile.getProfileCompletionPercent());
        analysis.put("totalFields", 12);
        
        java.util.List<java.util.Map<String, Object>> fieldStatus = new java.util.ArrayList<>();
        
        fieldStatus.add(createFieldStatus("昵称", userProfile.getNickname() != null && !userProfile.getNickname().trim().isEmpty(), "设置一个好记的昵称"));
        fieldStatus.add(createFieldStatus("头像", userProfile.getAvatar() != null && !userProfile.getAvatar().trim().isEmpty(), "上传个人头像"));
        fieldStatus.add(createFieldStatus("性别", userProfile.getGender() != null, "选择您的性别"));
        fieldStatus.add(createFieldStatus("生日", userProfile.getBirthday() != null, "设置您的生日"));
        fieldStatus.add(createFieldStatus("手机号", userProfile.getPhone() != null && !userProfile.getPhone().trim().isEmpty(), "绑定手机号码"));
        fieldStatus.add(createFieldStatus("个人简介", userProfile.getBio() != null && !userProfile.getBio().trim().isEmpty(), "写一段个人介绍"));
        fieldStatus.add(createFieldStatus("所在地", userProfile.getLocation() != null && !userProfile.getLocation().trim().isEmpty(), "填写您的所在地"));
        fieldStatus.add(createFieldStatus("个人网站", userProfile.getWebsite() != null && !userProfile.getWebsite().trim().isEmpty(), "添加个人网站链接"));
        fieldStatus.add(createFieldStatus("社交链接", userProfile.getSocialLinks() != null && !userProfile.getSocialLinks().isEmpty(), "添加社交媒体链接"));
        fieldStatus.add(createFieldStatus("邮箱验证", userProfile.getEmailVerified() != null && userProfile.getEmailVerified(), "验证您的邮箱地址"));
        fieldStatus.add(createFieldStatus("手机验证", userProfile.getPhoneVerified() != null && userProfile.getPhoneVerified(), "验证您的手机号码"));
        
        analysis.put("fieldStatus", fieldStatus);
        
        // 建议
        java.util.List<String> suggestions = new java.util.ArrayList<>();
        if (userProfile.getProfileCompletionPercent() < 50) {
            suggestions.add("完善基本信息可以让其他用户更好地了解您");
        }
        if (userProfile.getAvatar() == null || userProfile.getAvatar().trim().isEmpty()) {
            suggestions.add("上传头像可以提高您的可信度");
        }
        if (userProfile.getEmailVerified() == null || !userProfile.getEmailVerified()) {
            suggestions.add("验证邮箱可以确保账户安全");
        }
        
        analysis.put("suggestions", suggestions);
        
        return ApiResponse.success(analysis);
    }
    
    /**
     * 创建字段状态信息
     */
    private java.util.Map<String, Object> createFieldStatus(String fieldName, boolean completed, String suggestion) {
        java.util.Map<String, Object> status = new java.util.HashMap<>();
        status.put("fieldName", fieldName);
        status.put("completed", completed);
        status.put("suggestion", suggestion);
        return status;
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
