package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_user_profile_history")
public class UserProfileHistory {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String fieldName;
    
    private String oldValue;
    
    private String newValue;
    
    private String changeReason;
    
    private Long operatorId;
    
    private LocalDateTime changeTime;
    
    private String ipAddress;
    
    private String userAgent;
}

