package com.edu.common;

/**
 * 统一返回状态码枚举
 */
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    FAIL(400, "操作失败"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    VALIDATE_FAILED(1001, "参数校验失败"),
    USERNAME_EXISTS(2001, "用户名已存在"),
    USER_NOT_FOUND(2002, "用户不存在"),
    PASSWORD_ERROR(2003, "密码错误"),
    COURSE_FULL(3001, "课程已满员"),
    ENROLLMENT_EXISTS(3002, "已选过该课程"),
    ASSIGNMENT_DEADLINE(4001, "作业已过截止日期"),
    SUBMISSION_EXISTS(4002, "作业已提交");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}