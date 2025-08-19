package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_user_interaction_stats")
public class UserInteractionStats {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Integer totalLikesGiven;
    
    private Integer totalFavorites;
    
    private Integer totalShares;
    
    private Integer totalLikesReceived;
    
    private LocalDateTime updateTime;
}

