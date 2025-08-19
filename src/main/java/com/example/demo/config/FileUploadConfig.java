package com.example.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadConfig {
    
    /**
     * 文件存储路径
     */
    private String path = "uploads/";
    
    /**
     * 最大文件大小（字节）
     */
    private Long maxSize = 10485760L; // 10MB
    
    /**
     * 允许的文件扩展名
     */
    private String allowedExtensions = "jpg,jpeg,png,gif,bmp,pdf,txt,doc,docx,xls,xlsx,ppt,pptx";
    
    /**
     * 图片文件扩展名
     */
    private String imageExtensions = "jpg,jpeg,png,gif,bmp";
    
    /**
     * 文件访问路径
     */
    private String accessPath = "/files/**";
    
    /**
     * 获取允许的扩展名列表
     */
    public List<String> getAllowedExtensionList() {
        return Arrays.asList(allowedExtensions.toLowerCase().split(","));
    }
    
    /**
     * 获取图片扩展名列表
     */
    public List<String> getImageExtensionList() {
        return Arrays.asList(imageExtensions.toLowerCase().split(","));
    }
    
    /**
     * 检查文件扩展名是否允许
     */
    public boolean isAllowedExtension(String extension) {
        return getAllowedExtensionList().contains(extension.toLowerCase());
    }
    
    /**
     * 检查是否为图片文件
     */
    public boolean isImageFile(String extension) {
        return getImageExtensionList().contains(extension.toLowerCase());
    }
}

