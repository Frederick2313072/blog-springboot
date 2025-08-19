package com.example.demo.dto;

import com.example.demo.entity.FileInfo;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FileResponseDTO {
    private Long id;
    private String originalName;
    private String savedName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private String fileExtension;
    private String businessType;
    private String accessUrl;
    private LocalDateTime createTime;
    
    public static FileResponseDTO from(FileInfo fileInfo, String accessUrl) {
        FileResponseDTO dto = new FileResponseDTO();
        dto.setId(fileInfo.getId());
        dto.setOriginalName(fileInfo.getOriginalName());
        dto.setSavedName(fileInfo.getSavedName());
        dto.setFilePath(fileInfo.getFilePath());
        dto.setFileSize(fileInfo.getFileSize());
        dto.setFileType(fileInfo.getFileType());
        dto.setFileExtension(fileInfo.getFileExtension());
        dto.setBusinessType(fileInfo.getBusinessType());
        dto.setAccessUrl(accessUrl);
        dto.setCreateTime(fileInfo.getCreateTime());
        return dto;
    }
}

