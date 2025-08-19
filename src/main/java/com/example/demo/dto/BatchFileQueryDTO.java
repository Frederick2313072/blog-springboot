package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BatchFileQueryDTO {
    
    /**
     * 查询的文件ID列表
     */
    @Size(max = 100, message = "批量查询文件数量不能超过100")
    private List<Long> fileIds;
    
    /**
     * 上传用户ID列表
     */
    private List<Long> userIds;
    
    /**
     * 业务类型列表
     */
    private List<String> businessTypes;
    
    /**
     * 文件状态列表
     */
    private List<String> statuses;
    
    /**
     * 文件扩展名列表
     */
    private List<String> extensions;
    
    /**
     * 最小文件大小（字节）
     */
    private Long minFileSize;
    
    /**
     * 最大文件大小（字节）
     */
    private Long maxFileSize;
    
    /**
     * 创建时间范围 - 开始时间
     */
    private LocalDateTime createTimeStart;
    
    /**
     * 创建时间范围 - 结束时间
     */
    private LocalDateTime createTimeEnd;
    
    /**
     * 关键词搜索（文件名）
     */
    private String keyword;
    
    /**
     * 是否包括已删除的文件
     */
    private Boolean includeDeleted = false;
    
    /**
     * 排序字段
     */
    private String orderBy = "createTime";
    
    /**
     * 排序方向
     */
    private String orderDirection = "desc";
    
    /**
     * 分页页码
     */
    private Long page = 1L;
    
    /**
     * 分页大小
     */
    private Long size = 10L;
}

