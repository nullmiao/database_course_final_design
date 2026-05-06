package com.edu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.edu.entity.Student;

/**
 * 学生服务接口
 */
public interface StudentService extends IService<Student> {

    /**
     * 根据用户ID查询学生
     */
    Student getByUserId(Long userId);
}