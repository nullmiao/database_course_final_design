package com.edu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.edu.entity.User;
import com.edu.dto.LoginDTO;
import com.edu.dto.RegisterDTO;

import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     */
    Map<String, Object> login(LoginDTO loginDTO);

    /**
     * 用户注册
     */
    void register(RegisterDTO registerDTO);

    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);
}