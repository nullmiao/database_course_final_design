package com.edu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.edu.entity.Enrollment;
import com.edu.mapper.EnrollmentMapper;
import com.edu.service.EnrollmentService;
import org.springframework.stereotype.Service;

/**
 * 选课服务实现类
 */
@Service
public class EnrollmentServiceImpl extends ServiceImpl<EnrollmentMapper, Enrollment> implements EnrollmentService {

    private final EnrollmentMapper enrollmentMapper;

    public EnrollmentServiceImpl(EnrollmentMapper enrollmentMapper) {
        this.enrollmentMapper = enrollmentMapper;
    }
}