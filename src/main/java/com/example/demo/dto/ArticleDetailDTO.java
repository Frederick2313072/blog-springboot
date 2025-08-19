package com.example.demo.dto;

import com.example.demo.entity.Article;
import com.example.demo.entity.Category;
import com.example.demo.entity.Tag;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleDetailDTO {
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String coverImage;
    private Long authorId;
    private Long categoryId;
    private String status;
    private Integer viewCount;
    private Integer likeCount;
    private Integer favoriteCount;
    private Integer shareCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    /**
     * 分类信息
     */
    private Category category;
    
    /**
     * 标签列表
     */
    private List<Tag> tags;
    
    public static ArticleDetailDTO from(Article article, Category category, List<Tag> tags) {
        ArticleDetailDTO dto = new ArticleDetailDTO();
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
        dto.setFavoriteCount(article.getFavoriteCount());
        dto.setShareCount(article.getShareCount());
        dto.setCreateTime(article.getCreateTime());
        dto.setUpdateTime(article.getUpdateTime());
        dto.setCategory(category);
        dto.setTags(tags);
        return dto;
    }
}
