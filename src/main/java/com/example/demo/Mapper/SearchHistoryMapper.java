package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.SearchHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SearchHistoryMapper extends BaseMapper<SearchHistory> {
    
    /**
     * 获取用户搜索历史（去重）
     */
    @Select("SELECT search_keyword FROM t_search_history " +
            "WHERE user_id = #{userId} " +
            "GROUP BY search_keyword " +
            "ORDER BY MAX(search_time) DESC LIMIT #{limit}")
    List<String> findUserSearchHistory(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 获取热门搜索词
     */
    @Select("SELECT search_keyword, COUNT(*) as search_count " +
            "FROM t_search_history " +
            "WHERE search_time >= #{startTime} " +
            "GROUP BY search_keyword " +
            "ORDER BY search_count DESC " +
            "LIMIT #{limit}")
    List<SearchHistory> findHotKeywords(@Param("startTime") LocalDateTime startTime, @Param("limit") Integer limit);
    
    /**
     * 清理过期搜索历史
     */
    @Select("DELETE FROM t_search_history WHERE search_time < #{cutoffTime}")
    int deleteExpiredHistory(@Param("cutoffTime") LocalDateTime cutoffTime);
}
