package com.edu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 课程表实体类
 */
@Data
@TableName("course")
public class Course {
    @TableId(type = IdType.AUTO)
    private Long courseId;

    private String courseName;

    private Long teacherId;

    private BigDecimal credit;

    private String semester;

    private Integer maxStudent;

    private String description;
}