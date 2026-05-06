package com.edu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.common.*;
import com.edu.entity.*;
import com.edu.service.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 教师端控制器
 * 教师：管理课程、发布作业、批改作业、录入成绩
 */
@RestController
@RequestMapping("/api/teacher")
@RequiredRole("TEACHER")
public class TeacherController {

    private final TeacherService teacherService;
    private final CourseService courseService;
    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;
    private final EnrollmentService enrollmentService;

    public TeacherController(TeacherService teacherService, CourseService courseService,
                             AssignmentService assignmentService, SubmissionService submissionService,
                             EnrollmentService enrollmentService) {
        this.teacherService = teacherService;
        this.courseService = courseService;
        this.assignmentService = assignmentService;
        this.submissionService = submissionService;
        this.enrollmentService = enrollmentService;
    }

    // ==================== 个人信息 ====================

    @GetMapping("/info")
    public Result<Teacher> getTeacherInfo() {
        Teacher teacher = teacherService.getByUserId(UserContext.getUserId());
        return Result.success(teacher);
    }

    // ==================== 课程管理 ====================

    @GetMapping("/courses")
    public Result<List<Course>> getMyCourses() {
        Teacher teacher = teacherService.getByUserId(UserContext.getUserId());
        if (teacher == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }
        List<Course> courses = courseService.list(
                new LambdaQueryWrapper<Course>()
                        .eq(Course::getTeacherId, teacher.getTeacherId()));
        return Result.success(courses);
    }

    @PostMapping("/course")
    public Result<Void> addCourse(@RequestBody Course course) {
        Teacher teacher = teacherService.getByUserId(UserContext.getUserId());
        if (teacher == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }
        course.setTeacherId(teacher.getTeacherId());
        courseService.save(course);
        return Result.success("添加课程成功", null);
    }

    @PutMapping("/course")
    public Result<Void> updateCourse(@RequestBody Course course) {
        Teacher teacher = teacherService.getByUserId(UserContext.getUserId());
        if (teacher == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }
        Course existCourse = courseService.getById(course.getCourseId());
        if (existCourse == null || !existCourse.getTeacherId().equals(teacher.getTeacherId())) {
            return Result.fail(ResultCode.FORBIDDEN);
        }
        course.setTeacherId(teacher.getTeacherId());
        courseService.updateById(course);
        return Result.success("修改课程成功", null);
    }

    @DeleteMapping("/course/{courseId}")
    public Result<Void> deleteCourse(@PathVariable Long courseId) {
        Teacher teacher = teacherService.getByUserId(UserContext.getUserId());
        if (teacher == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }
        Course course = courseService.getById(courseId);
        if (course == null || !course.getTeacherId().equals(teacher.getTeacherId())) {
            return Result.fail(ResultCode.FORBIDDEN);
        }
        courseService.removeById(courseId);
        return Result.success("删除课程成功", null);
    }

    // ==================== 作业管理 ====================

    @PostMapping("/assignment")
    public Result<Void> publishAssignment(@RequestBody Assignment assignment) {
        Teacher teacher = teacherService.getByUserId(UserContext.getUserId());
        if (teacher == null) {
            return Result.fail(ResultCode.USER_NOT_FOUND);
        }
        Course course = courseService.getById(assignment.getCourseId());
        if (course == null || !course.getTeacherId().equals(teacher.getTeacherId())) {
            return Result.fail(ResultCode.FORBIDDEN);
        }
        assignmentService.save(assignment);
        return Result.success("发布作业成功", null);
    }

    @GetMapping("/assignments/{courseId}")
    public Result<List<Assignment>> getCourseAssignments(@PathVariable Long courseId) {
        List<Assignment> assignments = assignmentService.list(
                new LambdaQueryWrapper<Assignment>()
                        .eq(Assignment::getCourseId, courseId)
                        .orderByDesc(Assignment::getPublishTime));
        return Result.success(assignments);
    }

    @DeleteMapping("/assignment/{assignmentId}")
    public Result<Void> deleteAssignment(@PathVariable Long assignmentId) {
        assignmentService.removeById(assignmentId);
        return Result.success("删除作业成功", null);
    }

    // ==================== 作业批改 ====================

    @GetMapping("/submissions/{assignmentId}")
    public Result<List<Submission>> getSubmissions(@PathVariable Long assignmentId) {
        List<Submission> submissions = submissionService.list(
                new LambdaQueryWrapper<Submission>()
                        .eq(Submission::getAssignmentId, assignmentId));
        return Result.success(submissions);
    }

    @PutMapping("/submission/grade")
    public Result<Void> gradeSubmission(@RequestParam Long submissionId,
                                        @RequestParam BigDecimal score) {
        Submission submission = submissionService.getById(submissionId);
        if (submission == null) {
            return Result.fail(ResultCode.NOT_FOUND, "提交记录不存在");
        }
        submission.setScore(score);
        submissionService.updateById(submission);
        return Result.success("批改完成", null);
    }

    // ==================== 成绩录入 ====================

    @PutMapping("/score")
    public Result<Void> setScore(@RequestParam Long enrollmentId,
                                  @RequestParam BigDecimal score) {
        Enrollment enrollment = enrollmentService.getById(enrollmentId);
        if (enrollment == null) {
            return Result.fail(ResultCode.NOT_FOUND, "选课记录不存在");
        }
        enrollment.setScore(score);
        enrollmentService.updateById(enrollment);
        return Result.success("成绩录入成功", null);
    }
}