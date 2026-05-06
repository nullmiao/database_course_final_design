-- =====================================================
-- 教学平台管理系统 - 数据库初始化脚本
-- 数据库版本: MySQL 8.0
-- =====================================================

CREATE DATABASE IF NOT EXISTS teaching_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE teaching_platform;

-- =====================================================
-- 1. 用户表 (user)
-- =====================================================
CREATE TABLE IF NOT EXISTS `user` (
    `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `role` VARCHAR(20) NOT NULL COMMENT '角色: STUDENT/TEACHER/ADMIN',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 2. 学生表 (student)
-- =====================================================
CREATE TABLE IF NOT EXISTS `student` (
    `student_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '学生ID',
    `user_id` BIGINT NOT NULL COMMENT '关联用户ID',
    `student_no` VARCHAR(30) NOT NULL COMMENT '学号',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender` VARCHAR(10) DEFAULT NULL COMMENT '性别',
    `class` VARCHAR(50) DEFAULT NULL COMMENT '班级',
    `major` VARCHAR(50) DEFAULT NULL COMMENT '专业',
    PRIMARY KEY (`student_id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    UNIQUE KEY `uk_student_no` (`student_no`),
    CONSTRAINT `fk_student_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- =====================================================
-- 3. 教师表 (teacher)
-- =====================================================
CREATE TABLE IF NOT EXISTS `teacher` (
    `teacher_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '教师ID',
    `user_id` BIGINT NOT NULL COMMENT '关联用户ID',
    `teacher_no` VARCHAR(30) NOT NULL COMMENT '教师编号',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `department` VARCHAR(50) DEFAULT NULL COMMENT '院系',
    `title` VARCHAR(50) DEFAULT NULL COMMENT '职称',
    PRIMARY KEY (`teacher_id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    UNIQUE KEY `uk_teacher_no` (`teacher_no`),
    CONSTRAINT `fk_teacher_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师表';

-- =====================================================
-- 4. 管理员表 (admin)
-- =====================================================
CREATE TABLE IF NOT EXISTS `admin` (
    `admin_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
    `user_id` BIGINT NOT NULL COMMENT '关联用户ID',
    `admin_no` VARCHAR(30) NOT NULL COMMENT '管理员编号',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `level` VARCHAR(20) DEFAULT NULL COMMENT '级别',
    PRIMARY KEY (`admin_id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    UNIQUE KEY `uk_admin_no` (`admin_no`),
    CONSTRAINT `fk_admin_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- =====================================================
-- 5. 课程表 (course)
-- =====================================================
CREATE TABLE IF NOT EXISTS `course` (
    `course_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '课程ID',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `teacher_id` BIGINT NOT NULL COMMENT '授课教师ID',
    `credit` DECIMAL(3,1) NOT NULL COMMENT '学分',
    `semester` VARCHAR(30) NOT NULL COMMENT '学期',
    `max_student` INT NOT NULL DEFAULT 50 COMMENT '最大学生数',
    `description` TEXT DEFAULT NULL COMMENT '课程描述',
    PRIMARY KEY (`course_id`),
    KEY `idx_teacher_id` (`teacher_id`),
    CONSTRAINT `fk_course_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `teacher`(`teacher_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- =====================================================
-- 6. 选课表 (enrollment)
-- =====================================================
CREATE TABLE IF NOT EXISTS `enrollment` (
    `enrollment_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '选课ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `enroll_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    `score` DECIMAL(5,2) DEFAULT NULL COMMENT '成绩',
    PRIMARY KEY (`enrollment_id`),
    UNIQUE KEY `uk_student_course` (`student_id`, `course_id`),
    KEY `idx_course_id` (`course_id`),
    CONSTRAINT `fk_enrollment_student` FOREIGN KEY (`student_id`) REFERENCES `student`(`student_id`) ON DELETE CASCADE,
    CONSTRAINT `fk_enrollment_course` FOREIGN KEY (`course_id`) REFERENCES `course`(`course_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课表';

-- =====================================================
-- 7. 作业表 (assignment)
-- =====================================================
CREATE TABLE IF NOT EXISTS `assignment` (
    `assignment_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '作业ID',
    `course_id` BIGINT NOT NULL COMMENT '所属课程ID',
    `title` VARCHAR(100) NOT NULL COMMENT '作业标题',
    `content` TEXT DEFAULT NULL COMMENT '作业内容',
    `deadline` DATETIME NOT NULL COMMENT '截止日期',
    `publish_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (`assignment_id`),
    KEY `idx_course_id` (`course_id`),
    CONSTRAINT `fk_assignment_course` FOREIGN KEY (`course_id`) REFERENCES `course`(`course_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业表';

-- =====================================================
-- 8. 作业提交表 (submission)
-- =====================================================
CREATE TABLE IF NOT EXISTS `submission` (
    `submission_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '提交ID',
    `assignment_id` BIGINT NOT NULL COMMENT '作业ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `submit_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `content` TEXT DEFAULT NULL COMMENT '提交内容',
    `score` DECIMAL(5,2) DEFAULT NULL COMMENT '批改分数',
    PRIMARY KEY (`submission_id`),
    UNIQUE KEY `uk_assignment_student` (`assignment_id`, `student_id`),
    KEY `idx_student_id` (`student_id`),
    CONSTRAINT `fk_submission_assignment` FOREIGN KEY (`assignment_id`) REFERENCES `assignment`(`assignment_id`) ON DELETE CASCADE,
    CONSTRAINT `fk_submission_student` FOREIGN KEY (`student_id`) REFERENCES `student`(`student_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表';

-- =====================================================
-- 9. 公告表 (announcement)
-- =====================================================
CREATE TABLE IF NOT EXISTS `announcement` (
    `announcement_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `publisher_id` BIGINT NOT NULL COMMENT '发布者ID',
    `publisher_role` VARCHAR(20) NOT NULL COMMENT '发布者角色: TEACHER/ADMIN',
    `title` VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content` TEXT DEFAULT NULL COMMENT '公告内容',
    `publish_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `target_role` VARCHAR(20) DEFAULT NULL COMMENT '目标角色: ALL/STUDENT/TEACHER',
    PRIMARY KEY (`announcement_id`),
    KEY `idx_publisher` (`publisher_id`, `publisher_role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- =====================================================
-- 初始化测试数据
-- =====================================================

-- 插入用户数据 (密码使用简单明文，生产环境请使用加密)
INSERT INTO `user` (`user_id`, `username`, `password`, `role`, `phone`, `email`) VALUES
(1, 'admin', '123456', 'ADMIN', '13800000001', 'admin@edu.com'),
(2, 'teacher1', '123456', 'TEACHER', '13800000002', 'teacher1@edu.com'),
(3, 'teacher2', '123456', 'TEACHER', '13800000003', 'teacher2@edu.com'),
(4, 'student1', '123456', 'STUDENT', '13800000004', 'student1@edu.com'),
(5, 'student2', '123456', 'STUDENT', '13800000005', 'student2@edu.com'),
(6, 'student3', '123456', 'STUDENT', '13800000006', 'student3@edu.com');

-- 插入管理员数据
INSERT INTO `admin` (`admin_id`, `user_id`, `admin_no`, `name`, `level`) VALUES
(1, 1, 'A001', '系统管理员', '超级管理员');

-- 插入教师数据
INSERT INTO `teacher` (`teacher_id`, `user_id`, `teacher_no`, `name`, `department`, `title`) VALUES
(1, 2, 'T001', '张教授', '计算机学院', '教授'),
(2, 3, 'T002', '李教授', '数学学院', '副教授');

-- 插入学生数据
INSERT INTO `student` (`student_id`, `user_id`, `student_no`, `name`, `gender`, `class`, `major`) VALUES
(1, 4, 'S2024001', '王小明的', '男', '计科2101', '计算机科学与技术'),
(2, 5, 'S2024002', '李小红', '女', '计科2102', '计算机科学与技术'),
(3, 6, 'S2024003', '赵大勇', '男', '软件2101', '软件工程');

-- 插入课程数据
INSERT INTO `course` (`course_id`, `course_name`, `teacher_id`, `credit`, `semester`, `max_student`, `description`) VALUES
(1, 'Java程序设计', 1, 4.0, '2024-2025-1', 60, 'Java面向对象编程基础课程'),
(2, '数据结构与算法', 1, 4.0, '2024-2025-1', 50, '数据结构与算法分析'),
(3, '高等数学A', 2, 5.0, '2024-2025-1', 100, '高等数学上册'),
(4, '线性代数', 2, 3.0, '2024-2025-1', 80, '线性代数基础');

-- 插入选课数据
INSERT INTO `enrollment` (`enrollment_id`, `student_id`, `course_id`, `score`) VALUES
(1, 1, 1, 85.5),
(2, 1, 2, 90.0),
(3, 2, 1, 78.0),
(4, 2, 3, 92.5),
(5, 3, 2, 88.0),
(6, 3, 4, 80.0);

-- 插入作业数据
INSERT INTO `assignment` (`assignment_id`, `course_id`, `title`, `content`, `deadline`, `publish_time`) VALUES
(1, 1, 'Java基础练习一', '编写一个简单的计算器程序，实现加减乘除功能', '2025-01-15 23:59:59', '2025-01-01 08:00:00'),
(2, 1, 'Java基础练习二', '实现一个学生管理系统，包含增删改查功能', '2025-02-01 23:59:59', '2025-01-15 08:00:00'),
(3, 2, '排序算法实现', '实现快速排序、归并排序、堆排序三种算法', '2025-01-20 23:59:59', '2025-01-05 08:00:00');

-- 插入作业提交数据
INSERT INTO `submission` (`submission_id`, `assignment_id`, `student_id`, `submit_time`, `content`, `score`) VALUES
(1, 1, 1, '2025-01-10 10:30:00', '已提交计算器程序代码，包含基本的加减乘除功能', 90.0),
(2, 1, 2, '2025-01-12 14:20:00', '提交了计算器程序，实现了基本功能', 85.0),
(3, 2, 1, '2025-01-25 16:00:00', '提交了学生管理系统代码', NULL);

-- 插入公告数据
INSERT INTO `announcement` (`announcement_id`, `publisher_id`, `publisher_role`, `title`, `content`, `publish_time`, `target_role`) VALUES
(1, 1, 'ADMIN', '新学期开学通知', '各位同学，新学期即将开始，请做好开学准备', '2025-02-20 08:00:00', 'ALL'),
(2, 1, 'TEACHER', '课程调整通知', 'Java程序设计课程时间调整为周三下午', '2025-02-25 10:00:00', 'STUDENT'),
(3, 1, 'ADMIN', '系统升级公告', '教学平台将于本周六凌晨进行系统升级', '2025-03-01 09:00:00', 'ALL');