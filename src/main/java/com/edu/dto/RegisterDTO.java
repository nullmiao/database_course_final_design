package com.edu.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 注册请求DTO
 */
@Data
public class RegisterDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "角色不能为空")
    private String role;          // STUDENT / TEACHER / ADMIN

    private String phone;
    private String email;

    // 学生扩展字段
    private String studentNo;     // 学号
    private String name;          // 姓名
    private String gender;
    private String studentClass;  // 班级
    private String major;

    // 教师扩展字段
    private String teacherNo;     // 教师编号
    private String department;
    private String title;

    // 管理员扩展字段
    private String adminNo;       // 管理员编号
    private String level;
}