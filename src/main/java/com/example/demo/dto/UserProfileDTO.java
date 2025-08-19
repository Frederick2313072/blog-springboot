package com.example.demo.dto;

import com.example.demo.entity.User;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class UserProfileDTO {
    
    private Long id;
    
    private String username;
    
    private String email;
    
    private String nickname;
    
    private String avatar;
    
    private String role;
    
    private String gender;
    
    private LocalDate birthday;
    
    private String phone;
    
    private String bio;
    
    private String location;
    
    private String website;
    
    private Map<String, Object> socialLinks;
    
    private String status;
    
    private LocalDateTime lastLoginTime;
    
    private String lastLoginIp;
    
    private Boolean emailVerified;
    
    private Boolean phoneVerified;
    
    private Boolean profileCompleted;
    
    private Map<String, Object> privacySettings;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    /**
     * 从User实体创建ProfileDTO
     */
    public static UserProfileDTO from(User user) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar());
        dto.setRole(user.getRole());
        dto.setGender(user.getGender());
        dto.setBirthday(user.getBirthday());
        dto.setPhone(user.getPhone());
        dto.setBio(user.getBio());
        dto.setLocation(user.getLocation());
        dto.setWebsite(user.getWebsite());
        dto.setStatus(user.getStatus());
        dto.setLastLoginTime(user.getLastLoginTime());
        dto.setLastLoginIp(user.getLastLoginIp());
        dto.setEmailVerified(user.getEmailVerified());
        dto.setPhoneVerified(user.getPhoneVerified());
        dto.setProfileCompleted(user.getProfileCompleted());
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        
        // 解析JSON字段
        dto.setSocialLinks(parseJsonToMap(user.getSocialLinks()));
        dto.setPrivacySettings(parseJsonToMap(user.getPrivacySettings()));
        
        return dto;
    }
    
    /**
     * 从User实体创建公开的ProfileDTO（隐藏敏感信息）
     */
    public static UserProfileDTO fromPublic(User user) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar());
        dto.setGender(user.getGender());
        dto.setBio(user.getBio());
        dto.setLocation(user.getLocation());
        dto.setWebsite(user.getWebsite());
        dto.setCreateTime(user.getCreateTime());
        
        // 解析社交链接（只显示公开的）
        dto.setSocialLinks(parseJsonToMap(user.getSocialLinks()));
        
        return dto;
    }
    
    /**
     * 解析JSON字符串为Map
     */
    private static Map<String, Object> parseJsonToMap(String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            return null;
        }
        
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(jsonStr, Map.class);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 获取格式化的注册时间
     */
    public String getFormattedCreateTime() {
        if (createTime == null) {
            return null;
        }
        
        LocalDateTime now = LocalDateTime.now();
        java.time.Duration duration = java.time.Duration.between(createTime, now);
        
        long days = duration.toDays();
        if (days >= 365) {
            return (days / 365) + "年前注册";
        } else if (days >= 30) {
            return (days / 30) + "个月前注册";
        } else if (days > 0) {
            return days + "天前注册";
        } else {
            return "今天注册";
        }
    }
    
    /**
     * 获取年龄
     */
    public Integer getAge() {
        if (birthday == null) {
            return null;
        }
        
        LocalDate now = LocalDate.now();
        return now.getYear() - birthday.getYear();
    }
    
    /**
     * 获取资料完整度百分比
     */
    public Integer getProfileCompletionPercent() {
        int totalFields = 12; // 总字段数（可配置）
        int completedFields = 0;
        
        if (nickname != null && !nickname.trim().isEmpty()) completedFields++;
        if (email != null && !email.trim().isEmpty()) completedFields++;
        if (avatar != null && !avatar.trim().isEmpty()) completedFields++;
        if (gender != null && !gender.trim().isEmpty()) completedFields++;
        if (birthday != null) completedFields++;
        if (phone != null && !phone.trim().isEmpty()) completedFields++;
        if (bio != null && !bio.trim().isEmpty()) completedFields++;
        if (location != null && !location.trim().isEmpty()) completedFields++;
        if (website != null && !website.trim().isEmpty()) completedFields++;
        if (socialLinks != null && !socialLinks.isEmpty()) completedFields++;
        if (emailVerified != null && emailVerified) completedFields++;
        if (phoneVerified != null && phoneVerified) completedFields++;
        
        return (completedFields * 100) / totalFields;
    }
}

