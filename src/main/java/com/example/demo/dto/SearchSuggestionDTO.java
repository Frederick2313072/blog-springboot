package com.example.demo.dto;

import lombok.Data;
import java.util.List;

@Data
public class SearchSuggestionDTO {
    
    /**
     * 热门搜索词
     */
    private List<HotKeywordDTO> hotKeywords;
    
    /**
     * 搜索建议（基于输入的自动补全）
     */
    private List<String> autoComplete;
    
    /**
     * 相关搜索词
     */
    private List<String> relatedKeywords;
    
    /**
     * 用户搜索历史
     */
    private List<String> userHistory;
    
    /**
     * 热门标签
     */
    private List<String> popularTags;
    
    /**
     * 热门分类
     */
    private List<String> popularCategories;
    
    @Data
    public static class HotKeywordDTO {
        private String keyword;
        private Integer searchCount;
        private String displayText;
        
        public HotKeywordDTO(String keyword, Integer searchCount) {
            this.keyword = keyword;
            this.searchCount = searchCount;
            this.displayText = keyword;
        }
    }
}

