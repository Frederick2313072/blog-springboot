package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AsyncTaskProgressDTO {
    
    private String taskId;
    
    private String taskType;
    
    private String taskStatus;
    
    private Integer progressPercent;
    
    private Integer totalCount;
    
    private Integer processedCount;
    
    private Integer successCount;
    
    private Integer failureCount;
    
    private String currentOperation;
    
    private LocalDateTime lastUpdateTime;
    
    private Double completionRate;
    
    private Long estimatedRemainingTimeMs;
    
    private String message;
    
    public AsyncTaskProgressDTO() {
        this.lastUpdateTime = LocalDateTime.now();
    }
    
    public AsyncTaskProgressDTO(String taskId, String taskType, String taskStatus) {
        this();
        this.taskId = taskId;
        this.taskType = taskType;
        this.taskStatus = taskStatus;
    }
    
    /**
     * 更新进度
     */
    public void updateProgress(int processed, int total, int success, int failure) {
        this.processedCount = processed;
        this.totalCount = total;
        this.successCount = success;
        this.failureCount = failure;
        
        // 计算进度百分比
        if (total > 0) {
            this.progressPercent = (int) ((double) processed / total * 100);
            this.completionRate = (double) processed / total * 100;
        } else {
            this.progressPercent = 0;
            this.completionRate = 0.0;
        }
        
        this.lastUpdateTime = LocalDateTime.now();
    }
    
    /**
     * 设置当前操作
     */
    public void setCurrentOperation(String operation) {
        this.currentOperation = operation;
        this.lastUpdateTime = LocalDateTime.now();
    }
    
    /**
     * 设置消息
     */
    public void setMessage(String message) {
        this.message = message;
        this.lastUpdateTime = LocalDateTime.now();
    }
    
    /**
     * 标记任务完成
     */
    public void markCompleted() {
        this.taskStatus = "COMPLETED";
        this.progressPercent = 100;
        this.completionRate = 100.0;
        this.currentOperation = "任务完成";
        this.lastUpdateTime = LocalDateTime.now();
    }
    
    /**
     * 标记任务失败
     */
    public void markFailed(String errorMessage) {
        this.taskStatus = "FAILED";
        this.message = errorMessage;
        this.currentOperation = "任务失败";
        this.lastUpdateTime = LocalDateTime.now();
    }
    
    /**
     * 获取成功率
     */
    public Double getSuccessRate() {
        if (processedCount == null || processedCount == 0) {
            return 0.0;
        }
        return (double) (successCount != null ? successCount : 0) / processedCount * 100;
    }
    
    /**
     * 获取失败率
     */
    public Double getFailureRate() {
        if (processedCount == null || processedCount == 0) {
            return 0.0;
        }
        return (double) (failureCount != null ? failureCount : 0) / processedCount * 100;
    }
    
    /**
     * 是否正在运行
     */
    public boolean isRunning() {
        return "RUNNING".equals(taskStatus);
    }
    
    /**
     * 是否已完成
     */
    public boolean isCompleted() {
        return "COMPLETED".equals(taskStatus);
    }
    
    /**
     * 是否失败
     */
    public boolean isFailed() {
        return "FAILED".equals(taskStatus);
    }
    
    /**
     * 是否已取消
     */
    public boolean isCancelled() {
        return "CANCELLED".equals(taskStatus);
    }
}

