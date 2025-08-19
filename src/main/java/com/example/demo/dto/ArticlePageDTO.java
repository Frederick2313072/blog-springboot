package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

/**
 * 文章分页查询DTO
 */
@Data
public class ArticlePageDTO {
    
    /**
     * 页码，从1开始
     */
    @Min(value = 1, message = "页码必须大于0")
    private Long page = 1L;
    
    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 100, message = "每页大小不能超过100")
    private Long size = 10L;
    
    /**
     * 关键词搜索（标题、内容）
     */
    private String keyword;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 作者ID
     */
    private Long authorId;
    
    /**
     * 文章状态
     */
    private String status;
    
    /**
     * 排序字段：createTime, updateTime, viewCount, likeCount
     */
    private String orderBy = "createTime";
    
    /**
     * 排序方向：asc, desc
     */
    private String orderDirection = "desc";
}

