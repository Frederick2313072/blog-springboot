package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_article") // 对应数据库中的 't_article' 表
public class Article {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id;

    private String title;
    
    private String summary;

    private String content;
    
    private String coverImage;

    private Long authorId;
    
    private Long categoryId;
    
    private String status;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer favoriteCount;
    
    private Integer shareCount;

    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
