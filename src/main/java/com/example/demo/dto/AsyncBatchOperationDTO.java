package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

@Data
public class AsyncBatchOperationDTO {
    
    @NotBlank(message = "操作类型不能为空")
    private String operationType; // UPLOAD, DELETE, STATUS_UPDATE
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 批量上传参数（当operationType为UPLOAD时）
     */
    private BatchFileUploadDTO uploadParams;
    
    /**
     * 批量删除参数（当operationType为DELETE时）
     */
    private BatchFileDeleteDTO deleteParams;
    
    /**
     * 批量状态更新参数（当operationType为STATUS_UPDATE时）
     */
    private BatchFileStatusDTO statusUpdateParams;
    
    /**
     * 任务描述
     */
    private String description;
    
    /**
     * 是否立即执行（false则加入队列等待）
     */
    private Boolean executeImmediately = true;
    
    /**
     * 任务优先级（1-10，10为最高优先级）
     */
    private Integer priority = 5;
    
    /**
     * 获取操作项目数量
     */
    public int getOperationCount() {
        return switch (operationType.toUpperCase()) {
            case "UPLOAD" -> uploadParams != null && uploadParams.getFiles() != null ? 
                             uploadParams.getFiles().size() : 0;
            case "DELETE" -> deleteParams != null && deleteParams.getFileIds() != null ? 
                             deleteParams.getFileIds().size() : 0;
            case "STATUS_UPDATE" -> statusUpdateParams != null && statusUpdateParams.getFileIds() != null ? 
                                   statusUpdateParams.getFileIds().size() : 0;
            default -> 0;
        };
    }
    
    /**
     * 获取操作描述
     */
    public String getOperationDescription() {
        String baseDesc = switch (operationType.toUpperCase()) {
            case "UPLOAD" -> "批量上传文件";
            case "DELETE" -> "批量删除文件";
            case "STATUS_UPDATE" -> "批量修改文件状态";
            default -> "批量操作";
        };
        
        int count = getOperationCount();
        return String.format("%s（%d个项目）", baseDesc, count);
    }
}

