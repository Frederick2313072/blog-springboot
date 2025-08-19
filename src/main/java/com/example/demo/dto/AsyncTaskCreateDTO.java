package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class AsyncTaskCreateDTO {
    
    @NotBlank(message = "任务类型不能为空")
    private String taskType;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 任务参数（JSON格式）
     */
    private String taskParams;
    
    /**
     * 任务描述
     */
    private String description;
    
    /**
     * 预估总数（可选）
     */
    private Integer estimatedTotal;
}

