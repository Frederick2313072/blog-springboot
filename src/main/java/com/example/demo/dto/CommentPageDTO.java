package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Data
public class CommentPageDTO {
    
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
     * 文章ID（可选）
     */
    private Long articleId;
    
    /**
     * 用户ID（可选）
     */
    private Long userId;
    
    /**
     * 评论状态筛选
     */
    private String status;
    
    /**
     * 只查询顶级评论（parent_id为null）
     */
    private Boolean topLevelOnly = false;
    
    /**
     * 排序字段：createTime, likeCount
     */
    private String orderBy = "createTime";
    
    /**
     * 排序方向：asc, desc
     */
    private String orderDirection = "desc";
}

