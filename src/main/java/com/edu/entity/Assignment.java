package com.edu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 作业表实体类
 */
@Data
@TableName("assignment")
public class Assignment {
    @TableId(type = IdType.AUTO)
    private Long assignmentId;

    private Long courseId;

    private String title;

    private String content;

    private LocalDateTime deadline;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime publishTime;
}