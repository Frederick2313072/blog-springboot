package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ArticleInteractionDTO {
    
    @NotNull(message = "文章ID不能为空")
    private Long articleId;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    // 用于收藏功能的收藏夹名称，可选
    private String folderName;
    
    // 用于分享功能的分享平台
    private String sharePlatform;
    
    // 操作类型：LIKE, UNLIKE, FAVORITE, UNFAVORITE, SHARE
    private String actionType;
}

