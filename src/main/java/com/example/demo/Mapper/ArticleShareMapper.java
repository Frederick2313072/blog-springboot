package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.ArticleShare;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface ArticleShareMapper extends BaseMapper<ArticleShare> {
    
    /**
     * 获取用户分享的文章列表
     */
    @Select("SELECT article_id FROM t_article_share WHERE user_id = #{userId} ORDER BY share_time DESC LIMIT #{limit}")
    List<Long> findSharedArticleIds(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 获取文章分享平台统计
     */
    @Select("SELECT share_platform, COUNT(*) as count FROM t_article_share WHERE article_id = #{articleId} GROUP BY share_platform")
    List<Map<String, Object>> getArticleSharePlatformStats(@Param("articleId") Long articleId);
    
    /**
     * 获取最受欢迎的分享平台
     */
    @Select("SELECT share_platform, COUNT(*) as count FROM t_article_share GROUP BY share_platform ORDER BY count DESC LIMIT #{limit}")
    List<Map<String, Object>> getPopularSharePlatforms(@Param("limit") Integer limit);
    
    /**
     * 获取用户在指定时间内的分享统计
     */
    @Select("SELECT COUNT(*) FROM t_article_share WHERE user_id = #{userId} AND share_time >= #{startTime}")
    int countUserSharesSince(@Param("userId") Long userId, @Param("startTime") java.time.LocalDateTime startTime);
}

