# 教学平台管理系统 - API 接口文档

> 基础地址: `http://localhost:8080/api`

## 一、通用说明

### 1.1 统一返回格式

所有接口返回统一格式的 JSON 数据：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 状态码，200=成功 |
| message | String | 提示信息 |
| data | Object | 返回数据 |

### 1.2 状态码说明

| Code | 说明 |
|------|------|
| 200 | 操作成功 |
| 400 | 操作失败 |
| 401 | 未登录或token已过期 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 1001 | 参数校验失败 |
| 2001 | 用户名已存在 |
| 2002 | 用户不存在 |
| 2003 | 密码错误 |
| 3001 | 课程已满员 |
| 3002 | 已选过该课程 |
| 4001 | 作业已过截止日期 |
| 4002 | 作业已提交 |

### 1.3 权限认证

在请求头中传递以下参数进行身份认证：

| Header | 说明 |
|--------|------|
| userId | 用户ID |
| username | 用户名 |
| role | 角色（STUDENT/TEACHER/ADMIN） |

> 登录接口 `/api/auth/login` 会返回 userId、username、role 信息，前端需将这些信息携带在后续请求的 Header 中。

---

## 二、登录注册模块

### 2.1 用户登录

- **接口**: `POST /api/auth/login`
- **权限**: 无限制
- **Content-Type**: `application/json`

**请求参数**:

```json
{
  "username": "student1",
  "password": "123456"
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "userId": 4,
    "username": "student1",
    "role": "STUDENT",
    "studentId": 1,
    "name": "王小明的",
    "studentNo": "S2024001"
  }
}
```

**失败响应**:

```json
{
  "code": 2002,
  "message": "用户不存在",
  "data": null
}
```

---

### 2.2 用户注册

- **接口**: `POST /api/auth/register`
- **权限**: 无限制
- **Content-Type**: `application/json`

**请求参数**（学生注册示例）:

```json
{
  "username": "newstudent",
  "password": "123456",
  "role": "STUDENT",
  "phone": "13800000007",
  "email": "newstudent@edu.com",
  "studentNo": "S2024004",
  "name": "新同学",
  "gender": "男",
  "studentClass": "计科2101",
  "major": "计算机科学与技术"
}
```

**教师注册需传参**:

```json
{
  "username": "newteacher",
  "password": "123456",
  "role": "TEACHER",
  "teacherNo": "T003",
  "name": "王教授",
  "department": "计算机学院",
  "title": "教授"
}
```

**管理员注册需传参**:

```json
{
  "username": "newadmin",
  "password": "123456",
  "role": "ADMIN",
  "adminNo": "A002",
  "name": "新管理员",
  "level": "普通管理员"
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "注册成功",
  "data": null
}
```

---

## 三、学生端接口

> 所有接口需要在 Header 中携带: `userId`, `username`, `role=STUDENT`

### 3.1 获取学生信息

- **接口**: `GET /api/student/info`
- **权限**: STUDENT

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "studentId": 1,
    "studentNo": "S2024001",
    "name": "王小明的",
    "gender": "男",
    "studentClass": "计科2101",
    "major": "计算机科学与技术",
    "phone": "13800000004",
    "email": "student1@edu.com"
  }
}
```

---

### 3.2 修改个人信息

- **接口**: `PUT /api/student/info`
- **权限**: STUDENT
- **Content-Type**: `application/json`

**请求参数**:

```json
{
  "phone": "13800000008",
  "email": "updated@edu.com",
  "gender": "男",
  "studentClass": "计科2102"
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

### 3.3 获取所有可选课程

- **接口**: `GET /api/student/courses`
- **权限**: STUDENT

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "courseId": 1,
      "courseName": "Java程序设计",
      "teacherId": 1,
      "credit": 4.0,
      "semester": "2024-2025-1",
      "maxStudent": 60,
      "description": "Java面向对象编程基础课程"
    },
    {
      "courseId": 2,
      "courseName": "数据结构与算法",
      "teacherId": 1,
      "credit": 4.0,
      "semester": "2024-2025-1",
      "maxStudent": 50,
      "description": "数据结构与算法分析"
    }
  ]
}
```

---

### 3.4 选课

- **接口**: `POST /api/student/enroll/{courseId}`
- **权限**: STUDENT
- **示例**: `POST /api/student/enroll/1`

**成功响应**:

```json
{
  "code": 200,
  "message": "选课成功",
  "data": null
}
```

---

### 3.5 退课

- **接口**: `DELETE /api/student/enroll/{courseId}`
- **权限**: STUDENT
- **示例**: `DELETE /api/student/enroll/1`

**成功响应**:

```json
{
  "code": 200,
  "message": "退课成功",
  "data": null
}
```

---

### 3.6 获取已选课程列表

- **接口**: `GET /api/student/my-courses`
- **权限**: STUDENT

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "enrollmentId": 1,
      "courseId": 1,
      "courseName": "Java程序设计",
      "credit": 4.0,
      "semester": "2024-2025-1",
      "score": 85.5,
      "enrollTime": "2025-01-01T00:00:00"
    },
    {
      "enrollmentId": 2,
      "courseId": 2,
      "courseName": "数据结构与算法",
      "credit": 4.0,
      "semester": "2024-2025-1",
      "score": 90.0,
      "enrollTime": "2025-01-01T00:00:00"
    }
  ]
}
```

