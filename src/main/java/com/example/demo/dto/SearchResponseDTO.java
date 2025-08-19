package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class SearchResponseDTO {
    
    /**
     * 搜索结果列表
     */
    private List<ArticleSearchResultDTO> results;
    
    /**
     * 分页信息
     */
    private PageResponse<ArticleSearchResultDTO> pageInfo;
    
    /**
     * 搜索关键词
     */
    private String keyword;
    
    /**
     * 搜索类型
     */
    private String searchType;
    
    /**
     * 搜索结果总数
     */
    private Long totalCount;
    
    /**
     * 搜索耗时（毫秒）
     */
    private Long searchTimeMs;
    
    /**
     * 搜索时间
     */
    private LocalDateTime searchTime;
    
    /**
     * 是否有更多结果
     */
    private Boolean hasMore;
    
    /**
     * 相关搜索建议
     */
    private List<String> suggestions;
    
    /**
     * 搜索统计信息
     */
    private Map<String, Object> statistics;
    
    /**
     * 分类统计（每个分类的文章数量）
     */
    private Map<String, Long> categoryStats;
    
    /**
     * 标签统计（每个标签的文章数量）
     */
    private Map<String, Long> tagStats;
    
    /**
     * 按时间分组统计（年月的文章数量）
     */
    private Map<String, Long> timeStats;
    
    public SearchResponseDTO() {
        this.searchTime = LocalDateTime.now();
    }
    
    public SearchResponseDTO(String keyword, String searchType) {
        this();
        this.keyword = keyword;
        this.searchType = searchType;
    }
    
    /**
     * 设置分页结果信息
     */
    public void setPageInfo(PageResponse<ArticleSearchResultDTO> pageInfo) {
        this.pageInfo = pageInfo;
        this.results = pageInfo.getRecords();
        this.totalCount = pageInfo.getTotal();
        this.hasMore = pageInfo.getHasNext();
    }
    
    /**
     * 获取搜索摘要信息
     */
    public String getSearchSummary() {
        if (totalCount == null) {
            return "搜索完成";
        }
        
        if (totalCount == 0) {
            return String.format("未找到关于 \"%s\" 的相关文章", keyword);
        }
        
        String timeInfo = searchTimeMs != null ? String.format("（耗时 %d ms）", searchTimeMs) : "";
        return String.format("找到 %d 篇关于 \"%s\" 的文章%s", totalCount, keyword, timeInfo);
    }
    
    /**
     * 添加统计信息
     */
    public void addStatistic(String key, Object value) {
        if (statistics == null) {
            statistics = new java.util.HashMap<>();
        }
        statistics.put(key, value);
    }
    
    /**
     * 是否为空结果
     */
    public boolean isEmpty() {
        return results == null || results.isEmpty();
    }
}
