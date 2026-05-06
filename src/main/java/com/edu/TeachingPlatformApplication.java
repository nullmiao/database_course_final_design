package com.edu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 教学平台管理系统 - 主启动类
 */
@SpringBootApplication
@MapperScan("com.edu.mapper")
public class TeachingPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(TeachingPlatformApplication.class, args);
        System.out.println("==========================================");
        System.out.println("  教学平台管理系统启动成功！");
        System.out.println("  接口地址: http://localhost:8080/api");
        System.out.println("==========================================");
    }
}