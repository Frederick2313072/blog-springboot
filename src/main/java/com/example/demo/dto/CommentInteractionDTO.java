package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentInteractionDTO {
    
    @NotNull(message = "评论ID不能为空")
    private Long commentId;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    // 操作类型：LIKE, UNLIKE
    private String actionType;
}

