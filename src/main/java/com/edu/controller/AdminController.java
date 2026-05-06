package com.edu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.common.*;
import com.edu.entity.*;
import com.edu.service.*;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员端控制器
 * 管理员：用户管理、课程管理、公告管理、数据统计
 */
@RestController
@RequestMapping("/api/admin")
@RequiredRole("ADMIN")
public class AdminController {

    private final UserService userService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final AdminService adminService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;
    private final AnnouncementService announcementService;

    public AdminController(UserService userService, StudentService studentService,
                           TeacherService teacherService, AdminService adminService,
                           CourseService courseService, EnrollmentService enrollmentService,
                           AssignmentService assignmentService, SubmissionService submissionService,
                           AnnouncementService announcementService) {
        this.userService = userService;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.adminService = adminService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.assignmentService = assignmentService;
        this.submissionService = submissionService;
        this.announcementService = announcementService;
    }

    // ==================== 用户管理 ====================

    /**
     * 获取所有用户列表（分页）
     */
    @GetMapping("/users")
    public Result<Page<User>> getAllUsers(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) String role) {
        Page<User> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (role != null && !role.isEmpty()) {
            wrapper.eq(User::getRole, role);
        }
        wrapper.orderByDesc(User::getCreateTime);
        userService.page(pageInfo, wrapper);
        return Result.success(pageInfo);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/user/{userId}")
    public Result<Map<String, Object>> getUserDetail(@PathVariable Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }

        Map<String, Object> detail = new HashMap<>();
        detail.put("user", user);

        // 根据角色查询详细信息
        switch (user.getRole()) {
            case "STUDENT" -> detail.put("profile", studentService.getByUserId(userId));
            case "TEACHER" -> detail.put("profile", teacherService.getByUserId(userId));
            case "ADMIN" -> detail.put("profile", adminService.getByUserId(userId));
        }
        return Result.success(detail);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/user/{userId}")
    public Result<Void> deleteUser(@PathVariable Long userId) {
        userService.removeById(userId);
        return Result.success("删除用户成功", null);
    }

    // ==================== 课程管理 ====================

    /**
     * 获取所有课程列表（分页）
     */
    @GetMapping("/courses")
    public Result<Page<Course>> getAllCourses(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        Page<Course> pageInfo = new Page<>(page, size);
        courseService.page(pageInfo,
                new LambdaQueryWrapper<Course>().orderByDesc(Course::getCourseId));
        return Result.success(pageInfo);
    }

    /**
     * 添加课程
     */
    @PostMapping("/course")
    public Result<Void> addCourse(@RequestBody Course course) {
        courseService.save(course);
        return Result.success("添加课程成功", null);
    }

    /**
     * 修改课程
     */
    @PutMapping("/course")
    public Result<Void> updateCourse(@RequestBody Course course) {
        courseService.updateById(course);
        return Result.success("修改课程成功", null);
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/course/{courseId}")
    public Result<Void> deleteCourse(@PathVariable Long courseId) {
        courseService.removeById(courseId);
        return Result.success("删除课程成功", null);
    }

    // ==================== 公告管理 ====================

    /**
     * 发布公告
     */
    @PostMapping("/announcement")
    public Result<Void> publishAnnouncement(@RequestBody Announcement announcement) {
        announcement.setPublisherId(AdminController.getCurrentAdminId());
        announcement.setPublisherRole("ADMIN");
        announcementService.save(announcement);
        return Result.success("发布公告成功", null);
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/announcement/{announcementId}")
    public Result<Void> deleteAnnouncement(@PathVariable Long announcementId) {
        announcementService.removeById(announcementId);
        return Result.success("删除公告成功", null);
    }

    // ==================== 数据统计 ====================

    /**
     * 获取系统数据统计
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 用户统计
        long studentCount = userService.count(new LambdaQueryWrapper<User>().eq(User::getRole, "STUDENT"));
        long teacherCount = userService.count(new LambdaQueryWrapper<User>().eq(User::getRole, "TEACHER"));
        long adminCount = userService.count(new LambdaQueryWrapper<User>().eq(User::getRole, "ADMIN"));

        stats.put("studentCount", studentCount);
        stats.put("teacherCount", teacherCount);
        stats.put("adminCount", adminCount);
        stats.put("totalUser", studentCount + teacherCount + adminCount);

        // 课程统计
        long courseCount = courseService.count();
        stats.put("courseCount", courseCount);

        // 选课统计
        long enrollmentCount = enrollmentService.count();
        stats.put("enrollmentCount", enrollmentCount);

        // 作业统计
        long assignmentCount = assignmentService.count();
        long submissionCount = submissionService.count();
        stats.put("assignmentCount", assignmentCount);
        stats.put("submissionCount", submissionCount);

        // 公告统计
        long announcementCount = announcementService.count();
        stats.put("announcementCount", announcementCount);

        return Result.success(stats);
    }

    /**
     * 获取当前管理员ID
     */
    private static Long getCurrentAdminId() {
        Admin admin = new Admin(); // Simplified, real impl would look up from user context
        return UserContext.getUserId();
    }
}