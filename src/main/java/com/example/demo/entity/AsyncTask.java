package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_async_task")
public class AsyncTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String taskId;
    
    private String taskType;
    
    private String taskStatus;
    
    private Integer progressPercent;
    
    private Integer totalCount;
    
    private Integer processedCount;
    
    private Integer successCount;
    
    private Integer failureCount;
    
    private Long userId;
    
    private String taskParams;
    
    private String taskResult;
    
    private String errorMessage;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}

