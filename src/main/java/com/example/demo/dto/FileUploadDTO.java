package com.example.demo.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotNull;

@Data
public class FileUploadDTO {
    
    @NotNull(message = "文件不能为空")
    private MultipartFile file;
    
    /**
     * 业务类型：AVATAR, ARTICLE_COVER, COMMON
     */
    private String businessType = "COMMON";
    
    /**
     * 上传用户ID
     */
    private Long uploadUserId;
}

