package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AsyncTaskQueryDTO {
    
    /**
     * 任务ID列表
     */
    private List<String> taskIds;
    
    /**
     * 任务类型列表
     */
    private List<String> taskTypes;
    
    /**
     * 任务状态列表
     */
    private List<String> taskStatuses;
    
    /**
     * 用户ID列表
     */
    private List<Long> userIds;
    
    /**
     * 创建时间范围 - 开始时间
     */
    private LocalDateTime createTimeStart;
    
    /**
     * 创建时间范围 - 结束时间
     */
    private LocalDateTime createTimeEnd;
    
    /**
     * 执行时间范围 - 开始时间
     */
    private LocalDateTime startTimeStart;
    
    /**
     * 执行时间范围 - 结束时间
     */
    private LocalDateTime startTimeEnd;
    
    /**
     * 是否只查询活跃任务（PENDING, RUNNING）
     */
    private Boolean activeOnly = false;
    
    /**
     * 是否只查询我的任务
     */
    private Long currentUserId;
    
    /**
     * 最小进度百分比
     */
    private Integer minProgressPercent;
    
    /**
     * 最大进度百分比
     */
    private Integer maxProgressPercent;
    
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

