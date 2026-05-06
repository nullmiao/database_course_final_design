package com.edu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 管理员表实体类
 */
@Data
@TableName("admin")
public class Admin {
    @TableId(type = IdType.AUTO)
    private Long adminId;

    private Long userId;

    private String adminNo;

    private String name;

    private String level;
}