---

### 3.7 查看课程作业

- **接口**: `GET /api/student/assignments/{courseId}`
- **权限**: STUDENT
- **示例**: `GET /api/student/assignments/1`

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "assignmentId": 1,
      "courseId": 1,
      "title": "Java基础练习一",
      "content": "编写一个简单的计算器程序，实现加减乘除功能",
      "deadline": "2025-01-15T23:59:59",
      "publishTime": "2025-01-01T08:00:00"
    },
    {
      "assignmentId": 2,
      "courseId": 1,
      "title": "Java基础练习二",
      "content": "实现一个学生管理系统，包含增删改查功能",
      "deadline": "2025-02-01T23:59:59",
      "publishTime": "2025-01-15T08:00:00"
    }
  ]
}
```

---

### 3.8 提交作业

- **接口**: `POST /api/student/submit/{assignmentId}`
- **权限**: STUDENT
- **Content-Type**: `text/plain`
- **示例**: `POST /api/student/submit/1`

**请求体**:

```
已经完成了计算器程序的编写，支持加减乘除运算，代码已上传。
```

**成功响应**:

```json
{
  "code": 200,
  "message": "提交成功",
  "data": null
}
```

**失败响应（作业已提交）**:

```json
{
  "code": 4002,
  "message": "作业已提交",
  "data": null
}
```

**失败响应（已过截止日期）**:

```json
{
  "code": 4001,
  "message": "作业已过截止日期",
  "data": null
}
```

---

### 3.9 查看成绩

- **接口**: `GET /api/student/scores`
- **权限**: STUDENT

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "courseName": "Java程序设计",
      "credit": 4.0,
      "semester": "2024-2025-1",
      "score": 85.5
    },
    {
      "courseName": "数据结构与算法",
      "credit": 4.0,
      "semester": "2024-2025-1",
      "score": 90.0
    }
  ]
}
```

---

## 四、教师端接口

> 所有接口需要在 Header 中携带: `userId`, `username`, `role=TEACHER`

### 4.1 获取教师信息

- **接口**: `GET /api/teacher/info`
- **权限**: TEACHER

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "teacherId": 1,
    "userId": 2,
    "teacherNo": "T001",
    "name": "张教授",
    "department": "计算机学院",
    "title": "教授"
  }
}
```

---

### 4.2 获取我的课程列表

- **接口**: `GET /api/teacher/courses`
- **权限**: TEACHER

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "courseId": 1,
      "courseName": "Java程序设计",
      "teacherId": 1,
      "credit": 4.0,
      "semester": "2024-2025-1",
      "maxStudent": 60,
      "description": "Java面向对象编程基础课程"
    }
  ]
}
```

---

### 4.3 添加课程

- **接口**: `POST /api/teacher/course`
- **权限**: TEACHER
- **Content-Type**: `application/json`

**请求参数**:

```json
{
  "courseName": "SpringBoot开发",
  "credit": 3.0,
  "semester": "2024-2025-2",
  "maxStudent": 40,
  "description": "SpringBoot企业级开发实战"
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "添加课程成功",
  "data": null
}
```

---

### 4.4 修改课程

- **接口**: `PUT /api/teacher/course`
- **权限**: TEACHER
- **Content-Type**: `application/json`

**请求参数**:

```json
{
  "courseId": 1,
  "courseName": "Java程序设计（更新版）",
  "credit": 4.5,
  "maxStudent": 80
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "修改课程成功",
  "data": null
}
```

---

### 4.5 删除课程

