package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Data
public class BatchFileStatusDTO {
    
    @NotEmpty(message = "文件ID列表不能为空")
    @Size(min = 1, max = 100, message = "批量修改状态文件数量必须在1-100之间")
    private List<Long> fileIds;
    
    /**
     * 目标状态：ACTIVE, DELETED, DISABLED
     */
    @NotBlank(message = "目标状态不能为空")
    private String targetStatus;
    
    /**
     * 操作用户ID
     */
    @NotNull(message = "操作用户ID不能为空")
    private Long operatorUserId;
    
    /**
     * 是否管理员操作
     */
    private Boolean isAdminOperation = false;
    
    /**
     * 操作原因（可选）
     */
    private String operationReason;
}

