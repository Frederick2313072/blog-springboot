package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class CommentDTO {
    @NotNull(message = "文章ID不能为空")
    private Long articleId;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    private Long parentId;
    
    @NotBlank(message = "评论内容不能为空")
    @Size(min = 1, max = 1000, message = "评论内容长度必须在1-1000字符之间")
    private String content;
    
    private String status = "APPROVED";
}

