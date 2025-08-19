package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.service.WebSocketPushService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/websocket")
@CrossOrigin(origins = "http://localhost:5173")
public class WebSocketManagementController {
    
    private final WebSocketPushService webSocketPushService;
    
    public WebSocketManagementController(WebSocketPushService webSocketPushService) {
        this.webSocketPushService = webSocketPushService;
    }
    
    /**
     * 获取WebSocket连接统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getWebSocketStats() {
        Map<String, Object> stats = Map.of(
            "onlineUserCount", webSocketPushService.getOnlineUserCount(),
            "totalConnectionCount", webSocketPushService.getTotalConnectionCount(),
            "serverTime", java.time.LocalDateTime.now().toString()
        );
        
        return ApiResponse.success(stats);
    }
    
    /**
     * 获取指定用户的连接数
     */
    @GetMapping("/user-connections")
    public ApiResponse<Integer> getUserConnectionCount(@RequestParam Long userId) {
        int connectionCount = webSocketPushService.getUserConnectionCount(userId);
        return ApiResponse.success(connectionCount);
    }
    
    /**
     * 向指定用户推送测试消息
     */
    @PostMapping("/push-test")
    public ApiResponse<Void> pushTestMessage(@RequestParam Long userId, 
                                           @RequestParam(defaultValue = "TEST_MESSAGE") String messageType,
                                           @RequestBody(required = false) Map<String, Object> content) {
        
        if (content == null) {
            content = Map.of(
                "message", "这是一条测试消息",
                "timestamp", System.currentTimeMillis()
            );
        }
        
        webSocketPushService.pushToUser(userId, messageType, content);
        
        return ApiResponse.success(null, "测试消息已推送");
    }
    
    /**
     * 广播测试消息
     */
    @PostMapping("/broadcast-test")
    public ApiResponse<Void> broadcastTestMessage(@RequestParam(defaultValue = "BROADCAST_TEST") String messageType,
                                                @RequestBody(required = false) Map<String, Object> content) {
        
        if (content == null) {
            content = Map.of(
                "message", "这是一条广播测试消息",
                "timestamp", System.currentTimeMillis(),
                "from", "system"
            );
        }
        
        webSocketPushService.broadcast(messageType, content);
        
        return ApiResponse.success(null, "广播消息已发送");
    }
    
    /**
     * 发送系统通知
     */
    @PostMapping("/system-notification")
    public ApiResponse<Void> sendSystemNotification(@RequestParam(required = false) Long userId,
                                                   @RequestParam String title,
                                                   @RequestParam String content) {
        
        webSocketPushService.pushSystemNotification(userId, title, content);
        
        String message = userId != null ? 
            String.format("系统通知已发送给用户%d", userId) : 
            "系统通知已广播发送";
            
        return ApiResponse.success(null, message);
    }
    
    /**
     * 手动发送心跳
     */
    @PostMapping("/heartbeat")
    public ApiResponse<Void> sendHeartbeat() {
        webSocketPushService.sendHeartbeat();
        return ApiResponse.success(null, "心跳消息已发送");
    }
    
    /**
     * 清理过期的任务映射
     */
    @PostMapping("/cleanup")
    public ApiResponse<Void> cleanupExpiredMappings() {
        webSocketPushService.cleanupExpiredTaskMappings();
        return ApiResponse.success(null, "清理操作已执行");
    }
}
