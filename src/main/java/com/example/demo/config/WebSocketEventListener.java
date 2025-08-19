package com.example.demo.config;

import com.example.demo.service.WebSocketPushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Slf4j
@Component
public class WebSocketEventListener {
    
    private final WebSocketPushService webSocketPushService;
    
    public WebSocketEventListener(WebSocketPushService webSocketPushService) {
        this.webSocketPushService = webSocketPushService;
    }
    
    /**
     * 处理WebSocket连接建立事件
     */
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        log.info("WebSocket连接建立: sessionId={}", sessionId);
        
        // 这里可以进行额外的连接处理逻辑
        // 例如记录连接统计、发送欢迎消息等
    }
    
    /**
     * 处理WebSocket连接断开事件
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        // 从会话属性中获取用户ID
        Long userId = (Long) headerAccessor.getSessionAttributes().get("userId");
        
        log.info("WebSocket连接断开: sessionId={}, userId={}", sessionId, userId);
        
        // 清理用户会话
        if (userId != null) {
            webSocketPushService.removeUserSession(userId, sessionId);
            log.info("清理用户会话: userId={}, sessionId={}", userId, sessionId);
        }
        
        // 这里可以进行额外的断开处理逻辑
        // 例如更新连接统计、清理资源等
    }
}

