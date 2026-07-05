# 高校就业招聘系统 — API 接口文档

> **版本**：v1.0  
> **基础路径**：`/api`  
> **协议**：HTTP/HTTPS  
> **数据格式**：JSON (UTF-8)  
> **日期**：2026-07-02

---

## 修订记录

| 版本 | 日期 | 修订内容 | 修订人 |
|------|------|----------|--------|
| v1.0 | 2026-07-02 | 接口定义初版 | 项目组 |

---

## 目录

1. [通用说明](#1-通用说明)
2. [认证模块](#2-认证模块-auth)
3. [用户管理模块](#3-用户管理模块-user)
4. [学生模块](#4-学生模块-student)
5. [简历模块](#5-简历模块-resume)
6. [企业模块](#6-企业模块-enterprise)
7. [岗位模块](#7-岗位模块-position)
8. [投递模块](#8-投递模块-application)
9. [面试模块](#9-面试模块-interview)
10. [Offer模块](#10-offer模块-offer)
11. [通知模块](#11-通知模块-notification)
12. [审核模块](#12-审核模块-audit)
13. [招聘会模块](#13-招聘会模块-jobfair)
14. [公告模块](#14-公告模块-announcement)
15. [数据统计模块](#15-数据统计模块-analytics)
16. [文件管理模块](#16-文件管理模块-file)
17. [校企合作模块](#17-校企合作模块-cooperation)
18. [职业测评模块](#18-职业测评模块-assessment)

---

## 1. 通用说明

### 1.1 请求头

| Header | 必须 | 说明 |
|--------|:----:|------|
| Authorization | 是 | Bearer {accessToken} |
| Content-Type | 是 | application/json (默认) |
| Accept-Language | 否 | 语言偏好(zh-CN/en) |

### 1.2 通用响应结构

#### 成功响应
```json
{
    "code": 200,
    "message": "success",
    "data": {},
    "timestamp": 1688200000000
}
```

#### 错误响应
```json
{
    "code": 400,
    "message": "具体错误信息",
    "data": null,
    "timestamp": 1688200000000
}
```

#### 分页响应
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "records": [],
        "total": 100,
        "page": 1,
        "size": 20,
        "pages": 5
    }
}
```

### 1.3 业务状态码

| code | message | 说明 |
|:----:|---------|------|
| 200 | success | 操作成功 |
| 400 | bad request | 请求参数错误 |
| 401 | unauthorized | 未认证或Token过期 |
| 403 | forbidden | 无操作权限 |
| 404 | not found | 资源不存在 |
| 409 | conflict | 资源冲突(重复操作) |
| 422 | validation failed | 参数校验失败 |
| 429 | too many requests | 请求频率超限 |
| 500 | internal error | 服务器内部错误 |

| 业务码 | message | 说明 |
|:------:|---------|------|
| 1001 | user not found | 用户不存在 |
| 1002 | invalid credentials | 凭证错误 |
| 1003 | account disabled | 账号已禁用 |
| 1004 | account locked | 账号已锁定 |
| 1005 | duplicate username | 用户名已存在 |
| 2001 | position not found | 岗位不存在 |
| 2002 | position closed | 岗位已关闭 |
| 3001 | already applied | 已投递过该岗位 |
| 3002 | resume incomplete | 简历不完整 |
| 4001 | enterprise not audited | 企业未通过审核 |
| 5001 | interview conflict | 面试时间冲突 |

### 1.4 公共请求参数

| 参数 | 类型 | 位置 | 必须 | 说明 |
|------|------|------|:----:|------|
| page | Integer | Query | 否 | 页码(从1开始，默认1) |
| size | Integer | Query | 否 | 每页条数(默认20，最大100) |
| sort | String | Query | 否 | 排序字段，如 `createTime,desc` |
| keyword | String | Query | 否 | 搜索关键词 |

---

## 2. 认证模块 (Auth)

### 2.1 用户注册

```
POST /api/auth/register
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| username | String | 是 | 用户名(手机号/邮箱) |
| password | String | 是 | 密码 |
| confirmPassword | String | 是 | 确认密码 |
| realName | String | 是 | 真实姓名 |
| phone | String | 否 | 手机号 |
| email | String | 否 | 邮箱 |
| roleType | Integer | 是 | 角色(1学生/2企业) |
| verificationCode | String | 是 | 验证码(v2接口) |

**学生额外字段**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| studentNo | String | 是 | 学号 |
| collegeId | Long | 是 | 学院ID |
| majorId | Long | 是 | 专业ID |
| grade | String | 否 | 年级 |
| enrollmentYear | String | 否 | 入学年份 |

**企业额外字段**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| companyName | String | 是 | 企业名称 |
| creditCode | String | 是 | 统一社会信用代码 |
| contactName | String | 是 | 联系人 |
| contactPhone | String | 是 | 联系电话 |
| licenseUrl | String | 是 | 营业执照图片URL |

**响应**：
```json
{
    "code": 200,
    "message": "注册成功",
    "data": {
        "userId": 1,
        "username": "zhangsan",
        "roleType": 1,
        "status": 1
    }
}
```

---

### 2.2 用户登录

```
POST /api/auth/login
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| loginType | String | 是 | 登录方式(password/sms/email) |
| username | String | 是 | 用户名 |
| password | String | 否 | 密码(loginType=password) |
| verificationCode | String | 否 | 验证码(loginType=sms/email) |

**响应**：
```json
{
    "code": 200,
    "message": "登录成功",
    "data": {
        "accessToken": "eyJhbGciOiJSUzI1NiJ9...",
        "refreshToken": "dGhpcyBpcyBhIHJlZnJl...",
        "tokenType": "Bearer",
        "expiresIn": 1800,
        "userInfo": {
            "userId": 1,
            "username": "zhangsan",
            "realName": "张三",
            "roleType": 1,
            "avatar": "https://minio.example.com/avatar/1.jpg"
        }
    }
}
```

---

### 2.3 Token刷新

```
POST /api/auth/refresh
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| refreshToken | String | 是 | 刷新令牌 |

**响应**：
```json
{
    "code": 200,
    "data": {
        "accessToken": "eyJhbGciOiJSUzI1NiJ9...",
        "expiresIn": 1800
    }
}
```

---

### 2.4 退出登录

```
POST /api/auth/logout
```

**请求头**：`Authorization: Bearer {accessToken}`

**响应**：
```json
{
    "code": 200,
    "message": "退出成功"
}
```

---

### 2.5 发送验证码

```
POST /api/auth/captcha/send
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| target | String | 是 | 手机号或邮箱 |
| type | String | 是 | 用途(register/login/resetPassword) |

**响应**：
```json
{
    "code": 200,
    "message": "验证码已发送"
}
```

---

### 2.6 忘记密码

```
POST /api/auth/forgot-password
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| username | String | 是 | 用户名 |
| verificationCode | String | 是 | 验证码 |
| newPassword | String | 是 | 新密码 |
| confirmPassword | String | 是 | 确认新密码 |

---

### 2.7 修改密码（已登录）

```
PUT /api/auth/password
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| oldPassword | String | 是 | 旧密码 |
| newPassword | String | 是 | 新密码 |
| confirmPassword | String | 是 | 确认新密码 |

---

## 3. 用户管理模块 (User)

### 3.1 获取当前用户信息

```
GET /api/user/me
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "userId": 1,
        "username": "zhangsan",
        "realName": "张三",
        "phone": "138****0000",
        "email": "z***@example.com",
        "avatar": "https://minio.example.com/avatar/1.jpg",
        "roleType": 1,
        "createTime": "2026-01-01T00:00:00"
    }
}
```

### 3.2 更新用户信息

```
PUT /api/user/profile
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| realName | String | 否 | 真实姓名 |
| phone | String | 否 | 手机号 |
| email | String | 否 | 邮箱 |
| avatar | String | 否 | 头像URL |

### 3.3 上传头像

```
POST /api/user/avatar
```

**请求体**：`multipart/form-data`

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| file | File | 是 | 头像图片(≤2MB) |

---

## 4. 学生模块 (Student)

### 4.1 获取学生详情

```
GET /api/student/profile
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "studentId": 1,
        "userId": 1,
        "studentNo": "2023001001",
        "collegeName": "计算机科学与技术学院",
        "majorName": "软件工程",
        "className": "软件工程2101班",
        "grade": "2023级",
        "degree": "本科",
        "gender": 1,
        "enrollmentYear": "2023",
        "graduationYear": "2027",
        "employmentStatus": "求职中"
    }
}
```

### 4.2 更新学生信息

```
PUT /api/student/profile
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| gender | Integer | 否 | 性别 |
| birthday | String | 否 | 出生日期(yyyy-MM-dd) |
| className | String | 否 | 班级 |
| employmentStatus | String | 否 | 就业状态 |

### 4.3 获取学生仪表盘

```
GET /api/student/dashboard
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "totalApplications": 15,
        "viewedCount": 8,
        "interviewCount": 3,
        "offerCount": 1,
        "todayEvents": [],
        "recentApplications": []
    }
}
```

### 4.4 就业去向登记

```
POST /api/student/employment-destination
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| destinationType | String | 是 | 去向类型(签约/升学/出国/创业/自由职业) |
| companyName | String | 否 | 签约公司(签约类型) |
| positionName | String | 否 | 岗位名称 |
| salary | BigDecimal | 否 | 薪资(K/月) |
| workProvince | String | 否 | 工作省 |
| workCity | String | 否 | 工作市 |
| furtherSchool | String | 否 | 升学学校(升学类型) |
| furtherMajor | String | 否 | 升学专业 |

### 4.5 收藏/取消收藏岗位

```
POST /api/student/bookmarks/{positionId}
DELETE /api/student/bookmarks/{positionId}
```

### 4.6 收藏列表

```
GET /api/student/bookmarks?page=1&size=20
```

---

## 5. 简历模块 (Resume)

### 5.1 简历列表

```
GET /api/resumes?page=1&size=20
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "records": [
            {
                "id": 1,
                "title": "我的求职简历",
                "isDefault": true,
                "completeness": 85,
                "status": 1,
                "updateTime": "2026-06-15T10:30:00"
            }
        ],
        "total": 2,
        "page": 1,
        "size": 20
    }
}
```

### 5.2 获取简历详情

```
GET /api/resumes/{resumeId}
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "id": 1,
        "title": "我的求职简历",
        "studentName": "张三",
        "photoUrl": "...",
        "selfIntro": "热爱编程...",
        "completeness": 85,
        "isDefault": true,
        "educations": [
            {
                "id": 1,
                "schoolName": "XX大学",
                "majorName": "软件工程",
                "degree": "本科",
                "startDate": "2023-09-01",
                "endDate": "2027-06-30",
                "gpa": "3.8/4.0",
                "description": "..."
            }
        ],
        "experiences": [],
        "projects": [],
        "skills": ["Java", "Spring Boot", "MySQL", "Redis"]
    }
}
```

### 5.3 创建简历

```
POST /api/resumes
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| title | String | 否 | 简历名称(默认"我的简历") |
| templateId | String | 否 | 模板ID |

### 5.4 更新简历基本信息

```
PUT /api/resumes/{resumeId}
```

### 5.5 设置默认简历

```
PUT /api/resumes/{resumeId}/default
```

### 5.6 删除简历

```
DELETE /api/resumes/{resumeId}
```

### 5.7 添加/更新教育经历

```
POST /api/resumes/{resumeId}/educations
PUT /api/resumes/{resumeId}/educations/{eduId}
DELETE /api/resumes/{resumeId}/educations/{eduId}
```

**请求体** (POST/PUT)：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| schoolName | String | 是 | 学校名称 |
| majorName | String | 是 | 专业名称 |
| degree | String | 是 | 学历 |
| startDate | String | 是 | 开始日期 |
| endDate | String | 否 | 结束日期 |
| isCurrent | Boolean | 否 | 是否在读 |
| gpa | String | 否 | GPA |
| description | String | 否 | 描述 |

### 5.8 添加/更新工作经历

```
POST /api/resumes/{resumeId}/experiences
PUT /api/resumes/{resumeId}/experiences/{expId}
DELETE /api/resumes/{resumeId}/experiences/{expId}
```

### 5.9 添加/更新项目经历

```
POST /api/resumes/{resumeId}/projects
PUT /api/resumes/{resumeId}/projects/{projId}
DELETE /api/resumes/{resumeId}/projects/{projId}
```

### 5.10 更新技能标签

```
PUT /api/resumes/{resumeId}/skills
```

**请求体**：
```json
{
    "skills": ["Java", "Spring Boot", "MySQL", "Redis", "Docker"]
}
```

### 5.11 OCR简历解析

```
POST /api/resumes/ocr-parse
```

**请求体**：`multipart/form-data`

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| file | File | 是 | 简历文件(图片/PDF，≤20MB) |

**响应**：
```json
{
    "code": 200,
    "data": {
        "resumeId": 3,
        "completeness": 60,
        "parsedData": {
            "name": "张三",
            "phone": "13800138000",
            "email": "zhangsan@example.com",
            "educations": [
                {"schoolName": "XX大学", "majorName": "软件工程", "degree": "本科"}
            ],
            "skills": ["Java", "Python"],
            "experiences": []
        },
        "message": "解析完成，请确认并补充信息"
    }
}
```

### 5.12 简历导出PDF

```
GET /api/resumes/{resumeId}/export-pdf
```

**响应**：文件流下载，Content-Type: application/pdf

### 5.13 简历完整度评分

```
GET /api/resumes/{resumeId}/completeness
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "score": 75,
        "details": {
            "basicInfo": {"filled": 3, "total": 3, "weight": 20},
            "education": {"filled": 1, "total": 1, "weight": 30},
            "experience": {"filled": 0, "total": 2, "weight": 25},
            "projects": {"filled": 1, "total": 2, "weight": 15},
            "skills": {"filled": 5, "total": 5, "weight": 10}
        },
        "suggestions": [
            "建议补充实习经历",
            "建议补充项目经历"
        ]
    }
}
```

---

## 6. 企业模块 (Enterprise)

### 6.1 获取企业信息

```
GET /api/enterprise/profile
```

### 6.2 更新企业信息

```
PUT /api/enterprise/profile
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| companyName | String | 否 | 企业名称 |
| companyType | String | 否 | 企业类型 |
| industry | String | 否 | 所属行业 |
| companySize | String | 否 | 规模 |
| province | String | 否 | 省 |
| city | String | 否 | 市 |
| address | String | 否 | 详细地址 |
| website | String | 否 | 官网 |
| description | String | 否 | 企业简介 |
| contactName | String | 否 | 联系人 |
| contactPhone | String | 否 | 联系电话 |

### 6.3 企业信息（对外展示）

```
GET /api/enterprise/{enterpriseId}/public
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "enterpriseId": 1,
        "companyName": "XX科技有限公司",
        "companyType": "民企",
        "industry": "互联网",
        "companySize": "200-1000",
        "province": "广东省",
        "city": "深圳市",
        "address": "南山区科技园",
        "website": "https://example.com",
        "description": "一家领先的科技公司...",
        "logo": "https://minio.example.com/logo/1.jpg",
        "activePositions": 5,
        "totalHires": 120
    }
}
```

### 6.4 企业招聘仪表盘

```
GET /api/enterprise/dashboard
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "totalPositions": 10,
        "activePositions": 5,
        "totalApplications": 230,
        "interviewCount": 45,
        "offerCount": 12,
        "hireCount": 8,
        "funnelData": {
            "applied": 230,
            "screened": 120,
            "interviewed": 45,
            "offered": 12,
            "hired": 8
        },
        "recentApplications": []
    }
}
```

### 6.5 招聘计划管理

```
GET    /api/enterprise/recruit-plans?page=1&size=10
POST   /api/enterprise/recruit-plans
PUT    /api/enterprise/recruit-plans/{planId}
DELETE /api/enterprise/recruit-plans/{planId}
```

**POST请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| planName | String | 是 | 计划名称 |
| academicYear | String | 是 | 学年(如2026-2027) |
| semester | String | 是 | 学期(春季/秋季) |
| targetColleges | List | 否 | 目标院校ID列表 |
| targetMajors | List | 否 | 目标专业 |
| planHeadcount | Integer | 是 | 计划招聘人数 |
| startDate | String | 是 | 开始日期 |
| endDate | String | 是 | 结束日期 |

---

## 7. 岗位模块 (Position)

### 7.1 岗位搜索（学生端/公开）

```
GET /api/positions?keyword=Java&category=技术&type=1
                   &city=深圳&salaryMin=10&salaryMax=30
                   &degree=本科&sort=createTime,desc&page=1&size=20
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "records": [
            {
                "id": 1,
                "title": "Java后端开发工程师",
                "enterpriseName": "XX科技有限公司",
                "enterpriseId": 1,
                "enterpriseLogo": "https://...",
                "category": "技术",
                "type": 1,
                "salaryMin": 15.00,
                "salaryMax": 25.00,
                "city": "深圳",
                "degreeRequired": "本科",
                "viewCount": 120,
                "applyCount": 35,
                "publishTime": "2026-06-20T10:00:00",
                "deadline": "2026-08-01T00:00:00",
                "isBookmarked": false
            }
        ],
        "total": 50,
        "page": 1,
        "size": 20
    }
}
```

### 7.2 热门岗位推荐

```
GET /api/positions/recommended?size=10
```

### 7.3 智能推荐岗位

```
GET /api/positions/smart-recommend?page=1&size=20
```

### 7.4 岗位详情

```
GET /api/positions/{positionId}
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "id": 1,
        "title": "Java后端开发工程师",
        "enterprise": {
            "id": 1,
            "companyName": "XX科技有限公司",
            "companyType": "民企",
            "industry": "互联网",
            "companySize": "200-1000",
            "logo": "https://..."
        },
        "category": "技术",
        "type": 1,
        "headcount": 5,
        "degreeRequired": "本科",
        "majorRequired": ["计算机科学与技术", "软件工程"],
        "salaryMin": 15.00,
        "salaryMax": 25.00,
        "salaryDetail": "15K-25K·15薪",
        "province": "广东省",
        "city": "深圳市",
        "district": "南山区",
        "address": "科技园南路XX号",
        "description": "负责公司核心业务系统的设计与开发...",
        "requirement": "1. 熟练掌握Java...\n2. 熟悉Spring Boot...",
        "benefit": "五险一金、带薪年假、弹性工作...",
        "viewCount": 120,
        "applyCount": 35,
        "status": 2,
        "publishTime": "2026-06-20T10:00:00",
        "deadline": "2026-08-01T00:00:00",
        "skills": ["Java", "Spring Boot", "MySQL", "Redis"]
    }
}
```

### 7.5 岗位发布（企业端）

```
POST /api/enterprise/positions
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| title | String | 是 | 岗位名称 |
| category | String | 是 | 岗位类别 |
| type | Integer | 是 | 类型(1全职/2实习/3兼职) |
| headcount | Integer | 是 | 招聘人数 |
| degreeRequired | String | 否 | 学历要求 |
| majorRequired | List | 否 | 专业要求 |
| salaryMin | BigDecimal | 是 | 薪资下限 |
| salaryMax | BigDecimal | 是 | 薪资上限 |
| province | String | 是 | 工作省 |
| city | String | 是 | 工作市 |
| district | String | 否 | 工作区 |
| description | String | 是 | 岗位描述 |
| requirement | String | 是 | 任职要求 |
| benefit | String | 否 | 福利待遇 |
| deadline | String | 否 | 截止日期 |
| recruitPlanId | Long | 否 | 所属招聘计划 |

### 7.6 企业岗位列表

```
GET /api/enterprise/positions?status=2&page=1&size=20
```

### 7.7 编辑/下架/重新发布岗位

```
PUT    /api/enterprise/positions/{positionId}
PUT    /api/enterprise/positions/{positionId}/offline
PUT    /api/enterprise/positions/{positionId}/republish
```

### 7.8 岗位分类列表（基础数据）

```
GET /api/position-categories
```

---

## 8. 投递模块 (Application)

### 8.1 投递简历

```
POST /api/applications
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| positionId | Long | 是 | 岗位ID |
| resumeId | Long | 是 | 简历ID |
| message | String | 否 | 附言 |

**响应**：
```json
{
    "code": 200,
    "message": "投递成功",
    "data": {
        "applicationId": 1,
        "status": 0,
        "createTime": "2026-07-02T14:30:00"
    }
}
```

### 8.2 我的投递列表（学生端）

```
GET /api/student/applications?status=&page=1&size=20
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "records": [
            {
                "id": 1,
                "positionTitle": "Java后端开发工程师",
                "enterpriseName": "XX科技有限公司",
                "status": 3,
                "statusLabel": "面试中",
                "createTime": "2026-06-25T10:00:00",
                "updateTime": "2026-06-28T14:00:00"
            }
        ]
    }
}
```

### 8.3 企业收到的投递列表

```
GET /api/enterprise/applications?positionId=&status=&page=1&size=20
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "records": [
            {
                "id": 1,
                "studentId": 1,
                "studentName": "张三",
                "studentNo": "2023001001",
                "collegeName": "计算机学院",
                "majorName": "软件工程",
                "degree": "本科",
                "resumeId": 1,
                "positionTitle": "Java后端开发工程师",
                "status": 0,
                "createTime": "2026-06-25T10:00:00",
                "matchScore": 85
            }
        ]
    }
}
```

### 8.4 更新投递状态（企业端）

```
PUT /api/enterprise/applications/{applicationId}/status
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| status | Integer | 是 | 新状态(1已查看/2筛选通过/5未通过) |
| remark | String | 否 | 备注 |

### 8.5 撤回投递（学生端）

```
PUT /api/student/applications/{applicationId}/withdraw
```

---

## 9. 面试模块 (Interview)

### 9.1 安排面试（企业端）

```
POST /api/enterprise/interviews
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| applicationId | Long | 是 | 投递ID |
| type | Integer | 是 | 方式(1线上/2线下) |
| startTime | String | 是 | 开始时间(yyyy-MM-dd HH:mm) |
| endTime | String | 否 | 结束时间 |
| interviewer | String | 否 | 面试官姓名 |
| location | String | 否 | 线下地点(type=2) |
| meetingUrl | String | 否 | 线上链接(type=1) |
| remark | String | 否 | 备注 |

### 9.2 批量安排面试

```
POST /api/enterprise/interviews/batch
```

**请求体**：
```json
{
    "applicationIds": [1, 2, 3],
    "type": 1,
    "startTime": "2026-07-10 09:00",
    "endTime": "2026-07-10 18:00",
    "intervalMinutes": 30,
    "interviewer": "李经理",
    "meetingUrl": "https://meeting.tencent.com/123"
}
```

### 9.3 我的面试列表（学生端）

```
GET /api/student/interviews?status=&page=1&size=20
```

### 9.4 面试日历

```
GET /api/student/interviews/calendar?startDate=2026-07-01&endDate=2026-07-31
GET /api/enterprise/interviews/calendar?startDate=2026-07-01&endDate=2026-07-31
```

**响应**：
```json
{
    "code": 200,
    "data": [
        {
            "date": "2026-07-10",
            "interviews": [
                {
                    "id": 1,
                    "positionTitle": "Java后端",
                    "enterpriseName": "XX科技",
                    "studentName": "张三",
                    "type": 1,
                    "startTime": "2026-07-10T10:00:00",
                    "endTime": "2026-07-10T10:30:00",
                    "status": 1
                }
            ]
        }
    ]
}
```

### 9.5 确认/拒绝面试（学生端）

```
PUT /api/student/interviews/{interviewId}/confirm
PUT /api/student/interviews/{interviewId}/reject
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| reason | String | 否 | 拒绝原因 |

### 9.6 录入面试反馈（企业端）

```
PUT /api/enterprise/interviews/{interviewId}/feedback
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| result | Integer | 是 | 结果(1通过/2未通过) |
| feedback | String | 否 | 面试评语 |

### 9.7 面试评价（学生→企业互评）

```
POST /api/student/interviews/{interviewId}/rating
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| rating | Integer | 是 | 评分(1-5) |
| comment | String | 否 | 评价内容 |
| isAnonymous | Boolean | 否 | 是否匿名(默认true) |

---

## 10. Offer模块 (Offer)

### 10.1 发送Offer（企业端）

```
POST /api/enterprise/offers
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| applicationId | Long | 是 | 投递ID |
| salary | BigDecimal | 是 | 录用薪资 |
| entryDate | String | 是 | 入职日期 |
| entryLocation | String | 否 | 入职地点 |
| contractYears | Integer | 否 | 合同年限 |
| probationMonths | Integer | 否 | 试用期 |
| description | String | 否 | Offer说明 |

### 10.2 Offer列表

```
GET /api/student/offers?status=&page=1&size=20
GET /api/enterprise/offers?status=&page=1&size=20
```

### 10.3 Offer详情

```
GET /api/offers/{offerId}
```

### 10.4 确认/拒绝Offer（学生端）

```
PUT /api/student/offers/{offerId}/accept
PUT /api/student/offers/{offerId}/reject
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| reason | String | 否 | 拒绝原因 |

### 10.5 Offer对比

```
POST /api/student/offers/compare
```

**请求体**：
```json
{
    "offerIds": [1, 2, 3]
}
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "comparison": {
            "salary": {"companyA": "15K", "companyB": "18K", "companyC": "16K"},
            "location": {"companyA": "北京", "companyB": "上海", "companyC": "深圳"},
            "benefits": {"companyA": "...", "companyB": "...", "companyC": "..."},
            "contractYears": {"companyA": 3, "companyB": 3, "companyC": 5}
        },
        "recommendation": "根据您的偏好，建议选择..."
    }
}
```

### 10.6 Offer模板管理（企业端）

```
GET    /api/enterprise/offer-templates
POST   /api/enterprise/offer-templates
PUT    /api/enterprise/offer-templates/{templateId}
DELETE /api/enterprise/offer-templates/{templateId}
```

---

## 11. 通知模块 (Notification)

### 11.1 通知列表

```
GET /api/notifications?type=&isRead=&page=1&size=20
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "records": [
            {
                "id": 1,
                "title": "面试邀请",
                "content": "XX科技邀请您参加Java后端岗位面试",
                "type": "interview",
                "refId": 1,
                "isRead": false,
                "createTime": "2026-07-01T10:00:00"
            }
        ]
    }
}
```

### 11.2 未读通知数

```
GET /api/notifications/unread-count
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "total": 5,
        "byType": {
            "system": 1,
            "apply": 2,
            "interview": 1,
            "offer": 1
        }
    }
}
```

### 11.3 标记已读

```
PUT /api/notifications/{notificationId}/read
PUT /api/notifications/read-all       # 全部标记已读
```

### 11.4 通知偏好设置

```
PUT /api/notifications/preferences
```

**请求体**：
```json
{
    "emailNotify": true,
    "smsNotify": false,
    "preferences": {
        "system": ["email", "站内"],
        "interview": ["sms", "email", "站内"],
        "offer": ["email", "站内"]
    }
}
```

---

## 12. 审核模块 (Audit)

### 12.1 待审核企业列表（就业办）

```
GET /api/admin/audit/enterprises?page=1&size=20
```

### 12.2 审核企业

```
PUT /api/admin/audit/enterprises/{enterpriseId}
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| auditStatus | Integer | 是 | 1通过/2驳回 |
| remark | String | 否 | 审核意见(驳回必填) |

### 12.3 待审核岗位列表

```
GET /api/admin/audit/positions?page=1&size=20
```

### 12.4 审核岗位

```
PUT /api/admin/audit/positions/{positionId}
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| auditStatus | Integer | 是 | 1通过/2驳回 |
| remark | String | 否 | 审核意见(驳回必填) |

### 12.5 审核记录查询

```
GET /api/admin/audit/records?targetType=enterprise&targetId=&page=1&size=20
```

---

## 13. 招聘会模块 (JobFair)

### 13.1 招聘会列表（公开）

```
GET /api/job-fairs?type=&status=&page=1&size=20
```

### 13.2 招聘会详情

```
GET /api/job-fairs/{fairId}
```

### 13.3 创建招聘会（就业办）

```
POST /api/admin/job-fairs
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| title | String | 是 | 标题 |
| type | Integer | 是 | 1线下/2线上 |
| description | String | 是 | 描述 |
| startTime | String | 是 | 开始时间 |
| endTime | String | 是 | 结束时间 |
| location | String | 否 | 线下场地 |
| onlineUrl | String | 否 | 线上地址 |
| maxEnterprises | Integer | 否 | 企业上限 |

### 13.4 更新招聘会状态

```
PUT /api/admin/job-fairs/{fairId}/status
```

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| status | Integer | 是 | 状态(0筹备/1报名中/2进行中/3结束) |

### 13.5 企业报名参加招聘会

```
POST /api/enterprise/job-fairs/{fairId}/register
```

### 13.6 学生报名参加招聘会

```
POST /api/student/job-fairs/{fairId}/register
```

### 13.7 参展企业审核（就业办）

```
PUT /api/admin/job-fairs/{fairId}/participants/{participantId}/audit
```

---

## 14. 公告模块 (Announcement)

### 14.1 公告列表

```
GET /api/announcements?page=1&size=20
```

### 14.2 公告详情

```
GET /api/announcements/{announcementId}
```

### 14.3 发布公告（就业办）

```
POST /api/admin/announcements
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| title | String | 是 | 标题 |
| content | String | 是 | 内容(富文本) |
| type | String | 是 | 类型(notice/policy/guide) |
| isTop | Boolean | 否 | 是否置顶 |
| attachmentUrls | List | 否 | 附件URL列表 |

### 14.4 置顶/下架公告

```
PUT /api/admin/announcements/{id}/top
PUT /api/admin/announcements/{id}/offline
```

---

## 15. 数据统计模块 (Analytics)

### 15.1 就业率统计（就业办）

```
GET /api/admin/analytics/employment-rate?collegeId=&majorId=&grade=2023
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "overall": {
            "total": 5000,
            "employed": 4200,
            "rate": 84.0
        },
        "byCollege": [
            {"collegeName": "计算机学院", "total": 600, "employed": 560, "rate": 93.3},
            {"collegeName": "经管学院", "total": 500, "employed": 400, "rate": 80.0}
        ]
    }
}
```

### 15.2 就业去向分布

```
GET /api/admin/analytics/destination-distribution?year=2026&type=industry
```

### 15.3 薪资分布统计

```
GET /api/admin/analytics/salary-distribution?collegeId=&majorId=
```

### 15.4 招聘活动数据统计

```
GET /api/admin/analytics/recruitment-activity?startDate=&endDate=
```

### 15.5 就业趋势统计

```
GET /api/admin/analytics/trend?startYear=2020&endYear=2026
```

### 15.6 报表导出

```
GET /api/admin/analytics/export?type=employment-rate&format=excel
```

**响应**：文件流下载

### 15.7 就业质量报告生成

```
POST /api/admin/analytics/generate-report?year=2026
```

### 15.8 数据大屏概览

```
GET /api/admin/analytics/dashboard
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "totalStudents": 5000,
        "graduatedStudents": 4800,
        "employmentRate": 84.0,
        "furtherStudyRate": 15.2,
        "averageSalary": 12.5,
        "activePositions": 320,
        "registeredEnterprises": 150,
        "totalApplications": 8600,
        "todayNewPositions": 5,
        "todayInterviews": 23
    }
}
```

---

## 16. 文件管理模块 (File)

### 16.1 文件上传

```
POST /api/files/upload
```

**请求体**：`multipart/form-data`

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| file | File | 是 | 上传文件 |
| bucket | String | 否 | 存储目录(默认根据文件类型自动选择) |

**响应**：
```json
{
    "code": 200,
    "data": {
        "fileId": "f_abc123",
        "fileName": "resume.pdf",
        "fileSize": 1024000,
        "fileUrl": "https://minio.example.com/resume/f_abc123.pdf",
        "presignedUrl": "https://minio.example.com/resume/f_abc123.pdf?token=xxx"
    }
}
```

### 16.2 获取临时访问URL

```
GET /api/files/presigned-url?fileUrl=/resume/f_abc123.pdf&expires=3600
```

---

## 17. 校企合作模块 (Cooperation)

### 17.1 合作院校列表（企业端）

```
GET /api/enterprise/cooperations?page=1&size=20
```

### 17.2 申请合作（企业端）

```
POST /api/enterprise/cooperations
```

**请求体**：

| 参数 | 类型 | 必须 | 说明 |
|------|------|:----:|------|
| collegeId | Long | 是 | 院校ID |
| coopType | String | 是 | 合作类型(实习基地/联合培养/技术合作) |
| description | String | 是 | 合作说明 |
| contactName | String | 否 | 联系人 |

### 17.3 合作审批（就业办）

```
PUT /api/admin/cooperations/{coopId}/audit
```

### 17.4 校企合作列表（就业办）

```
GET /api/admin/cooperations?status=&page=1&size=20
```

---

## 18. 职业测评模块 (Assessment)

### 18.1 测评列表

```
GET /api/assessments?page=1&size=20
```

### 18.2 开始测评

```
POST /api/assessments/{assessmentId}/start
```

### 18.3 提交测评答案

```
POST /api/assessments/{assessmentId}/submit
```

### 18.4 测评结果

```
GET /api/assessments/{assessmentId}/result
```

**响应**：
```json
{
    "code": 200,
    "data": {
        "assessmentName": "职业兴趣测评",
        "completeDate": "2026-07-01",
        "resultType": "RIASEC",
        "dimensions": [
            {"dimension": "现实型(R)", "score": 85, "description": "..."},
            {"dimension": "研究型(I)", "score": 75, "description": "..."},
            {"dimension": "艺术型(A)", "score": 45, "description": "..."},
            {"dimension": "社会型(S)", "score": 60, "description": "..."},
            {"dimension": "企业型(E)", "score": 70, "description": "..."},
            {"dimension": "常规型(C)", "score": 55, "description": "..."}
        ],
        "suggestedCareers": ["软件工程师", "系统架构师", "数据分析师"],
        "suggestedMajors": ["计算机科学与技术", "软件工程"]
    }
}
```

---

## 附录A：API 路径汇总

### A.1 公开接口（无需认证）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/refresh | Token刷新 |
| POST | /api/auth/captcha/send | 发送验证码 |
| POST | /api/auth/forgot-password | 忘记密码 |
| GET | /api/positions | 岗位搜索 |
| GET | /api/positions/{id} | 岗位详情 |
| GET | /api/positions/recommended | 热门推荐 |
| GET | /api/job-fairs | 招聘会列表 |
| GET | /api/job-fairs/{id} | 招聘会详情 |
| GET | /api/announcements | 公告列表 |
| GET | /api/announcements/{id} | 公告详情 |
| GET | /api/enterprise/{id}/public | 企业公开信息 |

### A.2 学生端接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/student/profile | 学生信息 |
| PUT | /api/student/profile | 更新学生信息 |
| GET | /api/student/dashboard | 学生仪表盘 |
| GET | /api/student/applications | 投递列表 |
| PUT | /api/student/applications/{id}/withdraw | 撤回投递 |
| GET | /api/student/interviews | 面试列表 |
| GET | /api/student/interviews/calendar | 面试日历 |
| PUT | /api/student/interviews/{id}/confirm | 确认面试 |
| PUT | /api/student/interviews/{id}/reject | 拒绝面试 |
| POST | /api/student/interviews/{id}/rating | 面试评价 |
| GET | /api/student/offers | Offer列表 |
| PUT | /api/student/offers/{id}/accept | 接受Offer |
| PUT | /api/student/offers/{id}/reject | 拒绝Offer |
| POST | /api/student/offers/compare | Offer对比 |
| GET | /api/student/bookmarks | 收藏列表 |
| POST | /api/student/bookmarks/{id} | 收藏岗位 |
| DELETE | /api/student/bookmarks/{id} | 取消收藏 |
| POST | /api/student/employment-destination | 就业去向登记 |
| POST | /api/student/job-fairs/{id}/register | 报名招聘会 |
| POST | /api/applications | 投递简历 |
| GET | /api/positions/smart-recommend | 智能推荐 |
| GET | /api/resumes | 简历列表 |
| POST | /api/resumes | 创建简历 |

### A.3 企业端接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/enterprise/profile | 企业信息 |
| PUT | /api/enterprise/profile | 更新企业信息 |
| GET | /api/enterprise/dashboard | 企业仪表盘 |
| GET | /api/enterprise/positions | 岗位列表 |
| POST | /api/enterprise/positions | 发布岗位 |
| PUT | /api/enterprise/positions/{id} | 编辑岗位 |
| PUT | /api/enterprise/positions/{id}/offline | 下架岗位 |
| PUT | /api/enterprise/positions/{id}/republish | 重新发布 |
| GET | /api/enterprise/applications | 投递列表 |
| PUT | /api/enterprise/applications/{id}/status | 更新投递状态 |
| POST | /api/enterprise/interviews | 安排面试 |
| POST | /api/enterprise/interviews/batch | 批量安排 |
| GET | /api/enterprise/interviews/calendar | 面试日历 |
| PUT | /api/enterprise/interviews/{id}/feedback | 面试反馈 |
| GET | /api/enterprise/offers | Offer列表 |
| POST | /api/enterprise/offers | 发送Offer |
| GET | /api/enterprise/offer-templates | Offer模板 |
| POST | /api/enterprise/offer-templates | 创建模板 |
| POST | /api/enterprise/job-fairs/{id}/register | 报名招聘会 |
| GET | /api/enterprise/recruit-plans | 招聘计划 |
| POST | /api/enterprise/recruit-plans | 创建计划 |
| GET | /api/enterprise/cooperations | 校企合作 |

### A.4 就业办/管理端接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/admin/audit/enterprises | 待审核企业 |
| PUT | /api/admin/audit/enterprises/{id} | 审核企业 |
| GET | /api/admin/audit/positions | 待审核岗位 |
| PUT | /api/admin/audit/positions/{id} | 审核岗位 |
| GET | /api/admin/audit/records | 审核记录 |
| POST | /api/admin/job-fairs | 创建招聘会 |
| PUT | /api/admin/job-fairs/{id}/status | 更新招聘会状态 |
| PUT | /api/admin/job-fairs/{id}/participants/{pid}/audit | 审核参展企业 |
| POST | /api/admin/announcements | 发布公告 |
| PUT | /api/admin/announcements/{id}/top | 置顶公告 |
| PUT | /api/admin/announcements/{id}/offline | 下架公告 |
| GET | /api/admin/analytics/dashboard | 数据大屏 |
| GET | /api/admin/analytics/employment-rate | 就业率统计 |
| GET | /api/admin/analytics/destination-distribution | 就业去向 |
| GET | /api/admin/analytics/salary-distribution | 薪资分布 |
| GET | /api/admin/analytics/trend | 就业趋势 |
| GET | /api/admin/analytics/export | 报表导出 |
| POST | /api/admin/analytics/generate-report | 生成报告 |
| GET | /api/admin/cooperations | 校企合作 |
| PUT | /api/admin/cooperations/{id}/audit | 合作审批 |
| GET | /api/admin/notifications/send | 发送系统通知 |

---

## 附录B：错误码速查

| Code | Message | 场景 |
|:----:|---------|------|
| 200 | success | 正常响应 |
| 1001 | user not found | 登录/查询用户不存在 |
| 1002 | invalid credentials | 密码错误 |
| 1003 | account disabled | 账号被禁用 |
| 1004 | account locked | 登录失败5次锁定 |
| 1005 | duplicate username | 注册用户名重复 |
| 1006 | verification code error | 验证码错误/过期 |
| 1007 | old password error | 原密码错误 |
| 2001 | position not found | 岗位不存在 |
| 2002 | position closed | 岗位已截止/下架 |
| 2003 | position under review | 岗位审核中 |
| 3001 | already applied | 重复投递 |
| 3002 | resume incomplete | 简历不完整(<60%) |
| 3003 | application not found | 投递记录不存在 |
| 3004 | cannot withdraw | 已被查看不可撤回 |
| 4001 | enterprise not audited | 企业未通过审核 |
| 4002 | enterprise not found | 企业不存在 |
| 5001 | interview conflict | 面试时间冲突 |
| 5002 | interview not found | 面试不存在 |
| 5003 | interview expired | 面试已过期 |
| 6001 | offer not found | Offer不存在 |
| 6002 | offer expired | Offer已过期 |
| 6003 | offer already processed | Offer已被处理 |
| 7001 | job fair full | 招聘会名额已满 |
| 7002 | already registered | 已报过名 |
| 8001 | file too large | 文件大小超限 |
| 8002 | file type not allowed | 文件类型不允�� |
| 9001 | permission denied | 权限不足 |
| 9002 | operation too frequent | 操作频繁 |

---

> **文档结束**
