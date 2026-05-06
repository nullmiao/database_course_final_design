package com.edu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 学生表实体类
 */
@Data
@TableName("student")
public class Student {
    @TableId(type = IdType.AUTO)
    private Long studentId;

    private Long userId;

    private String studentNo;

    private String name;

    private String gender;

    @TableField("class")
    private String studentClass;

    private String major;
}