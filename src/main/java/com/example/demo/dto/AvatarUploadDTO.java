package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class AvatarUploadDTO {
    
    /**
     * 头像文件
     */
    @NotNull(message = "头像文件不能为空")
    private MultipartFile avatarFile;
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 是否裁剪
     */
    private Boolean cropAvatar = false;
    
    /**
     * 裁剪参数（如果需要裁剪）
     */
    private Integer cropX = 0;
    private Integer cropY = 0;
    private Integer cropWidth;
    private Integer cropHeight;
    
    /**
     * 验证头像文件是否有效
     */
    public boolean isValidAvatarFile() {
        if (avatarFile == null || avatarFile.isEmpty()) {
            return false;
        }
        
        // 检查文件大小（最大5MB）
        if (avatarFile.getSize() > 5 * 1024 * 1024) {
            return false;
        }
        
        // 检查文件类型
        String contentType = avatarFile.getContentType();
        if (contentType == null) {
            return false;
        }
        
        return contentType.equals("image/jpeg") || 
               contentType.equals("image/png") || 
               contentType.equals("image/gif") || 
               contentType.equals("image/webp");
    }
    
    /**
     * 获取文件扩展名
     */
    public String getFileExtension() {
        if (avatarFile == null || avatarFile.getOriginalFilename() == null) {
            return null;
        }
        
        String originalFilename = avatarFile.getOriginalFilename();
        int lastDotIndex = originalFilename.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return originalFilename.substring(lastDotIndex + 1).toLowerCase();
        }
        
        return null;
    }
    
    /**
     * 验证裁剪参数
     */
    public boolean isValidCropParams() {
        if (!cropAvatar) {
            return true; // 不裁剪时总是有效
        }
        
        return cropX != null && cropX >= 0 &&
               cropY != null && cropY >= 0 &&
               cropWidth != null && cropWidth > 0 &&
               cropHeight != null && cropHeight > 0;
    }
}

