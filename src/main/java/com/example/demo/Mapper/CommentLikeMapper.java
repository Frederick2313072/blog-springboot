package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.CommentLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface CommentLikeMapper extends BaseMapper<CommentLike> {
    
    /**
     * 获取用户点赞的评论列表
     */
    @Select("SELECT comment_id FROM t_comment_like WHERE user_id = #{userId} ORDER BY like_time DESC LIMIT #{limit}")
    List<Long> findLikedCommentIds(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 获取评论的点赞用户列表
     */
    @Select("SELECT user_id FROM t_comment_like WHERE comment_id = #{commentId} ORDER BY like_time DESC LIMIT #{limit}")
    List<Long> findCommentLikers(@Param("commentId") Long commentId, @Param("limit") Integer limit);
    
    /**
     * 检查用户是否已点赞评论
     */
    @Select("SELECT COUNT(*) FROM t_comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    int countUserLike(@Param("commentId") Long commentId, @Param("userId") Long userId);
}