- **接口**: `DELETE /api/teacher/course/{courseId}`
- **权限**: TEACHER
- **示例**: `DELETE /api/teacher/course/1`

**成功响应**:

```json
{
  "code": 200,
  "message": "删除课程成功",
  "data": null
}
```

---

### 4.6 发布作业

- **接口**: `POST /api/teacher/assignment`
- **权限**: TEACHER
- **Content-Type**: `application/json`

**请求参数**:

```json
{
  "courseId": 1,
  "title": "SpringBoot实战作业",
  "content": "使用SpringBoot实现一个简单的RESTful API接口",
  "deadline": "2025-03-01T23:59:59"
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "发布作业成功",
  "data": null
}
```

---

### 4.7 查看课程作业列表

- **接口**: `GET /api/teacher/assignments/{courseId}`
- **权限**: TEACHER
- **示例**: `GET /api/teacher/assignments/1`

---

### 4.8 删除作业

- **接口**: `DELETE /api/teacher/assignment/{assignmentId}`
- **权限**: TEACHER
- **示例**: `DELETE /api/teacher/assignment/1`

**成功响应**:

```json
{
  "code": 200,
  "message": "删除作业成功",
  "data": null
}
```

---

### 4.9 查看作业提交列表

- **接口**: `GET /api/teacher/submissions/{assignmentId}`
- **权限**: TEACHER
- **示例**: `GET /api/teacher/submissions/1`

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "submissionId": 1,
      "assignmentId": 1,
      "studentId": 1,
      "submitTime": "2025-01-10T10:30:00",
      "content": "已提交计算器程序代码，包含基本的加减乘除功能",
      "score": 90.0
    },
    {
      "submissionId": 2,
      "assignmentId": 1,
      "studentId": 2,
      "submitTime": "2025-01-12T14:20:00",
      "content": "提交了计算器程序，实现了基本功能",
      "score": 85.0
    }
  ]
}
```

---

### 4.10 批改作业（打分）

- **接口**: `PUT /api/teacher/submission/grade?submissionId=1&score=95`
- **权限**: TEACHER
- **Content-Type**: `application/x-www-form-urlencoded`

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| submissionId | Long | 是 | 提交记录ID |
| score | BigDecimal | 是 | 分数（0-100） |

**成功响应**:

```json
{
  "code": 200,
  "message": "批改完成",
  "data": null
}
```

---

### 4.11 录入学生课程成绩

- **接口**: `PUT /api/teacher/score?enrollmentId=1&score=88.5`
- **权限**: TEACHER
- **Content-Type**: `application/x-www-form-urlencoded`

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| enrollmentId | Long | 是 | 选课记录ID |
| score | BigDecimal | 是 | 期末成绩（0-100） |

**成功响应**:

```json
{
  "code": 200,
  "message": "成绩录入成功",
  "data": null
}
```

---

## 五、管理员端接口

> 所有接口需要在 Header 中携带: `userId`, `username`, `role=ADMIN`

### 5.1 获取用户列表（分页）

- **接口**: `GET /api/admin/users?page=1&size=10&role=STUDENT`
- **权限**: ADMIN

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| role | String | 否 | 角色筛选（STUDENT/TEACHER/ADMIN） |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "userId": 4,
        "username": "student1",
        "password": "123456",
        "role": "STUDENT",
        "phone": "13800000004",
        "email": "student1@edu.com",
        "createTime": "2025-01-01T00:00:00"
      }
    ],
    "total": 3,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 5.2 获取用户详情

- **接口**: `GET /api/admin/user/{userId}`
- **权限**: ADMIN
- **示例**: `GET /api/admin/user/4`

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "user": {
      "userId": 4,
      "username": "student1",
      "password": "123456",
      "role": "STUDENT",
      "phone": "13800000004",
      "email": "student1@edu.com",
      "createTime": "2025-01-01T00:00:00"
    },
    "profile": {
      "studentId": 1,
      "userId": 4,
      "studentNo": "S2024001",
      "name": "王小明的",
      "gender": "男",
      "studentClass": "计科2101",
      "major": "计算机科学与技术"
    }
  }
}
```

---

### 5.3 删除用户

- **接口**: `DELETE /api/admin/user/{userId}`
- **权限**: ADMIN
- **示例**: `DELETE /api/admin/user/6`

**成功响应**:

```json
{
  "code": 200,
  "message": "删除用户成功",
  "data": null
}
```

---

### 5.4 获取所有课程列表（分页）

