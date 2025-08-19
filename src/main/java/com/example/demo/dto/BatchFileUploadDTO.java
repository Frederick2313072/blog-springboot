package com.example.demo.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Data
public class BatchFileUploadDTO {
    
    @NotNull(message = "文件列表不能为空")
    @Size(min = 1, max = 10, message = "批量上传文件数量必须在1-10之间")
    private List<MultipartFile> files;
    
    /**
     * 业务类型：AVATAR, ARTICLE_COVER, COMMON
     */
    private String businessType = "COMMON";
    
    /**
     * 上传用户ID
     */
    @NotNull(message = "上传用户ID不能为空")
    private Long uploadUserId;
    
    /**
     * 是否覆盖同名文件
     */
    private Boolean overwriteExisting = false;
}

