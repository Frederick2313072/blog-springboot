package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.ArticleFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ArticleFavoriteMapper extends BaseMapper<ArticleFavorite> {
    
    /**
     * 获取用户收藏的文章列表
     */
    @Select("SELECT article_id FROM t_article_favorite WHERE user_id = #{userId} ORDER BY favorite_time DESC LIMIT #{limit}")
    List<Long> findFavoritedArticleIds(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 按收藏夹获取用户收藏的文章
     */
    @Select("SELECT article_id FROM t_article_favorite WHERE user_id = #{userId} AND folder_name = #{folderName} ORDER BY favorite_time DESC")
    List<Long> findFavoritedArticleIdsByFolder(@Param("userId") Long userId, @Param("folderName") String folderName);
    
    /**
     * 获取用户的收藏夹列表
     */
    @Select("SELECT DISTINCT folder_name FROM t_article_favorite WHERE user_id = #{userId} AND folder_name IS NOT NULL")
    List<String> findUserFolders(@Param("userId") Long userId);
    
    /**
     * 检查用户是否已收藏文章
     */
    @Select("SELECT COUNT(*) FROM t_article_favorite WHERE article_id = #{articleId} AND user_id = #{userId}")
    int countUserFavorite(@Param("articleId") Long articleId, @Param("userId") Long userId);
}

