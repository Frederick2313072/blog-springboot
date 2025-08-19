package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_search_statistics")
public class SearchStatistics {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String searchKeyword;
    
    private Integer searchCount;
    
    private LocalDateTime firstSearchTime;
    
    private LocalDateTime lastSearchTime;
    
    private Integer resultCount;
}

