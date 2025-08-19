package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.RegisterDTO;
import com.example.demo.service.AuthService;
import com.example.demo.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {
    
    private final AuthService authService;
    private final UserProfileService userProfileService;
    
    public AuthController(AuthService authService, UserProfileService userProfileService) {
        this.authService = authService;
        this.userProfileService = userProfileService;
    }
    
    /**
     * 认证模块状态检查
     */
    @GetMapping({"", "/"})
    public ApiResponse<String> status() {
        return ApiResponse.success("认证模块运行正常");
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return ApiResponse.success();
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        try {
            LoginResponse response = authService.login(loginDTO);
            
            // 记录登录历史
            String ipAddress = getClientIpAddress(request);
            String userAgent = request.getHeader("User-Agent");
            String loginDevice = detectDevice(userAgent);
            
            userProfileService.recordLoginHistory(response.getUserId(), ipAddress, userAgent, loginDevice, null);
            
            return ApiResponse.success(response);
        } catch (RuntimeException e) {
            return ApiResponse.fail(e.getMessage());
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
    
    /**
     * 检测设备类型
     */
    private String detectDevice(String userAgent) {
        if (userAgent == null) {
            return "Unknown";
        }
        
        String lowerUserAgent = userAgent.toLowerCase();
        
        if (lowerUserAgent.contains("mobile") || lowerUserAgent.contains("android") || lowerUserAgent.contains("iphone")) {
            return "Mobile";
        } else if (lowerUserAgent.contains("tablet") || lowerUserAgent.contains("ipad")) {
            return "Tablet";
        } else {
            return "Desktop";
        }
    }
}
