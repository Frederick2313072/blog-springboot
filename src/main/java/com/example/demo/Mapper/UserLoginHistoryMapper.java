package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.UserLoginHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface UserLoginHistoryMapper extends BaseMapper<UserLoginHistory> {
    
    /**
     * 获取用户登录历史
     */
    @Select("SELECT * FROM t_user_login_history WHERE user_id = #{userId} ORDER BY login_time DESC LIMIT #{limit}")
    List<UserLoginHistory> findUserLoginHistory(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 获取用户最后登录记录
     */
    @Select("SELECT * FROM t_user_login_history WHERE user_id = #{userId} ORDER BY login_time DESC LIMIT 1")
    UserLoginHistory findLastLoginRecord(@Param("userId") Long userId);
    
    /**
     * 更新登出时间和会话时长
     */
    @Update("UPDATE t_user_login_history SET logout_time = #{logoutTime}, session_duration = #{sessionDuration} WHERE id = #{id}")
    int updateLogoutInfo(@Param("id") Long id, @Param("logoutTime") LocalDateTime logoutTime, @Param("sessionDuration") Long sessionDuration);
    
    /**
     * 获取用户登录统计
     */
    @Select("SELECT " +
            "COUNT(*) as total_logins, " +
            "COUNT(DISTINCT ip_address) as unique_ips, " +
            "COUNT(DISTINCT login_device) as unique_devices, " +
            "AVG(session_duration) as avg_session_duration " +
            "FROM t_user_login_history " +
            "WHERE user_id = #{userId} AND login_time >= #{startTime}")
    Map<String, Object> getUserLoginStats(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime);
    
    /**
     * 获取最近活跃用户
     */
    @Select("SELECT user_id, MAX(login_time) as last_login " +
            "FROM t_user_login_history " +
            "WHERE login_time >= #{startTime} " +
            "GROUP BY user_id " +
            "ORDER BY last_login DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> findRecentActiveUsers(@Param("startTime") LocalDateTime startTime, @Param("limit") Integer limit);
    
    /**
     * 清理过期的登录记录
     */
    @Select("DELETE FROM t_user_login_history WHERE login_time < #{cutoffTime}")
    int deleteExpiredRecords(@Param("cutoffTime") LocalDateTime cutoffTime);
}

