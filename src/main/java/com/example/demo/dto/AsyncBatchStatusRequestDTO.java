package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

@Data
public class AsyncBatchStatusRequestDTO {
    
    @NotEmpty(message = "文件ID列表不能为空")
    private List<Long> fileIds;
    
    @NotBlank(message = "目标状态不能为空")
    private String targetStatus;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 是否管理员操作
     */
    private Boolean isAdminOperation = false;
    
    /**
     * 操作原因
     */
    private String reason;
    
    /**
     * 任务描述
     */
    private String description;
    
    /**
     * 是否立即执行
     */
    private Boolean executeImmediately = true;
}

