package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PasswordChangeDTO {
    
    /**
     * 当前密码
     */
    @NotBlank(message = "当前密码不能为空")
    private String currentPassword;
    
    /**
     * 新密码
     */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 50, message = "新密码长度必须在6-50个字符之间")
    @Pattern(
        regexp = "^(?=.*[a-zA-Z])(?=.*\\d)[A-Za-z\\d@$!%*?&]{6,}$",
        message = "新密码必须包含至少一个字母和一个数字"
    )
    private String newPassword;
    
    /**
     * 确认新密码
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
    
    /**
     * 验证新密码和确认密码是否一致
     */
    public boolean isPasswordMatched() {
        return newPassword != null && newPassword.equals(confirmPassword);
    }
    
    /**
     * 验证当前密码和新密码是否相同
     */
    public boolean isNewPasswordDifferent() {
        return currentPassword != null && newPassword != null && !currentPassword.equals(newPassword);
    }
    
    /**
     * 获取密码强度等级
     */
    public String getPasswordStrength() {
        if (newPassword == null || newPassword.isEmpty()) {
            return "WEAK";
        }
        
        int score = 0;
        
        // 长度检查
        if (newPassword.length() >= 8) score++;
        if (newPassword.length() >= 12) score++;
        
        // 字符类型检查
        if (newPassword.matches(".*[a-z].*")) score++; // 小写字母
        if (newPassword.matches(".*[A-Z].*")) score++; // 大写字母
        if (newPassword.matches(".*\\d.*")) score++;   // 数字
        if (newPassword.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>?].*")) score++; // 特殊字符
        
        if (score >= 5) return "STRONG";
        if (score >= 3) return "MEDIUM";
        return "WEAK";
    }
}

