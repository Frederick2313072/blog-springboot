package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Data
public class BatchTaskCancelDTO {
    
    @NotEmpty(message = "任务ID列表不能为空")
    private List<String> taskIds;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 取消原因（可选）
     */
    private String cancelReason;
}

