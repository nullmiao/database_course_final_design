package com.edu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作业提交表实体类
 */
@Data
@TableName("submission")
public class Submission {
    @TableId(type = IdType.AUTO)
    private Long submissionId;

    private Long assignmentId;

    private Long studentId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime submitTime;

    private String content;

    private BigDecimal score;
}