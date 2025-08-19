package com.example.demo.service;

import com.example.demo.Mapper.ArticleSearchMapper;
import com.example.demo.Mapper.CategoryMapper;
import com.example.demo.Mapper.SearchHistoryMapper;
import com.example.demo.Mapper.SearchStatisticsMapper;
import com.example.demo.dto.*;
import com.example.demo.entity.Article;
import com.example.demo.entity.Category;
import com.example.demo.entity.SearchHistory;
import com.example.demo.entity.Tag;
import com.example.demo.util.SearchUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ArticleSearchService {
    
    private final ArticleSearchMapper articleSearchMapper;
    private final SearchHistoryMapper searchHistoryMapper;
    private final SearchStatisticsMapper searchStatisticsMapper;
    private final CategoryMapper categoryMapper;
    private final TagService tagService;
    
    public ArticleSearchService(ArticleSearchMapper articleSearchMapper,
                              SearchHistoryMapper searchHistoryMapper,
                              SearchStatisticsMapper searchStatisticsMapper,
                              CategoryMapper categoryMapper,
                              TagService tagService) {
        this.articleSearchMapper = articleSearchMapper;
        this.searchHistoryMapper = searchHistoryMapper;
        this.searchStatisticsMapper = searchStatisticsMapper;
        this.categoryMapper = categoryMapper;
        this.tagService = tagService;
    }
    
    /**
     * 综合搜索文章
     */
    public SearchResponseDTO searchArticles(ArticleSearchDTO searchDTO) {
        long startTime = System.currentTimeMillis();
        
        // 清理搜索关键词
        String cleanKeyword = SearchUtil.cleanKeyword(searchDTO.getKeyword());
        if (!SearchUtil.isValidKeyword(cleanKeyword)) {
            throw new IllegalArgumentException("搜索关键词无效");
        }
        
        SearchResponseDTO response = new SearchResponseDTO(cleanKeyword, searchDTO.getSearchType());
        
        try {
            // 根据搜索类型执行相应的搜索
            List<Map<String, Object>> searchResults;
            Long totalCount;
            
            Long offset = (searchDTO.getPage() - 1) * searchDTO.getSize();
            
            switch (searchDTO.getSearchType().toUpperCase()) {
                case "TITLE":
                    searchResults = articleSearchMapper.searchByTitle(cleanKeyword, offset, searchDTO.getSize());
                    totalCount = articleSearchMapper.searchByTitleCount(cleanKeyword);
                    break;
                case "CONTENT":
                    searchResults = articleSearchMapper.searchByContent(cleanKeyword, offset, searchDTO.getSize());
                    totalCount = articleSearchMapper.searchByContentCount(cleanKeyword);
                    break;
                case "TAG":
                    searchResults = articleSearchMapper.searchByTag(cleanKeyword, offset, searchDTO.getSize());
                    totalCount = articleSearchMapper.searchByTagCount(cleanKeyword);
                    break;
                case "CATEGORY":
                    searchResults = articleSearchMapper.searchByCategory(cleanKeyword, offset, searchDTO.getSize());
                    totalCount = articleSearchMapper.searchByCategoryCount(cleanKeyword);
                    break;
                case "COMPREHENSIVE":
                default:
                    searchResults = articleSearchMapper.fullTextSearch(cleanKeyword, offset, searchDTO.getSize());
                    totalCount = articleSearchMapper.fullTextSearchCount(cleanKeyword);
                    break;
            }
            
            // 转换搜索结果
            List<ArticleSearchResultDTO> articles = convertSearchResults(searchResults, cleanKeyword, searchDTO.getHighlight());
            
            // 构建分页响应
            PageResponse<ArticleSearchResultDTO> pageResponse = PageResponse.of(
                articles, totalCount, searchDTO.getPage(), searchDTO.getSize()
            );
            
            response.setPageInfo(pageResponse);
            
            // 添加搜索统计信息
            if ("COMPREHENSIVE".equals(searchDTO.getSearchType())) {
                addSearchStatistics(response, cleanKeyword);
            }
            
            // 记录搜索历史
            if (searchDTO.getRecordHistory()) {
                recordSearchHistory(searchDTO, cleanKeyword, totalCount.intValue());
            }
            
            long endTime = System.currentTimeMillis();
            response.setSearchTimeMs(endTime - startTime);
            
            log.info("搜索完成: 关键词={}, 类型={}, 结果数={}, 耗时={}ms", 
                    cleanKeyword, searchDTO.getSearchType(), totalCount, response.getSearchTimeMs());
            
            return response;
            
        } catch (Exception e) {
            log.error("搜索执行失败: keyword={}, type={}", cleanKeyword, searchDTO.getSearchType(), e);
            throw new RuntimeException("搜索执行失败: " + e.getMessage());
        }
    }
    
    /**
     * 转换搜索结果
     */
    private List<ArticleSearchResultDTO> convertSearchResults(List<Map<String, Object>> searchResults, 
                                                            String keyword, 
                                                            Boolean highlight) {
        List<ArticleSearchResultDTO> articles = new ArrayList<>();
        
        for (Map<String, Object> result : searchResults) {
            ArticleSearchResultDTO dto = new ArticleSearchResultDTO();
            
            // 基本信息
            dto.setId(((Number) result.get("id")).longValue());
            dto.setTitle((String) result.get("title"));
            dto.setSummary((String) result.get("summary"));
            dto.setContent((String) result.get("content"));
            dto.setCoverImage((String) result.get("cover_image"));
            dto.setAuthorId(((Number) result.get("author_id")).longValue());
            dto.setCategoryId(result.get("category_id") != null ? ((Number) result.get("category_id")).longValue() : null);
            dto.setStatus((String) result.get("status"));
            dto.setViewCount(result.get("view_count") != null ? ((Number) result.get("view_count")).intValue() : 0);
            dto.setLikeCount(result.get("like_count") != null ? ((Number) result.get("like_count")).intValue() : 0);
            dto.setCreateTime((LocalDateTime) result.get("create_time"));
            dto.setUpdateTime((LocalDateTime) result.get("update_time"));
            
            // 相关度评分
            Object relevanceScoreObj = result.get("relevance_score");
            if (relevanceScoreObj != null) {
                dto.setRelevanceScore(((Number) relevanceScoreObj).doubleValue());
            } else {
                dto.setRelevanceScore(SearchUtil.calculateRelevanceScore(dto.getTitle() + " " + dto.getContent(), keyword));
            }
            
            // 添加分类信息
            if (dto.getCategoryId() != null) {
                Category category = categoryMapper.selectById(dto.getCategoryId());
                dto.setCategory(category);
            }
            
            // 添加标签信息
            List<Tag> tags = tagService.findTagsByArticleId(dto.getId());
            dto.setTags(tags);
            
            // 高亮处理
            if (highlight != null && highlight) {
                dto.setHighlightTitle(SearchUtil.highlightKeyword(dto.getTitle(), keyword));
                dto.setHighlightSummary(SearchUtil.highlightKeyword(dto.getSummary(), keyword));
                dto.setHighlightContent(SearchUtil.highlightKeyword(
                    SearchUtil.extractContentFragment(dto.getContent(), keyword, 200), keyword));
            }
            
            // 匹配的关键词
            List<String> matchedKeywords = SearchUtil.tokenize(keyword);
            dto.setMatchedKeywords(matchedKeywords);
            
            articles.add(dto);
        }
        
        return articles;
    }
    
    /**
     * 添加搜索统计信息
     */
    private void addSearchStatistics(SearchResponseDTO response, String keyword) {
        try {
            // 分类统计
            List<Map<String, Object>> categoryStats = articleSearchMapper.getSearchCategoryStats(keyword);
            Map<String, Long> categoryStatsMap = categoryStats.stream()
                .collect(Collectors.toMap(
                    m -> (String) m.get("category_name"),
                    m -> ((Number) m.get("count")).longValue(),
                    (existing, replacement) -> existing
                ));
            response.setCategoryStats(categoryStatsMap);
            
            // 标签统计
            List<Map<String, Object>> tagStats = articleSearchMapper.getSearchTagStats(keyword);
            Map<String, Long> tagStatsMap = tagStats.stream()
                .collect(Collectors.toMap(
                    m -> (String) m.get("tag_name"),
                    m -> ((Number) m.get("count")).longValue(),
                    (existing, replacement) -> existing
                ));
            response.setTagStats(tagStatsMap);
            
            // 时间统计
            List<Map<String, Object>> timeStats = articleSearchMapper.getSearchTimeStats(keyword);
            Map<String, Long> timeStatsMap = timeStats.stream()
                .collect(Collectors.toMap(
                    m -> (String) m.get("month"),
                    m -> ((Number) m.get("count")).longValue(),
                    (existing, replacement) -> existing
                ));
            response.setTimeStats(timeStatsMap);
            
        } catch (Exception e) {
            log.warn("添加搜索统计信息失败: {}", e.getMessage());
        }
    }
    
    /**
     * 记录搜索历史
     */
    @Transactional
    public void recordSearchHistory(ArticleSearchDTO searchDTO, String cleanKeyword, Integer resultCount) {
        try {
            // 记录搜索历史
            SearchHistory searchHistory = new SearchHistory();
            searchHistory.setUserId(searchDTO.getCurrentUserId());
            searchHistory.setSearchKeyword(cleanKeyword);
            searchHistory.setSearchType(searchDTO.getSearchType());
            searchHistory.setResultCount(resultCount);
            searchHistory.setSearchTime(LocalDateTime.now());
            searchHistory.setIpAddress(searchDTO.getIpAddress());
            searchHistory.setUserAgent(searchDTO.getUserAgent());
            
            searchHistoryMapper.insert(searchHistory);
            
            // 更新搜索统计
            searchStatisticsMapper.incrementSearchCount(cleanKeyword, resultCount);
            
        } catch (Exception e) {
            log.warn("记录搜索历史失败: {}", e.getMessage());
        }
    }
    
    /**
     * 获取搜索建议
     */
    public SearchSuggestionDTO getSearchSuggestions(String keyword, Long userId) {
        SearchSuggestionDTO suggestions = new SearchSuggestionDTO();
        
        try {
            // 热门搜索词
            List<SearchSuggestionDTO.HotKeywordDTO> hotKeywords = searchStatisticsMapper
                .findRecentHotKeywords(30, 10)
                .stream()
                .map(stat -> new SearchSuggestionDTO.HotKeywordDTO(
                    stat.getSearchKeyword(), 
                    stat.getSearchCount()))
                .collect(Collectors.toList());
            suggestions.setHotKeywords(hotKeywords);
            
            // 自动补全
            if (keyword != null && !keyword.trim().isEmpty()) {
                String cleanKeyword = SearchUtil.cleanKeyword(keyword);
                List<String> autoComplete = searchStatisticsMapper.findKeywordSuggestions(cleanKeyword, 5);
                suggestions.setAutoComplete(autoComplete);
            }
            
            // 用户搜索历史
            if (userId != null) {
                List<String> userHistory = searchHistoryMapper.findUserSearchHistory(userId, 10);
                suggestions.setUserHistory(userHistory);
            }
            
        } catch (Exception e) {
            log.warn("获取搜索建议失败: {}", e.getMessage());
        }
        
        return suggestions;
    }
    
    /**
     * 获取用户搜索历史
     */
    public List<String> getUserSearchHistory(Long userId, Integer limit) {
        if (userId == null) {
            return Collections.emptyList();
        }
        
        return searchHistoryMapper.findUserSearchHistory(userId, limit != null ? limit : 10);
    }
    
    /**
     * 获取热门搜索词
     */
    public List<SearchSuggestionDTO.HotKeywordDTO> getHotKeywords(Integer days, Integer limit) {
        return searchStatisticsMapper
            .findRecentHotKeywords(days != null ? days : 7, limit != null ? limit : 10)
            .stream()
            .map(stat -> new SearchSuggestionDTO.HotKeywordDTO(
                stat.getSearchKeyword(), 
                stat.getSearchCount()))
            .collect(Collectors.toList());
    }
    
    /**
     * 清理过期搜索历史
     */
    @Transactional
    public int cleanupSearchHistory(Integer daysToKeep) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(daysToKeep != null ? daysToKeep : 30);
        return searchHistoryMapper.deleteExpiredHistory(cutoffTime);
    }
    
    /**
     * 搜索文章建议（基于标题的模糊匹配）
     */
    public List<String> getArticleTitleSuggestions(String keyword, Integer limit) {
        if (!SearchUtil.isValidKeyword(keyword)) {
            return Collections.emptyList();
        }
        
        String cleanKeyword = SearchUtil.cleanKeyword(keyword);
        
        // 这里可以实现基于文章标题的自动补全
        // 暂时返回空列表，后续可以根据需要实现
        return Collections.emptyList();
    }
}

