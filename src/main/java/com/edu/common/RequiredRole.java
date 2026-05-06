package com.edu.common;

import java.lang.annotation.*;

/**
 * 权限校验注解，标注在Controller方法上，指定需要的角色
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiredRole {
    /**
     * 需要的角色，支持多个角色（满足其一即可）
     */
    String[] value() default {};

    /**
     * 是否必须登录
     */
    boolean required() default true;
}