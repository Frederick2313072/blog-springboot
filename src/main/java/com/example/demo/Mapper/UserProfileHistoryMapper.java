package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.UserProfileHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserProfileHistoryMapper extends BaseMapper<UserProfileHistory> {
    
    /**
     * 获取用户资料变更历史
     */
    @Select("SELECT * FROM t_user_profile_history WHERE user_id = #{userId} ORDER BY change_time DESC LIMIT #{limit}")
    List<UserProfileHistory> findUserProfileHistory(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 获取特定字段的变更历史
     */
    @Select("SELECT * FROM t_user_profile_history WHERE user_id = #{userId} AND field_name = #{fieldName} ORDER BY change_time DESC LIMIT #{limit}")
    List<UserProfileHistory> findFieldHistory(@Param("userId") Long userId, @Param("fieldName") String fieldName, @Param("limit") Integer limit);
    
    /**
     * 清理过期的变更记录
     */
    @Select("DELETE FROM t_user_profile_history WHERE change_time < #{cutoffTime}")
    int deleteExpiredRecords(@Param("cutoffTime") java.time.LocalDateTime cutoffTime);
}

