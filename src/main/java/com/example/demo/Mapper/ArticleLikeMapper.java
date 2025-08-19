package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.ArticleLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ArticleLikeMapper extends BaseMapper<ArticleLike> {
    
    /**
     * 获取用户点赞的文章列表
     */
    @Select("SELECT article_id FROM t_article_like WHERE user_id = #{userId} ORDER BY like_time DESC LIMIT #{limit}")
    List<Long> findLikedArticleIds(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 获取文章的点赞用户列表
     */
    @Select("SELECT user_id FROM t_article_like WHERE article_id = #{articleId} ORDER BY like_time DESC LIMIT #{limit}")
    List<Long> findArticleLikers(@Param("articleId") Long articleId, @Param("limit") Integer limit);
    
    /**
     * 检查用户是否已点赞文章
     */
    @Select("SELECT COUNT(*) FROM t_article_like WHERE article_id = #{articleId} AND user_id = #{userId}")
    int countUserLike(@Param("articleId") Long articleId, @Param("userId") Long userId);
}

