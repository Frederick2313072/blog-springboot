package com.example.demo.dto;

import com.example.demo.entity.AsyncTask;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AsyncTaskResponseDTO {
    
    private Long id;
    
    private String taskId;
    
    private String taskType;
    
    private String taskStatus;
    
    private Integer progressPercent;
    
    private Integer totalCount;
    
    private Integer processedCount;
    
    private Integer successCount;
    
    private Integer failureCount;
    
    private Long userId;
    
    private String taskParams;
    
    private String taskResult;
    
    private String errorMessage;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    /**
     * 任务执行时长（毫秒）
     */
    private Long executionTimeMs;
    
    /**
     * 任务状态描述
     */
    private String statusDescription;
    
    /**
     * 完成率（百分比）
     */
    private Double completionRate;
    
    /**
     * 预计剩余时间（毫秒）
     */
    private Long estimatedRemainingTimeMs;
    
    public static AsyncTaskResponseDTO from(AsyncTask asyncTask) {
        AsyncTaskResponseDTO dto = new AsyncTaskResponseDTO();
        dto.setId(asyncTask.getId());
        dto.setTaskId(asyncTask.getTaskId());
        dto.setTaskType(asyncTask.getTaskType());
        dto.setTaskStatus(asyncTask.getTaskStatus());
        dto.setProgressPercent(asyncTask.getProgressPercent());
        dto.setTotalCount(asyncTask.getTotalCount());
        dto.setProcessedCount(asyncTask.getProcessedCount());
        dto.setSuccessCount(asyncTask.getSuccessCount());
        dto.setFailureCount(asyncTask.getFailureCount());
        dto.setUserId(asyncTask.getUserId());
        dto.setTaskParams(asyncTask.getTaskParams());
        dto.setTaskResult(asyncTask.getTaskResult());
        dto.setErrorMessage(asyncTask.getErrorMessage());
        dto.setStartTime(asyncTask.getStartTime());
        dto.setEndTime(asyncTask.getEndTime());
        dto.setCreateTime(asyncTask.getCreateTime());
        dto.setUpdateTime(asyncTask.getUpdateTime());
        
        // 计算额外信息
        dto.calculateAdditionalInfo();
        
        return dto;
    }
    
    private void calculateAdditionalInfo() {
        // 计算执行时长
        if (startTime != null && endTime != null) {
            this.executionTimeMs = java.time.Duration.between(startTime, endTime).toMillis();
        } else if (startTime != null) {
            this.executionTimeMs = java.time.Duration.between(startTime, LocalDateTime.now()).toMillis();
        }
        
        // 设置状态描述
        this.statusDescription = getStatusDescription(taskStatus);
        
        // 计算完成率
        if (totalCount != null && totalCount > 0) {
            this.completionRate = (double) (processedCount != null ? processedCount : 0) / totalCount * 100;
        } else {
            this.completionRate = 0.0;
        }
        
        // 预估剩余时间
        if (progressPercent != null && progressPercent > 0 && progressPercent < 100 && executionTimeMs != null) {
            double avgTimePerPercent = (double) executionTimeMs / progressPercent;
            this.estimatedRemainingTimeMs = (long) (avgTimePerPercent * (100 - progressPercent));
        }
    }
    
    private String getStatusDescription(String status) {
        return switch (status) {
            case "PENDING" -> "等待执行";
            case "RUNNING" -> "执行中";
            case "COMPLETED" -> "已完成";
            case "FAILED" -> "执行失败";
            case "CANCELLED" -> "已取消";
            default -> "未知状态";
        };
    }
    
    /**
     * 获取格式化的执行时间
     */
    public String getFormattedExecutionTime() {
        if (executionTimeMs == null) {
            return "未开始";
        }
        
        long seconds = executionTimeMs / 1000;
        if (seconds < 60) {
            return seconds + "秒";
        } else if (seconds < 3600) {
            return (seconds / 60) + "分" + (seconds % 60) + "秒";
        } else {
            long hours = seconds / 3600;
            long minutes = (seconds % 3600) / 60;
            return hours + "小时" + minutes + "分钟";
        }
    }
    
    /**
     * 获取格式化的预计剩余时间
     */
    public String getFormattedEstimatedRemainingTime() {
        if (estimatedRemainingTimeMs == null) {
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

