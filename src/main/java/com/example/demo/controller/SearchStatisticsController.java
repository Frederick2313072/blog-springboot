package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.entity.SearchStatistics;
import com.example.demo.Mapper.SearchStatisticsMapper;
import com.example.demo.Mapper.SearchHistoryMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search/statistics")
@CrossOrigin(origins = "http://localhost:5173")
public class SearchStatisticsController {
    
    private final SearchStatisticsMapper searchStatisticsMapper;
    private final SearchHistoryMapper searchHistoryMapper;
    
    public SearchStatisticsController(SearchStatisticsMapper searchStatisticsMapper,
                                    SearchHistoryMapper searchHistoryMapper) {
        this.searchStatisticsMapper = searchStatisticsMapper;
        this.searchHistoryMapper = searchHistoryMapper;
    }
    
    /**
     * 获取搜索统计概览
     */
    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> getSearchOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // 热门搜索词
        List<SearchStatistics> topKeywords = searchStatisticsMapper.findTopKeywords(10);
        overview.put("topKeywords", topKeywords);
        
        // 最近热门搜索词
        List<SearchStatistics> recentHotKeywords = searchStatisticsMapper.findRecentHotKeywords(7, 10);
        overview.put("recentHotKeywords", recentHotKeywords);
        
        // 总搜索次数统计
        long totalSearches = topKeywords.stream()
            .mapToLong(stat -> stat.getSearchCount())
            .sum();
        overview.put("totalSearches", totalSearches);
        
        // 总关键词数
        overview.put("totalKeywords", topKeywords.size());
        
        // 统计时间
        overview.put("statisticsTime", LocalDateTime.now());
        
        return ApiResponse.success(overview);
    }
    
    /**
     * 获取热门搜索词排行
     */
    @GetMapping("/top-keywords")
    public ApiResponse<List<SearchStatistics>> getTopKeywords(@RequestParam(defaultValue = "20") Integer limit) {
        List<SearchStatistics> topKeywords = searchStatisticsMapper.findTopKeywords(limit);
        return ApiResponse.success(topKeywords);
    }
    
    /**
     * 获取最近热门搜索词
     */
    @GetMapping("/recent-hot")
    public ApiResponse<List<SearchStatistics>> getRecentHotKeywords(@RequestParam(defaultValue = "7") Integer days,
                                                                  @RequestParam(defaultValue = "15") Integer limit) {
        List<SearchStatistics> recentHot = searchStatisticsMapper.findRecentHotKeywords(days, limit);
        return ApiResponse.success(recentHot);
    }
    
    /**
     * 搜索趋势分析
     */
    @GetMapping("/trends")
    public ApiResponse<Map<String, Object>> getSearchTrends(@RequestParam(defaultValue = "30") Integer days) {
        Map<String, Object> trends = new HashMap<>();
        
        // 获取最近N天的热门搜索词
        List<SearchStatistics> recentKeywords = searchStatisticsMapper.findRecentHotKeywords(days, 50);
        
        // 按搜索次数分组统计
        Map<String, Long> searchCountRanges = new HashMap<>();
        searchCountRanges.put("1-10", 0L);
        searchCountRanges.put("11-50", 0L);
        searchCountRanges.put("51-100", 0L);
        searchCountRanges.put("100+", 0L);
        
        for (SearchStatistics stat : recentKeywords) {
            int count = stat.getSearchCount();
            if (count <= 10) {
                searchCountRanges.put("1-10", searchCountRanges.get("1-10") + 1);
            } else if (count <= 50) {
                searchCountRanges.put("11-50", searchCountRanges.get("11-50") + 1);
            } else if (count <= 100) {
                searchCountRanges.put("51-100", searchCountRanges.get("51-100") + 1);
            } else {
                searchCountRanges.put("100+", searchCountRanges.get("100+") + 1);
            }
        }
        
        trends.put("searchCountRanges", searchCountRanges);
        trends.put("totalKeywords", recentKeywords.size());
        trends.put("analysisPeriod", days + "天");
        trends.put("topKeywords", recentKeywords.stream().limit(10).toList());
        
        return ApiResponse.success(trends);
    }
    
    /**
     * 关键词搜索详情
     */
    @GetMapping("/keyword-detail")
    public ApiResponse<Map<String, Object>> getKeywordDetail(@RequestParam String keyword) {
        Map<String, Object> detail = new HashMap<>();
        
        // 查找关键词统计信息
        List<SearchStatistics> statistics = searchStatisticsMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SearchStatistics>()
                .eq(SearchStatistics::getSearchKeyword, keyword)
        );
        
        if (!statistics.isEmpty()) {
            SearchStatistics stat = statistics.get(0);
            detail.put("keyword", stat.getSearchKeyword());
            detail.put("searchCount", stat.getSearchCount());
            detail.put("firstSearchTime", stat.getFirstSearchTime());
            detail.put("lastSearchTime", stat.getLastSearchTime());
            detail.put("averageResultCount", stat.getResultCount());
        } else {
            detail.put("keyword", keyword);
            detail.put("searchCount", 0);
            detail.put("message", "该关键词暂无搜索记录");
        }
        
        return ApiResponse.success(detail);
    }
    
    /**
     * 搜索活跃度统计
     */
    @GetMapping("/activity")
    public ApiResponse<Map<String, Object>> getSearchActivity() {
        Map<String, Object> activity = new HashMap<>();
        
        // 今天的搜索统计
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        List<SearchStatistics> todayHot = searchStatisticsMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SearchStatistics>()
                .ge(SearchStatistics::getLastSearchTime, todayStart)
                .orderByDesc(SearchStatistics::getSearchCount)
                .last("LIMIT 10")
        );
        
        activity.put("todayHotKeywords", todayHot);
        
        // 本周热门
        LocalDateTime weekStart = LocalDateTime.now().minusDays(7);
        List<SearchStatistics> weeklyHot = searchStatisticsMapper.findRecentHotKeywords(7, 10);
        activity.put("weeklyHotKeywords", weeklyHot);
        
        // 本月热门
        List<SearchStatistics> monthlyHot = searchStatisticsMapper.findRecentHotKeywords(30, 10);
        activity.put("monthlyHotKeywords", monthlyHot);
        
        return ApiResponse.success(activity);
    }
    
    /**
     * 导出搜索统计数据
     */
    @GetMapping("/export")
    public ApiResponse<Map<String, Object>> exportSearchStatistics(@RequestParam(defaultValue = "100") Integer limit) {
        Map<String, Object> exportData = new HashMap<>();
        
        // 所有搜索统计
        List<SearchStatistics> allStatistics = searchStatisticsMapper.findTopKeywords(limit);
        
        exportData.put("statistics", allStatistics);
        exportData.put("totalRecords", allStatistics.size());
        exportData.put("exportTime", LocalDateTime.now());
        exportData.put("description", "搜索统计数据导出");
        
        return ApiResponse.success(exportData, "搜索统计数据导出成功");
    }
    
    /**
     * 清理低频搜索统计（管理员功能）
     */
    @DeleteMapping("/cleanup-low-frequency")
    public ApiResponse<Integer> cleanupLowFrequencyKeywords(@RequestParam(defaultValue = "3") Integer minSearchCount) {
        
        // 删除搜索次数低于指定阈值的关键词
        int deletedCount = searchStatisticsMapper.delete(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SearchStatistics>()
                .lt(SearchStatistics::getSearchCount, minSearchCount)
        );
        
        return ApiResponse.success(deletedCount, String.format("已清理%d个低频搜索关键词", deletedCount));
    }
}

