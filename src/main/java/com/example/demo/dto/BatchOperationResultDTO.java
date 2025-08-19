package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BatchOperationResultDTO {
    
    /**
     * 操作类型：UPLOAD, DELETE, STATUS_UPDATE
     */
    private String operationType;
    
    /**
     * 总文件数量
     */
    private Integer totalCount;
    
    /**
     * 成功数量
     */
    private Integer successCount;
    
    /**
     * 失败数量
     */
    private Integer failureCount;
    
    /**
     * 操作时间
     */
    private LocalDateTime operationTime;
    
    /**
     * 操作用户ID
     */
    private Long operatorUserId;
    
    /**
     * 各文件操作结果详情
     */
    private List<FileOperationResultDTO> results;
    
    /**
     * 成功的文件列表
     */
    private List<FileResponseDTO> successFiles;
    
    /**
     * 失败的文件列表和原因
     */
    private List<FileOperationResultDTO> failureFiles;
    
    public BatchOperationResultDTO() {
        this.operationTime = LocalDateTime.now();
    }
    
    /**
     * 构造方法
     */
    public BatchOperationResultDTO(String operationType, Long operatorUserId) {
        this();
        this.operationType = operationType;
        this.operatorUserId = operatorUserId;
    }
    
    /**
     * 计算成功率
     */
    public Double getSuccessRate() {
        if (totalCount == null || totalCount == 0) {
            return 0.0;
        }
        return (double) successCount / totalCount * 100;
    }
    
    /**
     * 获取操作摘要
     */
    public String getOperationSummary() {
        return String.format("%s操作完成：总数%d，成功%d，失败%d，成功率%.1f%%", 
                operationType, totalCount, successCount, failureCount, getSuccessRate());
    }
}

