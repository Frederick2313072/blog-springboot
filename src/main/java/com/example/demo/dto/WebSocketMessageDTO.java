package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WebSocketMessageDTO {
    
    /**
     * 消息类型
     */
    private String messageType;
    
    /**
     * 消息内容
     */
    private Object content;
    
    /**
     * 目标用户ID（用于点对点消息）
     */
    private Long targetUserId;
    
    /**
     * 发送时间
     */
    private LocalDateTime sendTime;
    
    /**
     * 消息ID
     */
    private String messageId;
    
    public WebSocketMessageDTO() {
        this.sendTime = LocalDateTime.now();
    }
    
    public WebSocketMessageDTO(String messageType, Object content) {
        this();
        this.messageType = messageType;
        this.content = content;
    }
    
    public WebSocketMessageDTO(String messageType, Object content, Long targetUserId) {
        this();
        this.messageType = messageType;
        this.content = content;
        this.targetUserId = targetUserId;
    }
    
    /**
     * 消息类型常量
     */
    public static class MessageType {
        // 任务相关消息
        public static final String TASK_CREATED = "TASK_CREATED";           // 任务创建
        public static final String TASK_STARTED = "TASK_STARTED";           // 任务开始
        public static final String TASK_PROGRESS = "TASK_PROGRESS";         // 任务进度更新
        public static final String TASK_COMPLETED = "TASK_COMPLETED";       // 任务完成
        public static final String TASK_FAILED = "TASK_FAILED";             // 任务失败
        public static final String TASK_CANCELLED = "TASK_CANCELLED";       // 任务取消
        
        // 系统通知
        public static final String SYSTEM_NOTIFICATION = "SYSTEM_NOTIFICATION"; // 系统通知
        public static final String USER_MESSAGE = "USER_MESSAGE";           // 用户消息
        
        // 连接状态
        public static final String CONNECTION_ESTABLISHED = "CONNECTION_ESTABLISHED"; // 连接建立
        public static final String HEARTBEAT = "HEARTBEAT";                 // 心跳
    }
}