- **接口**: `GET /api/admin/courses?page=1&size=10`
- **权限**: ADMIN

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |

---

### 5.5 管理员添加课程

- **接口**: `POST /api/admin/course`
- **权限**: ADMIN
- **Content-Type**: `application/json`

**请求参数**:

```json
{
  "courseName": "人工智能导论",
  "teacherId": 1,
  "credit": 3.0,
  "semester": "2024-2025-2",
  "maxStudent": 50,
  "description": "人工智能基础入门课程"
}
```

---

### 5.6 管理员修改课程

- **接口**: `PUT /api/admin/course`
- **权限**: ADMIN

---

### 5.7 管理员删除课程

- **接口**: `DELETE /api/admin/course/{courseId}`
- **权限**: ADMIN

---

### 5.8 发布公告

- **接口**: `POST /api/admin/announcement`
- **权限**: ADMIN
- **Content-Type**: `application/json`

**请求参数**:

```json
{
  "title": "系统维护通知",
  "content": "教学平台将于本周六凌晨2:00-6:00进行系统维护",
  "targetRole": "ALL"
}
```

| 字段 | 说明 |
|------|------|
| targetRole | 目标角色：ALL=全部, STUDENT=仅学生, TEACHER=仅教师 |

**成功响应**:

```json
{
  "code": 200,
  "message": "发布公告成功",
  "data": null
}
```

---

### 5.9 删除公告

- **接口**: `DELETE /api/admin/announcement/{announcementId}`
- **权限**: ADMIN

---

### 5.10 系统数据统计

- **接口**: `GET /api/admin/statistics`
- **权限**: ADMIN

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "studentCount": 3,
    "teacherCount": 2,
    "adminCount": 1,
    "totalUser": 6,
    "courseCount": 4,
    "enrollmentCount": 6,
    "assignmentCount": 3,
    "submissionCount": 3,
    "announcementCount": 3
  }
}
```

---

## 六、公告模块

### 6.1 获取公共公告

- **接口**: `GET /api/announcements`
- **权限**: 无限制（已登录可看ALL公告）

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "announcementId": 1,
      "publisherId": 1,
      "publisherRole": "ADMIN",
      "title": "新学期开学通知",
      "content": "各位同学，新学期即将开始，请做好开学准备",
      "publishTime": "2025-02-20T08:00:00",
      "targetRole": "ALL"
    }
  ]
}
```

---

### 6.2 按角色获取公告

- **接口**: `GET /api/announcements/role`
- **权限**: 无限制（根据当前用户角色过滤）

**说明**: 根据Header中role字段，返回 targetRole=ALL 或 targetRole=当前角色 的公告。

---

### 6.3 获取公告详情

- **接口**: `GET /api/announcements/{announcementId}`
- **权限**: 无限制

---

### 6.4 教师发布公告

- **接口**: `POST /api/announcements/teacher`
- **权限**: TEACHER
- **Content-Type**: `application/json`

**请求参数**:

```json
{
  "title": "课程调整通知",
  "content": "Java程序设计课程时间调整为每周三下午2:00",
  "targetRole": "STUDENT"
}
```

---

### 6.5 管理员发布公告

- **接口**: `POST /api/announcements/admin`
- **权限**: ADMIN

---

## 七、测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | ADMIN（管理员） |
| teacher1 | 123456 | TEACHER（教师） |
| teacher2 | 123456 | TEACHER（教师） |
| student1 | 123456 | STUDENT（学生） |
| student2 | 123456 | STUDENT（学生） |
| student3 | 123456 | STUDENT（学生） |

---

## 八、快速调用示例

### 8.1 使用 curl 调用

```bash
# 1. 学生登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"123456"}'

# 2. 查看可选课程（携带登录返回的信息到Header）
curl -X GET http://localhost:8080/api/student/courses \
  -H "userId: 4" \
  -H "username: student1" \
  -H "role: STUDENT"

# 3. 选课
curl -X POST http://localhost:8080/api/student/enroll/3 \
  -H "userId: 4" \
  -H "username: student1" \
  -H "role: STUDENT"

# 4. 查看成绩
curl -X GET http://localhost:8080/api/student/scores \
  -H "userId: 4" \
  -H "username: student1" \
  -H "role: STUDENT"
```

### 8.2 管理员相关

```bash
# 管理员登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 查看数据统计
curl -X GET http://localhost:8080/api/admin/statistics \
  -H "userId: 1" \
  -H "username: admin" \
  -H "role: ADMIN"