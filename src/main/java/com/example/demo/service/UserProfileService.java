package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.Mapper.ArticleMapper;
import com.example.demo.Mapper.CommentMapper;
import com.example.demo.Mapper.FileInfoMapper;
import com.example.demo.Mapper.SearchHistoryMapper;
import com.example.demo.Mapper.UserLoginHistoryMapper;
import com.example.demo.Mapper.UserMapper;
import com.example.demo.Mapper.UserProfileHistoryMapper;
import com.example.demo.dto.*;
import com.example.demo.entity.User;
import com.example.demo.entity.UserLoginHistory;
import com.example.demo.entity.UserProfileHistory;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class UserProfileService {
    
    private final UserMapper userMapper;
    private final UserProfileHistoryMapper profileHistoryMapper;
    private final UserLoginHistoryMapper loginHistoryMapper;
    private final ArticleMapper articleMapper;
    private final CommentMapper commentMapper;
    private final FileInfoMapper fileInfoMapper;
    private final SearchHistoryMapper searchHistoryMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final ObjectMapper objectMapper;
    
    public UserProfileService(UserMapper userMapper,
                            UserProfileHistoryMapper profileHistoryMapper,
                            UserLoginHistoryMapper loginHistoryMapper,
                            ArticleMapper articleMapper,
                            CommentMapper commentMapper,
                            FileInfoMapper fileInfoMapper,
                            SearchHistoryMapper searchHistoryMapper,
                            ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.profileHistoryMapper = profileHistoryMapper;
        this.loginHistoryMapper = loginHistoryMapper;
        this.articleMapper = articleMapper;
        this.commentMapper = commentMapper;
        this.fileInfoMapper = fileInfoMapper;
        this.searchHistoryMapper = searchHistoryMapper;
        this.objectMapper = objectMapper;
    }
    
    /**
     * 获取用户个人资料（完整信息，仅限用户本人）
     */
    public Optional<UserProfileDTO> getUserProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Optional.empty();
        }
        
        return Optional.of(UserProfileDTO.from(user));
    }
    
    /**
     * 获取用户公开资料（隐藏敏感信息）
     */
    public Optional<UserProfileDTO> getUserPublicProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Optional.empty();
        }
        
        return Optional.of(UserProfileDTO.fromPublic(user));
    }
    
    /**
     * 更新用户个人资料
     */
    @Transactional
    public UserProfileDTO updateUserProfile(Long userId, UserProfileUpdateDTO updateDTO, String ipAddress, String userAgent) {
        User existingUser = userMapper.selectById(userId);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查邮箱是否被其他用户使用
        if (updateDTO.getEmail() != null && !updateDTO.getEmail().equals(existingUser.getEmail())) {
            LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<>();
            emailQuery.eq(User::getEmail, updateDTO.getEmail()).ne(User::getId, userId);
            Long emailCount = userMapper.selectCount(emailQuery);
            if (emailCount > 0) {
                throw new RuntimeException("邮箱已被其他用户使用");
            }
        }
        
        // 检查手机号是否被其他用户使用
        if (updateDTO.getPhone() != null && !updateDTO.getPhone().equals(existingUser.getPhone())) {
            LambdaQueryWrapper<User> phoneQuery = new LambdaQueryWrapper<>();
            phoneQuery.eq(User::getPhone, updateDTO.getPhone()).ne(User::getId, userId);
            Long phoneCount = userMapper.selectCount(phoneQuery);
            if (phoneCount > 0) {
                throw new RuntimeException("手机号已被其他用户使用");
            }
        }
        
        // 验证生日
        if (!updateDTO.isValidBirthday()) {
            throw new RuntimeException("生日设置不合理");
        }
        
        // 记录变更历史
        recordProfileChanges(existingUser, updateDTO, ipAddress, userAgent);
        
        // 更新用户信息
        User updatedUser = updateUserFields(existingUser, updateDTO);
        updatedUser.setUpdateTime(LocalDateTime.now());
        
        // 更新资料完善状态
        updatedUser.setProfileCompleted(calculateProfileCompleteness(updatedUser) >= 80);
        
        userMapper.updateById(updatedUser);
        
        log.info("用户 {} 更新了个人资料", userId);
        return UserProfileDTO.from(updatedUser);
    }
    
    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(Long userId, PasswordChangeDTO passwordChangeDTO, String ipAddress, String userAgent) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证DTO
        if (!passwordChangeDTO.isPasswordMatched()) {
            throw new RuntimeException("新密码和确认密码不一致");
        }
        
        if (!passwordChangeDTO.isNewPasswordDifferent()) {
            throw new RuntimeException("新密码不能与当前密码相同");
        }
        
        // 验证当前密码
        if (!passwordEncoder.matches(passwordChangeDTO.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("当前密码错误");
        }
        
        // 记录密码变更历史
        recordFieldChange(userId, "password", "***", "***", "用户主动修改密码", null, ipAddress, userAgent);
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(passwordChangeDTO.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        log.info("用户 {} 修改了密码", userId);
    }
    
    /**
     * 更新头像
     */
    @Transactional
    public UserProfileDTO updateAvatar(Long userId, String avatarUrl, String ipAddress, String userAgent) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        String oldAvatar = user.getAvatar();
        
        // 记录头像变更历史
        recordFieldChange(userId, "avatar", oldAvatar, avatarUrl, "用户上传新头像", null, ipAddress, userAgent);
        
        user.setAvatar(avatarUrl);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        log.info("用户 {} 更新了头像", userId);
        return UserProfileDTO.from(user);
    }
    
    /**
     * 获取用户统计信息
     */
    public UserStatsDTO getUserStats(Long userId) {
        UserStatsDTO stats = new UserStatsDTO();
        stats.setUserId(userId);
        
        try {
            // 文章统计
            LambdaQueryWrapper<com.example.demo.entity.Article> articleQuery = new LambdaQueryWrapper<>();
            articleQuery.eq(com.example.demo.entity.Article::getAuthorId, userId);
            stats.setArticleCount(Math.toIntExact(articleMapper.selectCount(articleQuery)));
            
            articleQuery.eq(com.example.demo.entity.Article::getStatus, "PUBLISHED");
            stats.setPublishedArticleCount(Math.toIntExact(articleMapper.selectCount(articleQuery)));
            
            // 评论统计
            LambdaQueryWrapper<com.example.demo.entity.Comment> commentQuery = new LambdaQueryWrapper<>();
            commentQuery.eq(com.example.demo.entity.Comment::getUserId, userId);
            stats.setCommentCount(Math.toIntExact(commentMapper.selectCount(commentQuery)));
            
            // 文件统计
            LambdaQueryWrapper<com.example.demo.entity.FileInfo> fileQuery = new LambdaQueryWrapper<>();
            fileQuery.eq(com.example.demo.entity.FileInfo::getUploadUserId, userId);
            stats.setUploadedFileCount(Math.toIntExact(fileInfoMapper.selectCount(fileQuery)));
            
            // 登录统计
            Map<String, Object> loginStats = loginHistoryMapper.getUserLoginStats(userId, LocalDateTime.now().minusDays(30));
            if (loginStats != null) {
                stats.setTotalLogins(((Number) loginStats.getOrDefault("total_logins", 0)).intValue());
                stats.setUniqueLoginIps(((Number) loginStats.getOrDefault("unique_ips", 0)).intValue());
                stats.setUniqueLoginDevices(((Number) loginStats.getOrDefault("unique_devices", 0)).intValue());
                Object avgDuration = loginStats.get("avg_session_duration");
                if (avgDuration != null) {
                    stats.setAvgSessionDuration(((Number) avgDuration).longValue());
                }
            }
            
            // 最后登录信息
            UserLoginHistory lastLogin = loginHistoryMapper.findLastLoginRecord(userId);
            if (lastLogin != null) {
                stats.setLastLoginTime(lastLogin.getLoginTime());
                stats.setLastLoginIp(lastLogin.getIpAddress());
            }
            
            // 搜索统计
            List<String> recentSearches = searchHistoryMapper.findUserSearchHistory(userId, 10);
            stats.setRecentSearchKeywords(recentSearches);
            stats.setSearchCount(recentSearches.size());
            
            // 计算活跃度评分
            stats.setActivityScore(calculateActivityScore(stats));
            
        } catch (Exception e) {
            log.warn("获取用户统计信息失败: userId={}, error={}", userId, e.getMessage());
        }
        
        return stats;
    }
    
    /**
     * 获取用户资料变更历史
     */
    public List<UserProfileHistory> getUserProfileHistory(Long userId, Integer limit) {
        return profileHistoryMapper.findUserProfileHistory(userId, limit != null ? limit : 20);
    }
    
    /**
     * 获取用户登录历史
     */
    public List<UserLoginHistory> getUserLoginHistory(Long userId, Integer limit) {
        return loginHistoryMapper.findUserLoginHistory(userId, limit != null ? limit : 20);
    }
    
    /**
     * 记录登录历史
     */
    @Transactional
    public void recordLoginHistory(Long userId, String ipAddress, String userAgent, String loginDevice, String loginLocation) {
        UserLoginHistory loginHistory = new UserLoginHistory();
        loginHistory.setUserId(userId);
        loginHistory.setLoginTime(LocalDateTime.now());
        loginHistory.setIpAddress(ipAddress);
        loginHistory.setUserAgent(userAgent);
        loginHistory.setLoginDevice(loginDevice);
        loginHistory.setLoginLocation(loginLocation);
        loginHistory.setLoginStatus("SUCCESS");
        
        loginHistoryMapper.insert(loginHistory);
        
        // 更新用户最后登录信息
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setLastLoginTime(LocalDateTime.now());
            user.setLastLoginIp(ipAddress);
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);
        }
        
        log.debug("记录用户 {} 的登录历史", userId);
    }
    
    /**
     * 验证邮箱
     */
    @Transactional
    public void verifyEmail(Long userId, String ipAddress, String userAgent) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        recordFieldChange(userId, "email_verified", "false", "true", "邮箱验证成功", null, ipAddress, userAgent);
        
        user.setEmailVerified(true);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        log.info("用户 {} 验证了邮箱", userId);
    }
    
    /**
     * 验证手机号
     */
    @Transactional
    public void verifyPhone(Long userId, String ipAddress, String userAgent) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        recordFieldChange(userId, "phone_verified", "false", "true", "手机号验证成功", null, ipAddress, userAgent);
        
        user.setPhoneVerified(true);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        log.info("用户 {} 验证了手机号", userId);
    }
    
    /**
     * 记录资料变更历史
     */
    private void recordProfileChanges(User existingUser, UserProfileUpdateDTO updateDTO, String ipAddress, String userAgent) {
        if (updateDTO.getNickname() != null && !updateDTO.getNickname().equals(existingUser.getNickname())) {
            recordFieldChange(existingUser.getId(), "nickname", existingUser.getNickname(), updateDTO.getNickname(), "用户修改昵称", null, ipAddress, userAgent);
        }
        
        if (updateDTO.getEmail() != null && !updateDTO.getEmail().equals(existingUser.getEmail())) {
            recordFieldChange(existingUser.getId(), "email", existingUser.getEmail(), updateDTO.getEmail(), "用户修改邮箱", null, ipAddress, userAgent);
        }
        
        if (updateDTO.getPhone() != null && !updateDTO.getPhone().equals(existingUser.getPhone())) {
            recordFieldChange(existingUser.getId(), "phone", existingUser.getPhone(), updateDTO.getPhone(), "用户修改手机号", null, ipAddress, userAgent);
        }
        
        if (updateDTO.getGender() != null && !updateDTO.getGender().equals(existingUser.getGender())) {
            recordFieldChange(existingUser.getId(), "gender", existingUser.getGender(), updateDTO.getGender(), "用户修改性别", null, ipAddress, userAgent);
        }
        
        // 其他字段的变更记录...
    }
    
    /**
     * 记录单个字段变更
     */
    private void recordFieldChange(Long userId, String fieldName, String oldValue, String newValue, String changeReason, Long operatorId, String ipAddress, String userAgent) {
        UserProfileHistory history = new UserProfileHistory();
        history.setUserId(userId);
        history.setFieldName(fieldName);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setChangeReason(changeReason);
        history.setOperatorId(operatorId);
        history.setChangeTime(LocalDateTime.now());
        history.setIpAddress(ipAddress);
        history.setUserAgent(userAgent);
        
        profileHistoryMapper.insert(history);
    }
    
    /**
     * 更新用户字段
     */
    private User updateUserFields(User user, UserProfileUpdateDTO updateDTO) {
        if (updateDTO.getNickname() != null) {
            user.setNickname(updateDTO.getNickname());
        }
        if (updateDTO.getEmail() != null) {
            user.setEmail(updateDTO.getEmail());
            user.setEmailVerified(false); // 修改邮箱后需要重新验证
        }
        if (updateDTO.getGender() != null) {
            user.setGender(updateDTO.getGender());
        }
        if (updateDTO.getBirthday() != null) {
            user.setBirthday(updateDTO.getBirthday());
        }
        if (updateDTO.getPhone() != null) {
            user.setPhone(updateDTO.getPhone());
            user.setPhoneVerified(false); // 修改手机号后需要重新验证
        }
        if (updateDTO.getBio() != null) {
            user.setBio(updateDTO.getBio());
        }
        if (updateDTO.getLocation() != null) {
            user.setLocation(updateDTO.getLocation());
        }
        if (updateDTO.getWebsite() != null) {
            user.setWebsite(updateDTO.getWebsite());
        }
        if (updateDTO.getValidatedSocialLinks() != null) {
            try {
                user.setSocialLinks(objectMapper.writeValueAsString(updateDTO.getValidatedSocialLinks()));
            } catch (Exception e) {
                log.warn("序列化社交链接失败: {}", e.getMessage());
            }
        }
        if (updateDTO.getPrivacySettings() != null) {
            try {
                Map<String, Object> mergedSettings = new HashMap<>();
                mergedSettings.putAll(updateDTO.getDefaultPrivacySettings());
                mergedSettings.putAll(updateDTO.getPrivacySettings());
                user.setPrivacySettings(objectMapper.writeValueAsString(mergedSettings));
            } catch (Exception e) {
                log.warn("序列化隐私设置失败: {}", e.getMessage());
            }
        }
        
        return user;
    }
    
    /**
     * 计算资料完整度
     */
    private int calculateProfileCompleteness(User user) {
        int totalFields = 12;
        int completedFields = 0;
        
        if (user.getNickname() != null && !user.getNickname().trim().isEmpty()) completedFields++;
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) completedFields++;
        if (user.getAvatar() != null && !user.getAvatar().trim().isEmpty()) completedFields++;
        if (user.getGender() != null && !user.getGender().trim().isEmpty()) completedFields++;
        if (user.getBirthday() != null) completedFields++;
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) completedFields++;
        if (user.getBio() != null && !user.getBio().trim().isEmpty()) completedFields++;
        if (user.getLocation() != null && !user.getLocation().trim().isEmpty()) completedFields++;
        if (user.getWebsite() != null && !user.getWebsite().trim().isEmpty()) completedFields++;
        if (user.getSocialLinks() != null && !user.getSocialLinks().trim().isEmpty()) completedFields++;
        if (user.getEmailVerified() != null && user.getEmailVerified()) completedFields++;
        if (user.getPhoneVerified() != null && user.getPhoneVerified()) completedFields++;
        
        return (completedFields * 100) / totalFields;
    }
    
    /**
     * 计算活跃度评分
     */
    private Double calculateActivityScore(UserStatsDTO stats) {
        double score = 0.0;
        
        // 基础分数
        score += Math.min(stats.getArticleCount() * 5, 30); // 文章数量，最多30分
        score += Math.min(stats.getCommentCount() * 2, 20); // 评论数量，最多20分
        score += Math.min(stats.getTotalLogins() * 1, 20); // 登录次数，最多20分
        score += Math.min(stats.getSearchCount() * 1, 10); // 搜索次数，最多10分
        
        // 其他活动加分
        if (stats.getUploadedFileCount() > 0) score += 10; // 上传文件
        if (stats.getLastLoginTime() != null) {
            long daysSinceLastLogin = java.time.Duration.between(stats.getLastLoginTime(), LocalDateTime.now()).toDays();
            if (daysSinceLastLogin <= 1) score += 10;
            else if (daysSinceLastLogin <= 7) score += 5;
        }
        
        return Math.min(score, 100.0);
    }
}

