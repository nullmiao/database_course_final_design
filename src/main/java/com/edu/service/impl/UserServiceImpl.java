package com.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.edu.common.ResultCode;
import com.edu.common.RoleEnum;
import com.edu.dto.LoginDTO;
import com.edu.dto.RegisterDTO;
import com.edu.entity.*;
import com.edu.exception.BusinessException;
import com.edu.mapper.*;
import com.edu.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final AdminMapper adminMapper;

    public UserServiceImpl(UserMapper userMapper, StudentMapper studentMapper,
                           TeacherMapper teacherMapper, AdminMapper adminMapper) {
        this.userMapper = userMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.adminMapper = adminMapper;
    }

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        // 根据用户名查询用户
        User user = getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 校验密码
        if (!user.getPassword().equals(loginDTO.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        // 根据角色查询详细信息
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("role", user.getRole());

        // 根据角色返回对应的详细信息
        switch (RoleEnum.getByCode(user.getRole())) {
            case STUDENT -> {
                Student student = studentMapper.selectOne(
                        new LambdaQueryWrapper<Student>().eq(Student::getUserId, user.getUserId()));
                if (student != null) {
                    result.put("studentId", student.getStudentId());
                    result.put("name", student.getName());
                    result.put("studentNo", student.getStudentNo());
                }
            }
            case TEACHER -> {
                Teacher teacher = teacherMapper.selectOne(
                        new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, user.getUserId()));
                if (teacher != null) {
                    result.put("teacherId", teacher.getTeacherId());
                    result.put("name", teacher.getName());
                    result.put("teacherNo", teacher.getTeacherNo());
                }
            }
            case ADMIN -> {
                Admin admin = adminMapper.selectOne(
                        new LambdaQueryWrapper<Admin>().eq(Admin::getUserId, user.getUserId()));
                if (admin != null) {
                    result.put("adminId", admin.getAdminId());
                    result.put("name", admin.getName());
                    result.put("adminNo", admin.getAdminNo());
                }
            }
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        if (getByUsername(registerDTO.getUsername()) != null) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        // 创建用户
        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);
        userMapper.insert(user);

        // 根据角色创建对应的详细信息
        switch (RoleEnum.getByCode(registerDTO.getRole())) {
            case STUDENT -> {
                Student student = new Student();
                student.setUserId(user.getUserId());
                student.setStudentNo(registerDTO.getStudentNo());
                student.setName(registerDTO.getName());
                student.setGender(registerDTO.getGender());
                student.setStudentClass(registerDTO.getStudentClass());
                student.setMajor(registerDTO.getMajor());
                studentMapper.insert(student);
            }
            case TEACHER -> {
                Teacher teacher = new Teacher();
                teacher.setUserId(user.getUserId());
                teacher.setTeacherNo(registerDTO.getTeacherNo());
                teacher.setName(registerDTO.getName());
                teacher.setDepartment(registerDTO.getDepartment());
                teacher.setTitle(registerDTO.getTitle());
                teacherMapper.insert(teacher);
            }
            case ADMIN -> {
                Admin admin = new Admin();
                admin.setUserId(user.getUserId());
                admin.setAdminNo(registerDTO.getAdminNo());
                admin.setName(registerDTO.getName());
                admin.setLevel(registerDTO.getLevel());
                adminMapper.insert(admin);
            }
        }
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }
}