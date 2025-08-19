package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileExistCheckDTO {
    
    /**
     * 文件ID
     */
    private Long fileId;
    
    /**
     * 文件是否存在
     */
    private Boolean exists;
    
    /**
     * 额外信息（可选）
     */
    private String message;
    
    public FileExistCheckDTO(Long fileId, Boolean exists) {
        this.fileId = fileId;
        this.exists = exists;
        this.message = exists ? "文件存在" : "文件不存在或已被删除";
    }
}

