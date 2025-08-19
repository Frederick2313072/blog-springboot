package com.example.demo.Mapper;

import com.example.demo.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface ArticleSearchMapper {
    
    /**
     * 全文搜索文章（使用MySQL FULLTEXT索引）
     */
    @Select("SELECT *, MATCH(title, content, summary) AGAINST(#{keyword} IN NATURAL LANGUAGE MODE) AS relevance_score " +
            "FROM t_article " +
            "WHERE MATCH(title, content, summary) AGAINST(#{keyword} IN NATURAL LANGUAGE MODE) " +
            "AND status = 'PUBLISHED' " +
            "ORDER BY relevance_score DESC " +
            "LIMIT #{offset}, #{size}")
    List<Map<String, Object>> fullTextSearch(@Param("keyword") String keyword, 
                                           @Param("offset") Long offset, 
                                           @Param("size") Long size);
    
    /**
     * 全文搜索文章总数
     */
    @Select("SELECT COUNT(*) " +
            "FROM t_article " +
            "WHERE MATCH(title, content, summary) AGAINST(#{keyword} IN NATURAL LANGUAGE MODE) " +
            "AND status = 'PUBLISHED'")
    Long fullTextSearchCount(@Param("keyword") String keyword);
    
    /**
     * 按标题搜索
     */
    @Select("SELECT *, " +
            "CASE WHEN title LIKE CONCAT('%', #{keyword}, '%') THEN " +
            "  (LENGTH(title) - LENGTH(REPLACE(UPPER(title), UPPER(#{keyword}), ''))) / LENGTH(#{keyword}) " +
            "ELSE 0 END AS relevance_score " +
            "FROM t_article " +
            "WHERE title LIKE CONCAT('%', #{keyword}, '%') " +
            "AND status = 'PUBLISHED' " +
            "ORDER BY relevance_score DESC " +
            "LIMIT #{offset}, #{size}")
    List<Map<String, Object>> searchByTitle(@Param("keyword") String keyword, 
                                          @Param("offset") Long offset, 
                                          @Param("size") Long size);
    
    /**
     * 按标题搜索总数
     */
    @Select("SELECT COUNT(*) FROM t_article " +
            "WHERE title LIKE CONCAT('%', #{keyword}, '%') " +
            "AND status = 'PUBLISHED'")
    Long searchByTitleCount(@Param("keyword") String keyword);
    
    /**
     * 按内容搜索
     */
    @Select("SELECT *, " +
            "CASE WHEN content LIKE CONCAT('%', #{keyword}, '%') THEN " +
            "  (LENGTH(content) - LENGTH(REPLACE(UPPER(content), UPPER(#{keyword}), ''))) / LENGTH(#{keyword}) / LENGTH(content) * 1000 " +
            "ELSE 0 END AS relevance_score " +
            "FROM t_article " +
            "WHERE content LIKE CONCAT('%', #{keyword}, '%') " +
            "AND status = 'PUBLISHED' " +
            "ORDER BY relevance_score DESC " +
            "LIMIT #{offset}, #{size}")
    List<Map<String, Object>> searchByContent(@Param("keyword") String keyword, 
                                            @Param("offset") Long offset, 
                                            @Param("size") Long size);
    
    /**
     * 按内容搜索总数
     */
    @Select("SELECT COUNT(*) FROM t_article " +
            "WHERE content LIKE CONCAT('%', #{keyword}, '%') " +
            "AND status = 'PUBLISHED'")
    Long searchByContentCount(@Param("keyword") String keyword);
    
    /**
     * 按标签搜索文章
     */
    @Select("SELECT DISTINCT a.*, 1.0 AS relevance_score " +
            "FROM t_article a " +
            "JOIN t_article_tag at ON a.id = at.article_id " +
            "JOIN t_tag t ON at.tag_id = t.id " +
            "WHERE t.name LIKE CONCAT('%', #{keyword}, '%') " +
            "AND a.status = 'PUBLISHED' " +
            "ORDER BY a.create_time DESC " +
            "LIMIT #{offset}, #{size}")
    List<Map<String, Object>> searchByTag(@Param("keyword") String keyword, 
                                        @Param("offset") Long offset, 
                                        @Param("size") Long size);
    
    /**
     * 按标签搜索总数
     */
    @Select("SELECT COUNT(DISTINCT a.id) " +
            "FROM t_article a " +
            "JOIN t_article_tag at ON a.id = at.article_id " +
            "JOIN t_tag t ON at.tag_id = t.id " +
            "WHERE t.name LIKE CONCAT('%', #{keyword}, '%') " +
            "AND a.status = 'PUBLISHED'")
    Long searchByTagCount(@Param("keyword") String keyword);
    
    /**
     * 按分类搜索文章
     */
    @Select("SELECT a.*, 1.0 AS relevance_score " +
            "FROM t_article a " +
            "JOIN t_category c ON a.category_id = c.id " +
            "WHERE c.name LIKE CONCAT('%', #{keyword}, '%') " +
            "AND a.status = 'PUBLISHED' " +
            "ORDER BY a.create_time DESC " +
            "LIMIT #{offset}, #{size}")
    List<Map<String, Object>> searchByCategory(@Param("keyword") String keyword, 
                                             @Param("offset") Long offset, 
                                             @Param("size") Long size);
    
    /**
     * 按分类搜索总数
     */
    @Select("SELECT COUNT(*) " +
            "FROM t_article a " +
            "JOIN t_category c ON a.category_id = c.id " +
            "WHERE c.name LIKE CONCAT('%', #{keyword}, '%') " +
            "AND a.status = 'PUBLISHED'")
    Long searchByCategoryCount(@Param("keyword") String keyword);
    
    /**
     * 获取搜索结果的分类统计
     */
    @Select("SELECT c.name as category_name, COUNT(*) as count " +
            "FROM t_article a " +
            "JOIN t_category c ON a.category_id = c.id " +
            "WHERE MATCH(a.title, a.content, a.summary) AGAINST(#{keyword} IN NATURAL LANGUAGE MODE) " +
            "AND a.status = 'PUBLISHED' " +
            "GROUP BY c.id, c.name " +
            "ORDER BY count DESC")
    List<Map<String, Object>> getSearchCategoryStats(@Param("keyword") String keyword);
    
    /**
     * 获取搜索结果的标签统计
     */
    @Select("SELECT t.name as tag_name, COUNT(*) as count " +
            "FROM t_article a " +
            "JOIN t_article_tag at ON a.id = at.article_id " +
            "JOIN t_tag t ON at.tag_id = t.id " +
            "WHERE MATCH(a.title, a.content, a.summary) AGAINST(#{keyword} IN NATURAL LANGUAGE MODE) " +
            "AND a.status = 'PUBLISHED' " +
            "GROUP BY t.id, t.name " +
            "ORDER BY count DESC " +
            "LIMIT 10")
    List<Map<String, Object>> getSearchTagStats(@Param("keyword") String keyword);
    
    /**
     * 获取搜索结果的时间分布统计
     */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count " +
            "FROM t_article " +
            "WHERE MATCH(title, content, summary) AGAINST(#{keyword} IN NATURAL LANGUAGE MODE) " +
            "AND status = 'PUBLISHED' " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
            "ORDER BY month DESC " +
            "LIMIT 12")
    List<Map<String, Object>> getSearchTimeStats(@Param("keyword") String keyword);
}

