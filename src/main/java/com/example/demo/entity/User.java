package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@TableName("t_user")
public class User {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码（BCrypt加密）
     */
    private String password;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 角色：USER, ADMIN
     */
    private String role;
    
    /**
     * 性别：MALE, FEMALE, OTHER
     */
    private String gender;
    
    /**
     * 生日
     */
    private LocalDate birthday;
    
    /**
     * 手机号码
     */
    private String phone;
    
    /**
     * 个人简介
     */
    private String bio;
    
    /**
     * 所在地
     */
    private String location;
    
    /**
     * 个人网站
     */
    private String website;
    
    /**
     * 社交链接（JSON格式存储）
     */
    private String socialLinks;
    
    /**
     * 用户状态：ACTIVE, INACTIVE, BANNED
     */
    private String status;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 最后登录IP
     */
    private String lastLoginIp;
    
    /**
     * 邮箱是否已验证
     */
    private Boolean emailVerified;
    
    /**
     * 手机号是否已验证
     */
    private Boolean phoneVerified;
    
    /**
     * 资料是否完善
     */
    private Boolean profileCompleted;
    
    /**
     * 隐私设置（JSON格式存储）
     */
    private String privacySettings;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
