package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class ArticleInteractionStatsDTO {
    
    private Long articleId;
    
    private String articleTitle;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer favoriteCount;
    
    private Integer shareCount;
    
    private Integer commentCount;
    
    // 用户是否已点赞
    private Boolean isLiked;
    
    // 用户是否已收藏
    private Boolean isFavorited;
    
    // 最近的点赞者（用户昵称列表）
    private List<String> recentLikers;
    
    // 分享平台统计
    private Map<String, Integer> sharePlatformStats;
    
    // 最后互动时间
    private LocalDateTime lastInteractionTime;
    
    // 互动趋势（最近7天的数据）
    private Map<String, Integer> interactionTrend;
    
    public static ArticleInteractionStatsDTO create(Long articleId, String articleTitle) {
        ArticleInteractionStatsDTO dto = new ArticleInteractionStatsDTO();
        dto.setArticleId(articleId);
        dto.setArticleTitle(articleTitle);
        dto.setViewCount(0);
        dto.setLikeCount(0);
        dto.setFavoriteCount(0);
        dto.setShareCount(0);
        dto.setCommentCount(0);
        dto.setIsLiked(false);
        dto.setIsFavorited(false);
        return dto;
    }
}

