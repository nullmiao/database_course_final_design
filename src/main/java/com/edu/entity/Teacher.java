package com.edu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 教师表实体类
 */
@Data
@TableName("teacher")
public class Teacher {
    @TableId(type = IdType.AUTO)
    private Long teacherId;

    private Long userId;

    private String teacherNo;

    private String name;

    private String department;

    private String title;
}