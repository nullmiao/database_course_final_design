package com.edu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表实体类
 */
@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long userId;

    private String username;

    private String password;

    private String role;

    private String phone;

    private String email;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}