package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.UserInteractionStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserInteractionStatsMapper extends BaseMapper<UserInteractionStats> {
    
    /**
     * 增加用户点赞统计
     */
    @Update("UPDATE t_user_interaction_stats SET total_likes_given = total_likes_given + 1, update_time = NOW() WHERE user_id = #{userId}")
    int incrementLikesGiven(@Param("userId") Long userId);
    
    /**
     * 减少用户点赞统计
     */
    @Update("UPDATE t_user_interaction_stats SET total_likes_given = total_likes_given - 1, update_time = NOW() WHERE user_id = #{userId}")
    int decrementLikesGiven(@Param("userId") Long userId);
    
    /**
     * 增加用户收藏统计
     */
    @Update("UPDATE t_user_interaction_stats SET total_favorites = total_favorites + 1, update_time = NOW() WHERE user_id = #{userId}")
    int incrementFavorites(@Param("userId") Long userId);
    
    /**
     * 减少用户收藏统计
     */
    @Update("UPDATE t_user_interaction_stats SET total_favorites = total_favorites - 1, update_time = NOW() WHERE user_id = #{userId}")
    int decrementFavorites(@Param("userId") Long userId);
    
    /**
     * 增加用户分享统计
     */
    @Update("UPDATE t_user_interaction_stats SET total_shares = total_shares + 1, update_time = NOW() WHERE user_id = #{userId}")
    int incrementShares(@Param("userId") Long userId);
    
    /**
     * 初始化用户互动统计
     */
    @Select("INSERT IGNORE INTO t_user_interaction_stats (user_id) VALUES (#{userId})")
    int initUserStats(@Param("userId") Long userId);
    
    /**
     * 获取互动排行榜
     */
    @Select("SELECT u.user_id, u.total_likes_given, u.total_favorites, u.total_shares, u.total_likes_received " +
           "FROM t_user_interaction_stats u ORDER BY (u.total_likes_given + u.total_favorites + u.total_shares) DESC LIMIT #{limit}")
    java.util.List<UserInteractionStats> getInteractionRanking(@Param("limit") Integer limit);
}

