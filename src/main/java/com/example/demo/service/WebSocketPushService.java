package com.example.demo.service;

import com.example.demo.dto.WebSocketMessageDTO;
import com.example.demo.dto.TaskProgressWebSocketDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class WebSocketPushService {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    // 存储用户连接会话信息
    private final Map<Long, Set<String>> userSessions = new ConcurrentHashMap<>();
    
    // 存储任务与用户的对应关系
    private final Map<String, Long> taskUserMapping = new ConcurrentHashMap<>();
    
    public WebSocketPushService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }
    
    /**
     * 向指定用户推送消息
     */
    public void pushToUser(Long userId, String messageType, Object content) {
        if (userId == null) {
            log.warn("尝试向null用户推送消息: messageType={}", messageType);
            return;
        }
        
        WebSocketMessageDTO message = new WebSocketMessageDTO(messageType, content, userId);
        message.setMessageId(UUID.randomUUID().toString());
        
        // 向用户的个人队列发送消息
        String destination = "/user/" + userId + "/queue/messages";
        messagingTemplate.convertAndSend(destination, message);
        
        log.debug("向用户{}推送消息: messageType={}, destination={}", userId, messageType, destination);
    }
    
    /**
     * 向所有用户广播消息
     */
    public void broadcast(String messageType, Object content) {
        WebSocketMessageDTO message = new WebSocketMessageDTO(messageType, content);
        message.setMessageId(UUID.randomUUID().toString());
        
        // 向主题发送广播消息
        String destination = "/topic/broadcast";
        messagingTemplate.convertAndSend(destination, message);
        
        log.debug("广播消息: messageType={}, destination={}", messageType, destination);
    }
    
    /**
     * 推送任务创建通知
     */
    public void pushTaskCreated(String taskId, String taskType, Long userId, Integer totalCount) {
        TaskProgressWebSocketDTO progressDTO = TaskProgressWebSocketDTO.createTaskCreated(taskId, taskType, totalCount);
        
        // 记录任务与用户的对应关系
        taskUserMapping.put(taskId, userId);
        
        // 推送给任务创建者
        pushToUser(userId, WebSocketMessageDTO.MessageType.TASK_CREATED, progressDTO);
        
        log.info("推送任务创建通知: taskId={}, userId={}, totalCount={}", taskId, userId, totalCount);
    }
    
    /**
     * 推送任务开始通知
     */
    public void pushTaskStarted(String taskId, String taskType) {
        Long userId = taskUserMapping.get(taskId);
        if (userId == null) {
            log.warn("未找到任务对应的用户: taskId={}", taskId);
            return;
        }
        
        TaskProgressWebSocketDTO progressDTO = TaskProgressWebSocketDTO.createTaskStarted(taskId, taskType);
        pushToUser(userId, WebSocketMessageDTO.MessageType.TASK_STARTED, progressDTO);
        
        log.info("推送任务开始通知: taskId={}, userId={}", taskId, userId);
    }
    
    /**
     * 推送任务进度更新
     */
    public void pushTaskProgress(String taskId, TaskProgressWebSocketDTO progressDTO) {
        Long userId = taskUserMapping.get(taskId);
        if (userId == null) {
            log.warn("未找到任务对应的用户: taskId={}", taskId);
            return;
        }
        
        pushToUser(userId, WebSocketMessageDTO.MessageType.TASK_PROGRESS, progressDTO);
        
        log.debug("推送任务进度更新: taskId={}, userId={}, progress={}%", 
                taskId, userId, progressDTO.getProgressPercent());
    }
    
    /**
     * 推送任务完成通知
     */
    public void pushTaskCompleted(String taskId, String taskType, Object taskResult) {
        Long userId = taskUserMapping.get(taskId);
        if (userId == null) {
            log.warn("未找到任务对应的用户: taskId={}", taskId);
            return;
        }
        
        TaskProgressWebSocketDTO progressDTO = TaskProgressWebSocketDTO.createTaskCompleted(taskId, taskType, taskResult);
        pushToUser(userId, WebSocketMessageDTO.MessageType.TASK_COMPLETED, progressDTO);
        
        // 任务完成后清理映射关系
        taskUserMapping.remove(taskId);
        
        log.info("推送任务完成通知: taskId={}, userId={}", taskId, userId);
    }
    
    /**
     * 推送任务失败通知
     */
    public void pushTaskFailed(String taskId, String taskType, String errorMessage) {
        Long userId = taskUserMapping.get(taskId);
        if (userId == null) {
            log.warn("未找到任务对应的用户: taskId={}", taskId);
            return;
        }
        
        TaskProgressWebSocketDTO progressDTO = TaskProgressWebSocketDTO.createTaskFailed(taskId, taskType, errorMessage);
        pushToUser(userId, WebSocketMessageDTO.MessageType.TASK_FAILED, progressDTO);
        
        // 任务失败后清理映射关系
        taskUserMapping.remove(taskId);
        
        log.info("推送任务失败通知: taskId={}, userId={}, error={}", taskId, userId, errorMessage);
    }
    
    /**
     * 推送任务取消通知
     */
    public void pushTaskCancelled(String taskId, String taskType, Long userId) {
        TaskProgressWebSocketDTO progressDTO = new TaskProgressWebSocketDTO(taskId, taskType, "CANCELLED");
        progressDTO.setMessage("任务已被取消");
        progressDTO.setCurrentOperation("已取消");
        
        pushToUser(userId, WebSocketMessageDTO.MessageType.TASK_CANCELLED, progressDTO);
        
        // 任务取消后清理映射关系
        taskUserMapping.remove(taskId);
        
        log.info("推送任务取消通知: taskId={}, userId={}", taskId, userId);
    }
    
    /**
     * 推送系统通知
     */
    public void pushSystemNotification(Long userId, String title, String content) {
        Map<String, Object> notification = Map.of(
            "title", title,
            "content", content,
            "timestamp", System.currentTimeMillis()
        );
        
        if (userId != null) {
            pushToUser(userId, WebSocketMessageDTO.MessageType.SYSTEM_NOTIFICATION, notification);
        } else {
            broadcast(WebSocketMessageDTO.MessageType.SYSTEM_NOTIFICATION, notification);
        }
        
        log.info("推送系统通知: userId={}, title={}", userId, title);
    }
    
    /**
     * 发送心跳消息
     */
    public void sendHeartbeat() {
        Map<String, Object> heartbeat = Map.of(
            "timestamp", System.currentTimeMillis(),
            "serverTime", java.time.LocalDateTime.now().toString()
        );
        
        broadcast(WebSocketMessageDTO.MessageType.HEARTBEAT, heartbeat);
        
        log.debug("发送心跳消息");
    }
    
    /**
     * 注册用户会话
     */
    public void registerUserSession(Long userId, String sessionId) {
        userSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(sessionId);
        log.info("用户会话注册: userId={}, sessionId={}", userId, sessionId);
    }
    
    /**
     * 移除用户会话
     */
    public void removeUserSession(Long userId, String sessionId) {
        Set<String> sessions = userSessions.get(userId);
        if (sessions != null) {
            sessions.remove(sessionId);
            if (sessions.isEmpty()) {
                userSessions.remove(userId);
            }
        }
        log.info("用户会话移除: userId={}, sessionId={}", userId, sessionId);
    }
    
    /**
     * 获取用户连接数
     */
    public int getUserConnectionCount(Long userId) {
        Set<String> sessions = userSessions.get(userId);
        return sessions != null ? sessions.size() : 0;
    }
    
    /**
     * 获取在线用户数
     */
    public int getOnlineUserCount() {
        return userSessions.size();
    }
    
    /**
     * 获取总连接数
     */
    public int getTotalConnectionCount() {
        return userSessions.values().stream()
                .mapToInt(Set::size)
                .sum();
    }
    
    /**
     * 清理过期的任务映射（定期清理）
     */
    public void cleanupExpiredTaskMappings() {
        // 这里可以实现清理逻辑，比如清理长时间没有更新的任务映射
        // 暂时保持简单实现
        log.debug("清理过期任务映射，当前任务数量: {}", taskUserMapping.size());
    }
}

