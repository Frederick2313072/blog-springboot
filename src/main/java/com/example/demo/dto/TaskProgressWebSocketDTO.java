package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskProgressWebSocketDTO {
    
    /**
     * 任务ID
     */
    private String taskId;
    
    /**
     * 任务类型
     */
    private String taskType;
    
    /**
     * 任务状态
     */
    private String taskStatus;
    
    /**
     * 进度百分比
     */
    private Integer progressPercent;
    
    /**
     * 总项目数
     */
    private Integer totalCount;
    
    /**
     * 已处理数
     */
    private Integer processedCount;
    
    /**
     * 成功数
     */
    private Integer successCount;
    
    /**
     * 失败数
     */
    private Integer failureCount;
    
    /**
     * 当前操作
     */
    private String currentOperation;
    
    /**
     * 消息内容
     */
    private String message;
    
    /**
     * 错误消息
     */
    private String errorMessage;
    
    /**
     * 完成率
     */
    private Double completionRate;
    
    /**
     * 成功率
     */
    private Double successRate;
    
    /**
     * 预计剩余时间(毫秒)
     */
    private Long estimatedRemainingTimeMs;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 任务结果(完成时)
     */
    private Object taskResult;
    
    public TaskProgressWebSocketDTO() {
        this.updateTime = LocalDateTime.now();
    }
    
    public TaskProgressWebSocketDTO(String taskId, String taskType, String taskStatus) {
        this();
        this.taskId = taskId;
        this.taskType = taskType;
        this.taskStatus = taskStatus;
    }
    
    /**
     * 从AsyncTaskProgressDTO创建
     */
    public static TaskProgressWebSocketDTO from(AsyncTaskProgressDTO progressDTO) {
        TaskProgressWebSocketDTO dto = new TaskProgressWebSocketDTO();
        dto.setTaskId(progressDTO.getTaskId());
        dto.setTaskType(progressDTO.getTaskType());
        dto.setTaskStatus(progressDTO.getTaskStatus());
        dto.setProgressPercent(progressDTO.getProgressPercent());
        dto.setTotalCount(progressDTO.getTotalCount());
        dto.setProcessedCount(progressDTO.getProcessedCount());
        dto.setSuccessCount(progressDTO.getSuccessCount());
        dto.setFailureCount(progressDTO.getFailureCount());
        dto.setCurrentOperation(progressDTO.getCurrentOperation());
        dto.setMessage(progressDTO.getMessage());
        dto.setCompletionRate(progressDTO.getCompletionRate());
        dto.setSuccessRate(progressDTO.getSuccessRate());
        dto.setEstimatedRemainingTimeMs(progressDTO.getEstimatedRemainingTimeMs());
        dto.setUpdateTime(progressDTO.getLastUpdateTime());
        return dto;
    }
    
    /**
     * 创建任务创建消息
     */
    public static TaskProgressWebSocketDTO createTaskCreated(String taskId, String taskType, Integer totalCount) {
        TaskProgressWebSocketDTO dto = new TaskProgressWebSocketDTO(taskId, taskType, "PENDING");
        dto.setTotalCount(totalCount);
        dto.setProcessedCount(0);
        dto.setSuccessCount(0);
        dto.setFailureCount(0);
        dto.setProgressPercent(0);
        dto.setCompletionRate(0.0);
        dto.setMessage("任务已创建，等待执行");
        return dto;
    }
    
    /**
     * 创建任务开始消息
     */
    public static TaskProgressWebSocketDTO createTaskStarted(String taskId, String taskType) {
        TaskProgressWebSocketDTO dto = new TaskProgressWebSocketDTO(taskId, taskType, "RUNNING");
        dto.setProgressPercent(0);
        dto.setMessage("任务开始执行");
        dto.setCurrentOperation("准备中...");
        return dto;
    }
    
    /**
     * 创建任务完成消息
     */
    public static TaskProgressWebSocketDTO createTaskCompleted(String taskId, String taskType, Object taskResult) {
        TaskProgressWebSocketDTO dto = new TaskProgressWebSocketDTO(taskId, taskType, "COMPLETED");
        dto.setProgressPercent(100);
        dto.setCompletionRate(100.0);
        dto.setMessage("任务执行完成");
        dto.setCurrentOperation("已完成");
        dto.setTaskResult(taskResult);
        return dto;
    }
    
    /**
     * 创建任务失败消息
     */
    public static TaskProgressWebSocketDTO createTaskFailed(String taskId, String taskType, String errorMessage) {
        TaskProgressWebSocketDTO dto = new TaskProgressWebSocketDTO(taskId, taskType, "FAILED");
        dto.setMessage("任务执行失败");
        dto.setErrorMessage(errorMessage);
        dto.setCurrentOperation("执行失败");
        return dto;
    }
    
    /**
     * 获取格式化的预估剩余时间
     */
    public String getFormattedEstimatedRemainingTime() {
        if (estimatedRemainingTimeMs == null || estimatedRemainingTimeMs <= 0) {
            return "未知";
        }
        
        long seconds = estimatedRemainingTimeMs / 1000;
        if (seconds < 60) {
            return seconds + "秒";
        } else if (seconds < 3600) {
            return (seconds / 60) + "分钟";
        } else {
            return (seconds / 3600) + "小时";
        }
    }
}

