package com.edu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告表实体类
 */
@Data
@TableName("announcement")
public class Announcement {
    @TableId(type = IdType.AUTO)
    private Long announcementId;

    private Long publisherId;

    private String publisherRole;

    private String title;

    private String content;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime publishTime;

    private String targetRole;
}