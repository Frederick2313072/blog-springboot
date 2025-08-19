package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

@Data
public class UserProfileUpdateDTO {
    
    /**
     * 昵称
     */
    @Size(min = 2, max = 50, message = "昵称长度必须在2-50个字符之间")
    private String nickname;
    
    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;
    
    /**
     * 性别：MALE, FEMALE, OTHER
     */
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "性别只能是MALE、FEMALE或OTHER")
    private String gender;
    
    /**
     * 生日
     */
    private LocalDate birthday;
    
    /**
     * 手机号码
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号码格式不正确")
    private String phone;
    
    /**
     * 个人简介
     */
    @Size(max = 500, message = "个人简介不能超过500个字符")
    private String bio;
    
    /**
     * 所在地
     */
    @Size(max = 100, message = "所在地不能超过100个字符")
    private String location;
    
    /**
     * 个人网站
     */
    @Pattern(regexp = "^https?://.*$", message = "个人网站必须以http://或https://开头")
    @Size(max = 200, message = "个人网站长度不能超过200个字符")
    private String website;
    
    /**
     * 社交链接
     */
    private Map<String, String> socialLinks;
    
    /**
     * 隐私设置
     */
    private Map<String, Object> privacySettings;
    
    /**
     * 验证生日是否合理
     */
    public boolean isValidBirthday() {
        if (birthday == null) {
            return true; // 允许为空
        }
        
        LocalDate now = LocalDate.now();
        LocalDate minDate = now.minusYears(120); // 最大120岁
        LocalDate maxDate = now.minusYears(13);  // 最小13岁
        
        return birthday.isAfter(minDate) && birthday.isBefore(maxDate);
    }
    
    /**
     * 获取验证过的社交链接（只保留有效的链接）
     */
    public Map<String, String> getValidatedSocialLinks() {
        if (socialLinks == null) {
            return null;
        }
        
        return socialLinks.entrySet().stream()
            .filter(entry -> entry.getValue() != null && !entry.getValue().trim().isEmpty())
            .filter(entry -> isValidSocialLink(entry.getKey(), entry.getValue()))
            .collect(java.util.stream.Collectors.toMap(
                Map.Entry::getKey, 
                Map.Entry::getValue
            ));
    }
    
    /**
     * 验证社交链接是否有效
     */
    private boolean isValidSocialLink(String platform, String link) {
        if (link == null || link.trim().isEmpty()) {
            return false;
        }
        
        switch (platform.toLowerCase()) {
            case "weibo":
                return link.matches("^https://weibo\\.com/.*");
            case "github":
                return link.matches("^https://github\\.com/.*");
            case "twitter":
                return link.matches("^https://twitter\\.com/.*") || link.matches("^https://x\\.com/.*");
            case "linkedin":
                return link.matches("^https://www\\.linkedin\\.com/.*");
            case "qq":
                return link.matches("^\\d{5,12}$"); // QQ号码
            case "wechat":
                return link.matches("^[a-zA-Z0-9_-]{6,20}$"); // 微信号
            default:
                return link.startsWith("http://") || link.startsWith("https://");
        }
    }
    
    /**
     * 获取默认的隐私设置
     */
    public Map<String, Object> getDefaultPrivacySettings() {
        Map<String, Object> defaults = new java.util.HashMap<>();
        defaults.put("showEmail", false);
        defaults.put("showPhone", false);
        defaults.put("showBirthday", false);
        defaults.put("showLocation", true);
        defaults.put("showWebsite", true);
        defaults.put("showSocialLinks", true);
        defaults.put("allowSearch", true);
        defaults.put("allowContact", true);
        return defaults;
    }
}

