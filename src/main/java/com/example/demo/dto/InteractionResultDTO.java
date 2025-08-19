package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InteractionResultDTO {
    
    private Boolean success;
    
    private String message;
    
    private String actionType;
    
    // 操作后的统计数据
    private Integer currentCount;
    
    // 用户当前状态
    private Boolean currentUserStatus; // 当前用户是否已点赞/收藏
    
    private LocalDateTime operationTime;
    
    public static InteractionResultDTO success(String actionType, Integer currentCount, Boolean currentUserStatus, String message) {
        InteractionResultDTO result = new InteractionResultDTO();
        result.setSuccess(true);
        result.setActionType(actionType);
        result.setCurrentCount(currentCount);
        result.setCurrentUserStatus(currentUserStatus);
        result.setMessage(message);
        result.setOperationTime(LocalDateTime.now());
        return result;
    }
    
    public static InteractionResultDTO failure(String actionType, String message) {
        InteractionResultDTO result = new InteractionResultDTO();
        result.setSuccess(false);
        result.setActionType(actionType);
        result.setMessage(message);
        result.setOperationTime(LocalDateTime.now());
        return result;
    }
}

