package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileOperationResultDTO {
    
    /**
     * 文件ID（用于已存在的文件操作）
     */
    private Long fileId;
    
    /**
     * 文件名（用于上传操作）
     */
    private String fileName;
    
    /**
     * 操作是否成功
     */
    private Boolean success;
    
    /**
     * 错误信息（失败时）
     */
    private String errorMessage;
    
    /**
     * 文件信息（上传成功时）
     */
    private FileResponseDTO fileInfo;
    
    /**
     * 创建成功结果
     */
    public static FileOperationResultDTO success(Long fileId, String fileName, FileResponseDTO fileInfo) {
        FileOperationResultDTO result = new FileOperationResultDTO();
        result.setFileId(fileId);
        result.setFileName(fileName);
        result.setSuccess(true);
        result.setFileInfo(fileInfo);
        return result;
    }
    
    /**
     * 创建失败结果
     */
    public static FileOperationResultDTO failure(Long fileId, String fileName, String errorMessage) {
        FileOperationResultDTO result = new FileOperationResultDTO();
        result.setFileId(fileId);
        result.setFileName(fileName);
        result.setSuccess(false);
        result.setErrorMessage(errorMessage);
        return result;
    }
}

