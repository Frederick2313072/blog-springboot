package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Data
public class AsyncBatchDeleteRequestDTO {
    
    @NotEmpty(message = "文件ID列表不能为空")
    private List<Long> fileIds;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 是否强制删除（管理员权限）
     */
    private Boolean forceDelete = false;
    
    /**
     * 删除原因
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

