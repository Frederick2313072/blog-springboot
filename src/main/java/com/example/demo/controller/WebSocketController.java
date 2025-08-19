package com.example.demo.controller;

import com.example.demo.dto.WebSocketMessageDTO;
import com.example.demo.service.WebSocketPushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@Slf4j
@Controller
public class WebSocketController {
    
    private final WebSocketPushService webSocketPushService;
    
    public WebSocketController(WebSocketPushService webSocketPushService) {
        this.webSocketPushService = webSocketPushService;
    }
    
    /**
     * 处理客户端连接认证
     */
    @MessageMapping("/authenticate")
    @SendToUser("/queue/auth-result")
    public WebSocketMessageDTO authenticate(@Payload Map<String, Object> payload, 
                                          SimpMessageHeaderAccessor headerAccessor,
                                          Principal principal) {
        try {
            // 从payload中获取用户ID和token
            Object userIdObj = payload.get("userId");
            String token = (String) payload.get("token");
            
            if (userIdObj == null || token == null) {
                log.warn("WebSocket认证失败: userId或token为空");
                return new WebSocketMessageDTO("AUTH_FAILED", Map.of(
                    "success", false,
                    "message", "缺少用户ID或认证token"
                ));
            }
            
            Long userId = Long.valueOf(userIdObj.toString());
            
            // 这里可以添加token验证逻辑
            // 简化处理，假设token有效
            
            // 将用户ID保存到会话属性中
            headerAccessor.getSessionAttributes().put("userId", userId);
            
            // 注册用户会话
            String sessionId = headerAccessor.getSessionId();
            webSocketPushService.registerUserSession(userId, sessionId);
            
            log.info("WebSocket用户认证成功: userId={}, sessionId={}", userId, sessionId);
            
            return new WebSocketMessageDTO(WebSocketMessageDTO.MessageType.CONNECTION_ESTABLISHED, Map.of(
                "success", true,
                "message", "认证成功",
                "userId", userId,
                "sessionId", sessionId
            ));
            
        } catch (Exception e) {
            log.error("WebSocket认证处理异常", e);
            return new WebSocketMessageDTO("AUTH_FAILED", Map.of(
                "success", false,
                "message", "认证处理异常: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 处理客户端心跳
     */
    @MessageMapping("/heartbeat")
    @SendToUser("/queue/heartbeat")
    public WebSocketMessageDTO heartbeat(@Payload Map<String, Object> payload,
                                       SimpMessageHeaderAccessor headerAccessor) {
        Long userId = (Long) headerAccessor.getSessionAttributes().get("userId");
        String sessionId = headerAccessor.getSessionId();
        
        log.debug("收到心跳消息: userId={}, sessionId={}", userId, sessionId);
        
        return new WebSocketMessageDTO(WebSocketMessageDTO.MessageType.HEARTBEAT, Map.of(
            "timestamp", System.currentTimeMillis(),
            "serverTime", java.time.LocalDateTime.now().toString(),
            "userId", userId,
            "sessionId", sessionId
        ));
    }
    
    /**
     * 处理客户端订阅任务进度
     */
    @MessageMapping("/subscribe-task")
    @SendToUser("/queue/subscription-result")
    public WebSocketMessageDTO subscribeTask(@Payload Map<String, Object> payload,
                                           SimpMessageHeaderAccessor headerAccessor) {
        try {
            Long userId = (Long) headerAccessor.getSessionAttributes().get("userId");
            String taskId = (String) payload.get("taskId");
            
            if (userId == null) {
                return new WebSocketMessageDTO("SUBSCRIPTION_FAILED", Map.of(
                    "success", false,
                    "message", "用户未认证"
                ));
            }
            
            if (taskId == null) {
                return new WebSocketMessageDTO("SUBSCRIPTION_FAILED", Map.of(
                    "success", false,
                    "message", "任务ID不能为空"
                ));
            }
            
            log.info("用户订阅任务进度: userId={}, taskId={}", userId, taskId);
            
            return new WebSocketMessageDTO("SUBSCRIPTION_SUCCESS", Map.of(
                "success", true,
                "message", "任务进度订阅成功",
                "taskId", taskId,
                "userId", userId
            ));
            
        } catch (Exception e) {
            log.error("订阅任务进度处理异常", e);
            return new WebSocketMessageDTO("SUBSCRIPTION_FAILED", Map.of(
                "success", false,
                "message", "订阅处理异常: " + e.getMessage()
            ));
        }
    }
}

