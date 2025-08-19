package com.example.demo.dto;

import com.example.demo.entity.Article;
import com.example.demo.entity.Category;
import com.example.demo.entity.Tag;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleSearchResultDTO {
    
    private Long id;
    
    private String title;
    
    private String summary;
    
    private String content;
    
    private String coverImage;
    
    private Long authorId;
    
    private String authorName;
    
    private Long categoryId;
    
    private String categoryName;
    
    private String status;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    /**
     * 搜索相关度评分
     */
    private Double relevanceScore;
    
    /**
     * 高亮后的标题
     */
    private String highlightTitle;
    
    /**
     * 高亮后的摘要
     */
    private String highlightSummary;
    
    /**
     * 高亮后的内容片段
     */
    private String highlightContent;
    
    /**
     * 文章标签
     */
    private List<Tag> tags;
    
    /**
     * 匹配的搜索关键词
     */
    private List<String> matchedKeywords;
    
    /**
     * 从Article实体创建搜索结果DTO
     */
    public static ArticleSearchResultDTO from(Article article, Double relevanceScore) {
        ArticleSearchResultDTO dto = new ArticleSearchResultDTO();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setSummary(article.getSummary());
        dto.setContent(article.getContent());
        dto.setCoverImage(article.getCoverImage());
        dto.setAuthorId(article.getAuthorId());
        dto.setCategoryId(article.getCategoryId());
        dto.setStatus(article.getStatus());
        dto.setViewCount(article.getViewCount());
        dto.setLikeCount(article.getLikeCount());
        dto.setCreateTime(article.getCreateTime());
        dto.setUpdateTime(article.getUpdateTime());
        dto.setRelevanceScore(relevanceScore);
        
        return dto;
    }
    
    /**
     * 设置分类信息
     */
    public void setCategory(Category category) {
        if (category != null) {
            this.categoryName = category.getName();
        }
    }
    
    /**
     * 设置标签列表
     */
    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }
    
    /**
     * 生成内容预览（截取前200个字符）
     */
    public String getContentPreview() {
        if (content == null) {
            return null;
        }
        
        if (content.length() <= 200) {
            return content;
        }
        
        return content.substring(0, 200) + "...";
    }
    
    /**
     * 获取格式化的发布时间
     */
    public String getFormattedCreateTime() {
        if (createTime == null) {
            return null;
        }
        
        LocalDateTime now = LocalDateTime.now();
        java.time.Duration duration = java.time.Duration.between(createTime, now);
        
        long days = duration.toDays();
        if (days > 0) {
            return days + "天前";
        }
        
        long hours = duration.toHours();
        if (hours > 0) {
            return hours + "小时前";
        }
        
        long minutes = duration.toMinutes();
        if (minutes > 0) {
            return minutes + "分钟前";
        }
        
        return "刚刚";
    }
}

