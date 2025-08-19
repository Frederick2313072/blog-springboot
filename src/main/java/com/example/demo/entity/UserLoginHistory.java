package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_user_login_history")
public class UserLoginHistory {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private LocalDateTime loginTime;
    
    private LocalDateTime logoutTime;
    
    private String ipAddress;
    
    private String userAgent;
    
    private String loginDevice;
    
    private String loginLocation;
    
    private String loginStatus;
    
    private Long sessionDuration;
}

