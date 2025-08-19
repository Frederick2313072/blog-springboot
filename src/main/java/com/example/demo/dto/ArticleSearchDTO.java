package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleSearchDTO {
    
    /**
     * 搜索关键词
     */
    @NotBlank(message = "搜索关键词不能为空")
    private String keyword;
    
    /**
     * 搜索类型：TITLE(标题), CONTENT(内容), TAG(标签), CATEGORY(分类), COMPREHENSIVE(综合)
     */
    private String searchType = "COMPREHENSIVE";
    
    /**
     * 分类ID筛选
     */
    private Long categoryId;
    
    /**
     * 标签ID列表筛选
     */
    private List<Long> tagIds;
    
    /**
     * 作者ID筛选
     */
    private Long authorId;
    
    /**
     * 文章状态筛选
     */
    private String status;
    
    /**
     * 创建时间范围 - 开始时间
     */
    private LocalDateTime createTimeStart;
    
    /**
     * 创建时间范围 - 结束时间
     */
    private LocalDateTime createTimeEnd;
    
    /**
     * 最小浏览量
     */
    private Integer minViewCount;
    
    /**
     * 最小点赞数
     */
    private Integer minLikeCount;
    
    /**
     * 排序字段：relevance(相关度), createTime(创建时间), updateTime(更新时间), viewCount(浏览量), likeCount(点赞数)
     */
    private String orderBy = "relevance";
    
    /**
     * 排序方向：asc(升序), desc(降序)
     */
    private String orderDirection = "desc";
    
    /**
     * 分页页码
     */
    @Min(value = 1, message = "页码必须大于0")
    private Long page = 1L;
    
    /**
     * 分页大小
     */
    @Min(value = 1, message = "分页大小必须大于0")
    private Long size = 10L;
    
    /**
     * 是否启用结果高亮
     */
    private Boolean highlight = true;
    
    /**
     * 是否记录搜索历史
     */
    private Boolean recordHistory = true;
    
    /**
     * 当前用户ID（用于记录搜索历史）
     */
    private Long currentUserId;
    
    /**
     * 用户IP地址
     */
    private String ipAddress;
    
    /**
     * 用户代理信息
     */
    private String userAgent;
}

