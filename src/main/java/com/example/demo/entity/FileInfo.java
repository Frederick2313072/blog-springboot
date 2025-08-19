package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_file")
public class FileInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String originalName;
    
    private String savedName;
    
    private String filePath;
    
    private Long fileSize;
    
    private String fileType;
    
    private String fileExtension;
    
    private Long uploadUserId;
    
    private String businessType;
    
    private String status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}

