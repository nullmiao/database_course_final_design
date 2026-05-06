package com.edu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.edu.entity.Admin;

/**
 * 管理员服务接口
 */
public interface AdminService extends IService<Admin> {

    /**
     * 根据用户ID查询管理员
     */
    Admin getByUserId(Long userId);
}