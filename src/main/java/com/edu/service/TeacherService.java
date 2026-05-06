package com.edu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.edu.entity.Teacher;

/**
 * 教师服务接口
 */
public interface TeacherService extends IService<Teacher> {

    /**
     * 根据用户ID查询教师
     */
    Teacher getByUserId(Long userId);
}