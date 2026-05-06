package com.edu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 选课表实体类
 */
@Data
@TableName("enrollment")
public class Enrollment {
    @TableId(type = IdType.AUTO)
    private Long enrollmentId;

    private Long studentId;

    private Long courseId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime enrollTime;

    private BigDecimal score;
}