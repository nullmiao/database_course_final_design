package com.edu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.common.*;
import com.edu.entity.*;
import com.edu.service.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端控制器
 * 学生：查看个人信息、选课、退课、提交作业、查看成绩
 */
@RestController
@RequestMapping("/api/student")
@RequiredRole("STUDENT")
public class StudentController {

    private final StudentService studentService;
    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;

    public StudentController(StudentService studentService, UserService userService,
                             CourseService courseService, EnrollmentService enrollmentService,
                             AssignmentService assignmentService, SubmissionService submissionService) {
        this.studentService = studentService;
        this.userService = userService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.assignmentService = assignmentService;
        this.submissionService = submissionService;
    }

    /**
     * 获取当前登录学生信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getStudentInfo() {
        Long userId = UserContext.getUserId();
        Student student = studentService.getByUserId(userId);
        User user = userService.getById(userId);

        Map<String, Object> info = new HashMap<>();
        if (student != null) {
            info.put("studentId", student.getStudentId());
            info.put("studentNo", student.getStudentNo());
            info.put("name", student.getName());
            info.put("gender", student.getGender());
            info.put("studentClass", student.getStudentClass());
            info.put("major", student.getMajor());
        }
        if (user != null) {
            info.put("phone", user.getPhone());
            info.put("email", user.getEmail());
        }
        return Result.success(info);
    }

    /**
     * 修改个人信息
     */
    @PutMapping("/info")
    public Result<Void> updateInfo(@RequestBody Student student) {
        Long userId = UserContext.getUserId();
        Student existStudent = studentService.getByUserId(userId);
        if (existStudent != null) {
            student.setStudentId(existStudent.getStudentId());
            student.setUserId(userId);
            studentService.updateById(student);
        }
        return Result.success();
    }

    /**
     * 获取所有可选课程列表
     */
    @GetMapping("/courses")
    public Result<List<Course>> getAvailableCourses() {
        // 获取所有课程
        List<Course> allCourses = courseService.list();

        // 获取当前学生已选课程ID
        Student student = studentService.getByUserId(UserContext.getUserId());
        if (student != null) {
            List<Enrollment> enrollments = enrollmentService.list(
                    new LambdaQueryWrapper<Enrollment>().eq(Enrollment::getStudentId, student.getStudentId()));
            // 标记已选课程
            for (Course course : allCourses) {
                boolean enrolled = enrollments.stream()
                        .anyMatch(e -> e.getCourseId().equals(course.getCourseId()));
                Map<String, Object> extra = Map.of("enrolled", enrolled);
            }
        }
        return Result.success(allCourses);
    }

    /**
     * 选课
     */
    @PostMapping("/enroll/{courseId}")
    public Result<Void> enrollCourse(@PathVariable Long courseId) {
        Student student = studentService.getByUserId(UserContext.getUserId());
        if (student == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }

        Course course = courseService.getById(courseId);
        if (course == null) {
            return Result.fail(ResultCode.NOT_FOUND, "课程不存在");
        }

        // 检查是否已选该课程
        long count = enrollmentService.count(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getStudentId, student.getStudentId())
                        .eq(Enrollment::getCourseId, courseId));
        if (count > 0) {
            return Result.fail(ResultCode.ENROLLMENT_EXISTS);
        }

        // 检查课程是否已满
        long enrolledCount = enrollmentService.count(
                new LambdaQueryWrapper<Enrollment>().eq(Enrollment::getCourseId, courseId));
        if (enrolledCount >= course.getMaxStudent()) {
            return Result.fail(ResultCode.COURSE_FULL);
        }

        // 添加选课记录
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(student.getStudentId());
        enrollment.setCourseId(courseId);
        enrollmentService.save(enrollment);

        return Result.success("选课成功", null);
    }

    /**
     * 退课
     */
    @DeleteMapping("/enroll/{courseId}")
    public Result<Void> dropCourse(@PathVariable Long courseId) {
        Student student = studentService.getByUserId(UserContext.getUserId());
        if (student == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }

        enrollmentService.remove(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getStudentId, student.getStudentId())
                        .eq(Enrollment::getCourseId, courseId));
        return Result.success("退课成功", null);
    }

    /**
     * 获取已选课程列表
     */
    @GetMapping("/my-courses")
    public Result<List<Map<String, Object>>> getMyCourses() {
        Student student = studentService.getByUserId(UserContext.getUserId());
        if (student == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }

        List<Enrollment> enrollments = enrollmentService.list(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getStudentId, student.getStudentId()));

        List<Map<String, Object>> result = enrollments.stream().map(enrollment -> {
            Course course = courseService.getById(enrollment.getCourseId());
            Map<String, Object> map = new HashMap<>();
            map.put("enrollmentId", enrollment.getEnrollmentId());
            map.put("courseId", enrollment.getCourseId());
            map.put("courseName", course != null ? course.getCourseName() : null);
            map.put("credit", course != null ? course.getCredit() : null);
            map.put("semester", course != null ? course.getSemester() : null);
            map.put("score", enrollment.getScore());
            map.put("enrollTime", enrollment.getEnrollTime());
            return map;
        }).toList();

        return Result.success(result);
    }

    /**
     * 查看课程作业
     */
    @GetMapping("/assignments/{courseId}")
    public Result<List<Assignment>> getCourseAssignments(@PathVariable Long courseId) {
        List<Assignment> assignments = assignmentService.list(
                new LambdaQueryWrapper<Assignment>()
                        .eq(Assignment::getCourseId, courseId)
                        .orderByDesc(Assignment::getPublishTime));
        return Result.success(assignments);
    }

    /**
     * 提交作业
     */
    @PostMapping("/submit/{assignmentId}")
    public Result<Void> submitAssignment(@PathVariable Long assignmentId, @RequestBody String content) {
        Student student = studentService.getByUserId(UserContext.getUserId());
        if (student == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }

        Assignment assignment = assignmentService.getById(assignmentId);
        if (assignment == null) {
            return Result.fail(ResultCode.NOT_FOUND, "作业不存在");
        }

        // 检查截止日期
        if (assignment.getDeadline().isBefore(LocalDateTime.now())) {
            return Result.fail(ResultCode.ASSIGNMENT_DEADLINE);
        }

        // 检查是否已提交
        long count = submissionService.count(
                new LambdaQueryWrapper<Submission>()
                        .eq(Submission::getAssignmentId, assignmentId)
                        .eq(Submission::getStudentId, student.getStudentId()));
        if (count > 0) {
            return Result.fail(ResultCode.SUBMISSION_EXISTS);
        }

        // 提交作业
        Submission submission = new Submission();
        submission.setAssignmentId(assignmentId);
        submission.setStudentId(student.getStudentId());
        submission.setContent(content);
        submissionService.save(submission);

        return Result.success("提交成功", null);
    }

    /**
     * 查看我的成绩
     */
    @GetMapping("/scores")
    public Result<List<Map<String, Object>>> getMyScores() {
        Student student = studentService.getByUserId(UserContext.getUserId());
        if (student == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }

        List<Enrollment> enrollments = enrollmentService.list(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getStudentId, student.getStudentId())
                        .isNotNull(Enrollment::getScore));

        List<Map<String, Object>> result = enrollments.stream().map(enrollment -> {
            Course course = courseService.getById(enrollment.getCourseId());
            Map<String, Object> map = new HashMap<>();
            map.put("courseName", course != null ? course.getCourseName() : null);
            map.put("credit", course != null ? course.getCredit() : null);
            map.put("semester", course != null ? course.getSemester() : null);
            map.put("score", enrollment.getScore());
            return map;
        }).toList();

        return Result.success(result);
    }
}