package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.SearchStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SearchStatisticsMapper extends BaseMapper<SearchStatistics> {
    
    /**
     * 增加搜索统计计数
     */
    @Update("INSERT INTO t_search_statistics (search_keyword, search_count, result_count, first_search_time, last_search_time) " +
            "VALUES (#{keyword}, 1, #{resultCount}, NOW(), NOW()) " +
            "ON DUPLICATE KEY UPDATE " +
            "search_count = search_count + 1, " +
            "result_count = (result_count * (search_count - 1) + #{resultCount}) / search_count, " +
            "last_search_time = NOW()")
    int incrementSearchCount(@Param("keyword") String keyword, @Param("resultCount") Integer resultCount);
    
    /**
     * 获取热门搜索词
     */
    @Select("SELECT * FROM t_search_statistics " +
            "ORDER BY search_count DESC " +
            "LIMIT #{limit}")
    List<SearchStatistics> findTopKeywords(@Param("limit") Integer limit);
    
    /**
     * 获取最近搜索的热门词
     */
    @Select("SELECT * FROM t_search_statistics " +
            "WHERE last_search_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "ORDER BY search_count DESC " +
            "LIMIT #{limit}")
    List<SearchStatistics> findRecentHotKeywords(@Param("days") Integer days, @Param("limit") Integer limit);
    
    /**
     * 搜索关键词自动补全
     */
    @Select("SELECT DISTINCT search_keyword FROM t_search_statistics " +
            "WHERE search_keyword LIKE CONCAT(#{prefix}, '%') " +
            "ORDER BY search_count DESC " +
            "LIMIT #{limit}")
    List<String> findKeywordSuggestions(@Param("prefix") String prefix, @Param("limit") Integer limit);
}

