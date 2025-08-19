package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

@Data
public class ArticleWithTagsDTO {
    @NotBlank(message = "文章标题不能为空")
    @Size(max = 200, message = "文章标题长度不能超过200字符")
    private String title;
    
    @Size(max = 500, message = "文章摘要长度不能超过500字符")
    private String summary;
    
    @NotBlank(message = "文章内容不能为空")
    private String content;
    
    private String coverImage;
    
    private Long authorId;
    
    private Long categoryId;
    
    private String status = "PUBLISHED";
    
    private Integer viewCount = 0;
    
    private Integer likeCount = 0;
    
    /**
     * 标签ID列表
     */
    private List<Long> tagIds;
}

