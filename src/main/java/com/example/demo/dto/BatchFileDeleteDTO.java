package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Data
public class BatchFileDeleteDTO {
    
    @NotEmpty(message = "文件ID列表不能为空")
    @Size(min = 1, max = 50, message = "批量删除文件数量必须在1-50之间")
    private List<Long> fileIds;
    
    /**
     * 操作用户ID
     */
    @NotNull(message = "操作用户ID不能为空")
    private Long operatorUserId;
    
    /**
     * 是否强制删除（管理员权限）
     */
    private Boolean forceDelete = false;
    
    /**
     * 删除原因（可选）
     */
    private String deleteReason;
}

