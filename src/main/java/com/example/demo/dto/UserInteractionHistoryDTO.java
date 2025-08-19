package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserInteractionHistoryDTO {
    
    private Long userId;
    
    private String username;
    
    private String nickname;
    
    // 点赞的文章列表
    private List<ArticleBasicInfo> likedArticles;
    
    // 收藏的文章列表
    private List<ArticleBasicInfo> favoritedArticles;
    
    // 分享的文章列表
    private List<ArticleBasicInfo> sharedArticles;
    
    // 互动统计
    private UserInteractionStats interactionStats;
    
    @Data
    public static class ArticleBasicInfo {
        private Long articleId;
        private String title;
        private String coverImage;
        private String authorName;
        private LocalDateTime interactionTime;
        private String interactionType; // LIKE, FAVORITE, SHARE
        private String folderName; // 仅收藏时有值
        private String sharePlatform; // 仅分享时有值
    }
    
    @Data
    public static class UserInteractionStats {
        private Integer totalLikesGiven;
        private Integer totalFavorites;
        private Integer totalShares;
        private Integer totalLikesReceived;
        private Integer totalCommentsReceived;
        private LocalDateTime lastActiveTime;
    }
}

