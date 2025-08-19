package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BatchOperationStatsDTO {
    
    /**
     * 活跃文件数量
     */
    private Long activeFileCount = 0L;
    
    /**
     * 已删除文件数量
     */
    private Long deletedFileCount = 0L;
    
    /**
     * 已禁用文件数量
     */
    private Long disabledFileCount = 0L;
    
    /**
     * 总文件数量
     */
    private Long totalFileCount = 0L;
    
    /**
     * 总文件大小（字节）
     */
    private Long totalFileSize = 0L;
    
    /**
     * 今日上传文件数量
     */
    private Long todayUploadCount = 0L;
    
    /**
     * 本月上传文件数量
     */
    private Long monthUploadCount = 0L;
    
    /**
     * 统计时间
     */
    private LocalDateTime statsTime;
    
    /**
     * 统计的用户ID（如果按用户统计）
     */
    private Long userId;
    
    /**
     * 统计的业务类型（如果按业务类型统计）
     */
    private String businessType;
    
    public BatchOperationStatsDTO() {
        this.statsTime = LocalDateTime.now();
    }
    
    /**
     * 获取活跃文件占比
     */
    public Double getActiveFileRatio() {
        if (totalFileCount == 0) {
            return 0.0;
        }
        return (double) activeFileCount / totalFileCount * 100;
    }
    
    /**
     * 获取已删除文件占比
     */
    public Double getDeletedFileRatio() {
        if (totalFileCount == 0) {
            return 0.0;
        }
        return (double) deletedFileCount / totalFileCount * 100;
    }
    
    /**
     * 获取已禁用文件占比
     */
    public Double getDisabledFileRatio() {
        if (totalFileCount == 0) {
            return 0.0;
        }
        return (double) disabledFileCount / totalFileCount * 100;
    }
    
    /**
     * 格式化文件大小
     */
    public String getFormattedTotalFileSize() {
        return formatFileSize(totalFileSize);
    }
    
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024 * 1024));
        }
    }
}

