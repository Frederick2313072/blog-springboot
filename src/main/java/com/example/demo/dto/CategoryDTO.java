package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class CategoryDTO {
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称长度不能超过100字符")
    private String name;
    
    @Size(max = 500, message = "分类描述长度不能超过500字符")
    private String description;
    
    private Integer sortOrder = 0;
    
    private String status = "ACTIVE";
}

