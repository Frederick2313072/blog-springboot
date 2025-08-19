package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class UserStatsDTO {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 文章统计
     */
    private Integer articleCount;
    private Integer publishedArticleCount;
    private Integer draftArticleCount;
    private Integer totalArticleViews;
    private Integer totalArticleLikes;
    
    /**
     * 评论统计
     */
    private Integer commentCount;
    private Integer receivedCommentCount;
    private Integer commentLikeCount;
    
    /**
     * 文件统计
     */
    private Integer uploadedFileCount;
    private Long totalFileSize;
    
    /**
     * 登录统计
     */
    private Integer totalLogins;
    private LocalDateTime lastLoginTime;
    private String lastLoginIp;
    private Integer uniqueLoginIps;
    private Integer uniqueLoginDevices;
    private Long avgSessionDuration;
    
    /**
     * 搜索统计
     */
    private Integer searchCount;
    private List<String> recentSearchKeywords;
    
    /**
     * 活跃度统计
     */
    private Integer activeDays; // 活跃天数
    private Double activityScore; // 活跃度评分
    
    /**
     * 最近活动
     */
    private List<Map<String, Object>> recentActivities;
    
    /**
     * 成就统计
     */
    private List<String> achievements;
    
    /**
     * 月度统计
     */
    private Map<String, Integer> monthlyStats; // 按月份的活动统计
    
    /**
     * 等级信息
     */
    private Integer userLevel;
    private Integer currentExp;
    private Integer nextLevelExp;
    
    /**
     * 计算资料完整度
     */
    public Integer getProfileCompleteness() {
        // 这里可以根据用户信息计算完整度
        return 0;
    }
    
    /**
     * 获取格式化的文件大小
     */
    public String getFormattedTotalFileSize() {
        if (totalFileSize == null) {
            return "0 B";
        }
        
        if (totalFileSize < 1024) {
            return totalFileSize + " B";
        } else if (totalFileSize < 1024 * 1024) {
            return String.format("%.1f KB", totalFileSize / 1024.0);
        } else if (totalFileSize < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", totalFileSize / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", totalFileSize / (1024.0 * 1024.0 * 1024.0));
        }
    }
    
    /**
     * 获取格式化的平均会话时长
     */
    public String getFormattedAvgSessionDuration() {
        if (avgSessionDuration == null || avgSessionDuration == 0) {
            return "0 分钟";
        }
        
        long hours = avgSessionDuration / 3600;
        long minutes = (avgSessionDuration % 3600) / 60;
        
        if (hours > 0) {
            return String.format("%d 小时 %d 分钟", hours, minutes);
        } else {
            return String.format("%d 分钟", minutes);
        }
    }
    
    /**
     * 获取活跃度等级
     */
    public String getActivityLevel() {
        if (activityScore == null) {
            return "新手";
        }
        
        if (activityScore >= 90) return "超级活跃";
        if (activityScore >= 70) return "非常活跃";
        if (activityScore >= 50) return "活跃";
        if (activityScore >= 30) return "一般活跃";
        return "不太活跃";
    }
    
    /**
     * 获取等级进度百分比
     */
    public Integer getLevelProgress() {
        if (currentExp == null || nextLevelExp == null || nextLevelExp == 0) {
            return 0;
        }
        
        return (currentExp * 100) / nextLevelExp;
    }
}

