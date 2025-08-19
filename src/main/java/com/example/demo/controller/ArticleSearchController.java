package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.ArticleSearchDTO;
import com.example.demo.dto.SearchResponseDTO;
import com.example.demo.dto.SearchSuggestionDTO;
import com.example.demo.service.ArticleSearchService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "http://localhost:5173")
public class ArticleSearchController {
    
    private final ArticleSearchService articleSearchService;
    
    public ArticleSearchController(ArticleSearchService articleSearchService) {
        this.articleSearchService = articleSearchService;
    }
    
    /**
     * 文章搜索
     */
    @PostMapping("/articles")
    public ApiResponse<SearchResponseDTO> searchArticles(@Valid @RequestBody ArticleSearchDTO searchDTO,
                                                       HttpServletRequest request) {
        
        // 设置用户IP和User-Agent
        searchDTO.setIpAddress(getClientIpAddress(request));
        searchDTO.setUserAgent(request.getHeader("User-Agent"));
        
        SearchResponseDTO result = articleSearchService.searchArticles(searchDTO);
        return ApiResponse.success(result);
    }
    
    /**
     * 快速搜索（GET方式，适用于简单搜索）
     */
    @GetMapping("/articles")
    public ApiResponse<SearchResponseDTO> quickSearchArticles(@RequestParam String keyword,
                                                            @RequestParam(defaultValue = "COMPREHENSIVE") String searchType,
                                                            @RequestParam(defaultValue = "1") Long page,
                                                            @RequestParam(defaultValue = "10") Long size,
                                                            @RequestParam(defaultValue = "true") Boolean highlight,
                                                            @RequestParam(required = false) Long userId,
                                                            HttpServletRequest request) {
        
        ArticleSearchDTO searchDTO = new ArticleSearchDTO();
        searchDTO.setKeyword(keyword);
        searchDTO.setSearchType(searchType);
        searchDTO.setPage(page);
        searchDTO.setSize(size);
        searchDTO.setHighlight(highlight);
        searchDTO.setCurrentUserId(userId);
        searchDTO.setIpAddress(getClientIpAddress(request));
        searchDTO.setUserAgent(request.getHeader("User-Agent"));
        
        SearchResponseDTO result = articleSearchService.searchArticles(searchDTO);
        return ApiResponse.success(result);
    }
    
    /**
     * 获取搜索建议
     */
    @GetMapping("/suggestions")
    public ApiResponse<SearchSuggestionDTO> getSearchSuggestions(@RequestParam(required = false) String keyword,
                                                               @RequestParam(required = false) Long userId) {
        
        SearchSuggestionDTO suggestions = articleSearchService.getSearchSuggestions(keyword, userId);
        return ApiResponse.success(suggestions);
    }
    
    /**
     * 获取用户搜索历史
     */
    @GetMapping("/history")
    public ApiResponse<List<String>> getUserSearchHistory(@RequestParam Long userId,
                                                        @RequestParam(defaultValue = "10") Integer limit) {
        
        List<String> history = articleSearchService.getUserSearchHistory(userId, limit);
        return ApiResponse.success(history);
    }
    
    /**
     * 获取热门搜索词
     */
    @GetMapping("/hot-keywords")
    public ApiResponse<List<SearchSuggestionDTO.HotKeywordDTO>> getHotKeywords(@RequestParam(defaultValue = "7") Integer days,
                                                                             @RequestParam(defaultValue = "10") Integer limit) {
        
        List<SearchSuggestionDTO.HotKeywordDTO> hotKeywords = articleSearchService.getHotKeywords(days, limit);
        return ApiResponse.success(hotKeywords);
    }
    
    /**
     * 自动补全
     */
    @GetMapping("/autocomplete")
    public ApiResponse<List<String>> autocomplete(@RequestParam String keyword,
                                                 @RequestParam(defaultValue = "5") Integer limit) {
        
        if (keyword == null || keyword.trim().length() < 2) {
            return ApiResponse.success(List.of());
        }
        
        SearchSuggestionDTO suggestions = articleSearchService.getSearchSuggestions(keyword, null);
        return ApiResponse.success(suggestions.getAutoComplete());
    }
    
    /**
     * 清理搜索历史（管理员功能）
     */
    @DeleteMapping("/history/cleanup")
    public ApiResponse<Integer> cleanupSearchHistory(@RequestParam(defaultValue = "30") Integer daysToKeep) {
        
        int deletedCount = articleSearchService.cleanupSearchHistory(daysToKeep);
        return ApiResponse.success(deletedCount, String.format("已清理%d条过期搜索记录", deletedCount));
    }
    
    /**
     * 按标题搜索（专门的标题搜索接口）
     */
    @GetMapping("/titles")
    public ApiResponse<SearchResponseDTO> searchByTitle(@RequestParam String keyword,
                                                      @RequestParam(defaultValue = "1") Long page,
                                                      @RequestParam(defaultValue = "10") Long size,
                                                      @RequestParam(required = false) Long userId,
                                                      HttpServletRequest request) {
        
        ArticleSearchDTO searchDTO = new ArticleSearchDTO();
        searchDTO.setKeyword(keyword);
        searchDTO.setSearchType("TITLE");
        searchDTO.setPage(page);
        searchDTO.setSize(size);
        searchDTO.setCurrentUserId(userId);
        searchDTO.setIpAddress(getClientIpAddress(request));
        searchDTO.setUserAgent(request.getHeader("User-Agent"));
        
        SearchResponseDTO result = articleSearchService.searchArticles(searchDTO);
        return ApiResponse.success(result);
    }
    
    /**
     * 按标签搜索
     */
    @GetMapping("/tags")
    public ApiResponse<SearchResponseDTO> searchByTag(@RequestParam String keyword,
                                                    @RequestParam(defaultValue = "1") Long page,
                                                    @RequestParam(defaultValue = "10") Long size,
                                                    @RequestParam(required = false) Long userId,
                                                    HttpServletRequest request) {
        
        ArticleSearchDTO searchDTO = new ArticleSearchDTO();
        searchDTO.setKeyword(keyword);
        searchDTO.setSearchType("TAG");
        searchDTO.setPage(page);
        searchDTO.setSize(size);
        searchDTO.setCurrentUserId(userId);
        searchDTO.setIpAddress(getClientIpAddress(request));
        searchDTO.setUserAgent(request.getHeader("User-Agent"));
        
        SearchResponseDTO result = articleSearchService.searchArticles(searchDTO);
        return ApiResponse.success(result);
    }
    
    /**
     * 按分类搜索
     */
    @GetMapping("/categories")
    public ApiResponse<SearchResponseDTO> searchByCategory(@RequestParam String keyword,
                                                         @RequestParam(defaultValue = "1") Long page,
                                                         @RequestParam(defaultValue = "10") Long size,
                                                         @RequestParam(required = false) Long userId,
                                                         HttpServletRequest request) {
        
        ArticleSearchDTO searchDTO = new ArticleSearchDTO();
        searchDTO.setKeyword(keyword);
        searchDTO.setSearchType("CATEGORY");
        searchDTO.setPage(page);
        searchDTO.setSize(size);
        searchDTO.setCurrentUserId(userId);
        searchDTO.setIpAddress(getClientIpAddress(request));
        searchDTO.setUserAgent(request.getHeader("User-Agent"));
        
        SearchResponseDTO result = articleSearchService.searchArticles(searchDTO);
        return ApiResponse.success(result);
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}

