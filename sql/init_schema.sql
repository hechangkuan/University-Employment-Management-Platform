-- ============================================================
-- 高校就业招聘系统 - 数据库初始化脚本
-- Database: campus_recruitment
-- ============================================================

CREATE DATABASE IF NOT EXISTS campus_recruitment
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_recruitment;

-- ============================================================
-- 1. 基础数据表
-- ============================================================

-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username        VARCHAR(50)  NOT NULL COMMENT '用户名',
    password        VARCHAR(200) NOT NULL COMMENT '密码(BCrypt)',
    real_name       VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    phone           VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email           VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    avatar          VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    role_type       TINYINT      NOT NULL COMMENT '角色类型(1学生/2企业/3就业办/9超级管理员)',
    status          TINYINT      DEFAULT 1 COMMENT '状态(0禁用/1正常/2待审核)',
    last_login_ip   VARCHAR(50)  DEFAULT NULL COMMENT '最后登录IP',
    last_login_time DATETIME     DEFAULT NULL COMMENT '最后登录时间',
    deleted         TINYINT      DEFAULT 0 COMMENT '逻辑删除(0未删/1已删)',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone),
    UNIQUE KEY uk_email (email),
    KEY idx_role_type (role_type),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 学院表
CREATE TABLE IF NOT EXISTS sys_college (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '学院ID',
    name        VARCHAR(100) NOT NULL COMMENT '学院名称',
    code        VARCHAR(20)  DEFAULT NULL COMMENT '学院编号',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述',
    sort_order  INT          DEFAULT 0 COMMENT '排序',
    status      TINYINT      DEFAULT 1 COMMENT '状态(0禁用/1启用)',
    deleted     TINYINT      DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学院表';

-- 专业表
CREATE TABLE IF NOT EXISTS sys_major (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '专业ID',
    college_id  BIGINT       NOT NULL COMMENT '所属学院ID',
    name        VARCHAR(100) NOT NULL COMMENT '专业名称',
    code        VARCHAR(20)  DEFAULT NULL COMMENT '专业编号',
    degree      VARCHAR(20)  DEFAULT NULL COMMENT '学历层次(本科/硕士/博士)',
    years       INT          DEFAULT 4 COMMENT '学制(年)',
    status      TINYINT      DEFAULT 1 COMMENT '状态(0禁用/1启用)',
    deleted     TINYINT      DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code),
    KEY idx_college (college_id),
    CONSTRAINT fk_major_college FOREIGN KEY (college_id) REFERENCES sys_college(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业表';

-- 公告表
CREATE TABLE IF NOT EXISTS sys_announcement (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    title           VARCHAR(200) NOT NULL COMMENT '标题',
    content         TEXT         NOT NULL COMMENT '内容(富文本)',
    type            VARCHAR(20)  NOT NULL COMMENT '类型(notice公告/policy政策/guide指南)',
    is_top          TINYINT      DEFAULT 0 COMMENT '是否置顶(0否/1是)',
    status          TINYINT      DEFAULT 1 COMMENT '状态(0草稿/1发布/2下架)',
    attachment_urls VARCHAR(2000) DEFAULT NULL COMMENT '附件URL列表(JSON)',
    create_by       BIGINT       DEFAULT NULL COMMENT '创建人',
    deleted         TINYINT      DEFAULT 0,
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_type (type),
    KEY idx_status_top (status, is_top)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 操作审计日志表
CREATE TABLE IF NOT EXISTS sys_audit_log (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    target_type   VARCHAR(50)  NOT NULL COMMENT '操作对象类型(enterprise/position/application)',
    target_id     BIGINT       NOT NULL COMMENT '操作对象ID',
    action        VARCHAR(50)  NOT NULL COMMENT '操作动作(audit_pass/audit_reject/delete)',
    operator_id   BIGINT       DEFAULT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50)  DEFAULT NULL COMMENT '操作人姓名',
    result        TINYINT      DEFAULT NULL COMMENT '操作结果(1成功/0失败)',
    remark        VARCHAR(500) DEFAULT NULL COMMENT '备注/驳回原因',
    details       TEXT         DEFAULT NULL COMMENT '操作详情(JSON)',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_target (target_type, target_id),
    KEY idx_operator (operator_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计日志表';

-- ============================================================
-- 2. 学生模块
-- ============================================================

-- 学生信息表
CREATE TABLE IF NOT EXISTS stu_student (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '学生ID',
    user_id           BIGINT       NOT NULL COMMENT '用户ID',
    student_no        VARCHAR(20)  NOT NULL COMMENT '学号',
    college_id        BIGINT       DEFAULT NULL COMMENT '学院ID',
    major_id          BIGINT       DEFAULT NULL COMMENT '专业ID',
    class_name        VARCHAR(50)  DEFAULT NULL COMMENT '班级',
    grade             VARCHAR(10)  DEFAULT NULL COMMENT '年级(如2023级)',
    degree            VARCHAR(20)  DEFAULT NULL COMMENT '学历(本科/硕士/博士)',
    gender            TINYINT      DEFAULT 0 COMMENT '性别(0未知/1男/2女)',
    birthday          DATE         DEFAULT NULL COMMENT '出生日期',
    enrollment_year   VARCHAR(4)   DEFAULT NULL COMMENT '入学年份',
    graduation_year   VARCHAR(4)   DEFAULT NULL COMMENT '毕业年份',
    is_graduated      TINYINT      DEFAULT 0 COMMENT '是否已毕业(0否/1是)',
    employment_status VARCHAR(30)  DEFAULT 'seeking' COMMENT '就业状态(seeking/employed/graduated/abroad/unemployed)',
    deleted           TINYINT      DEFAULT 0,
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_user (user_id),
    KEY idx_college_major (college_id, major_id),
    KEY idx_employment_status (employment_status),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_student_college FOREIGN KEY (college_id) REFERENCES sys_college(id),
    CONSTRAINT fk_student_major FOREIGN KEY (major_id) REFERENCES sys_major(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- 简历表
CREATE TABLE IF NOT EXISTS stu_resume (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '简历ID',
    student_id      BIGINT       NOT NULL COMMENT '学生ID',
    title           VARCHAR(100) DEFAULT 'My Resume' COMMENT '简历名称',
    template_id     VARCHAR(50)  DEFAULT NULL COMMENT '模板ID',
    is_default      TINYINT      DEFAULT 0 COMMENT '是否默认(0否/1是)',
    completeness    TINYINT      DEFAULT 0 COMMENT '完整度评分(0-100)',
    self_intro      TEXT         DEFAULT NULL COMMENT '自我评价',
    photo_url       VARCHAR(500) DEFAULT NULL COMMENT '照片URL',
    source_file_url VARCHAR(500) DEFAULT NULL COMMENT 'OCR原文件URL',
    status          TINYINT      DEFAULT 1 COMMENT '状态(0草稿/1已完成)',
    deleted         TINYINT      DEFAULT 0,
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_student (student_id),
    KEY idx_default (student_id, is_default),
    CONSTRAINT fk_resume_student FOREIGN KEY (student_id) REFERENCES stu_student(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历表';

-- 教育经历表
CREATE TABLE IF NOT EXISTS stu_education (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '经历ID',
    resume_id   BIGINT       NOT NULL COMMENT '简历ID',
    school_name VARCHAR(200) NOT NULL COMMENT '学校名称',
    major_name  VARCHAR(100) NOT NULL COMMENT '专业名称',
    degree      VARCHAR(20)  NOT NULL COMMENT '学历',
    start_date  DATE         NOT NULL COMMENT '开始时间',
    end_date    DATE         DEFAULT NULL COMMENT '结束时间',
    is_current  TINYINT      DEFAULT 0 COMMENT '是否在读(0否/1是)',
    gpa         VARCHAR(10)  DEFAULT NULL COMMENT 'GPA/绩点',
    description TEXT         DEFAULT NULL COMMENT '描述',
    deleted     TINYINT      DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_resume (resume_id),
    CONSTRAINT fk_education_resume FOREIGN KEY (resume_id) REFERENCES stu_resume(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教育经历表';

-- 实习/工作经历表
CREATE TABLE IF NOT EXISTS stu_experience (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '经历ID',
    resume_id     BIGINT       NOT NULL COMMENT '简历ID',
    company_name  VARCHAR(200) NOT NULL COMMENT '公司/单位名称',
    position_name VARCHAR(100) DEFAULT NULL COMMENT '职位名称',
    start_date    DATE         NOT NULL COMMENT '开始时间',
    end_date      DATE         DEFAULT NULL COMMENT '结束时间',
    is_current    TINYINT      DEFAULT 0 COMMENT '是否在职(0否/1是)',
    description   TEXT         DEFAULT NULL COMMENT '工作内容/描述',
    deleted       TINYINT      DEFAULT 0,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_resume (resume_id),
    CONSTRAINT fk_experience_resume FOREIGN KEY (resume_id) REFERENCES stu_resume(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作经历表';

-- 项目经历表
CREATE TABLE IF NOT EXISTS stu_project (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '项目ID',
    resume_id    BIGINT       NOT NULL COMMENT '简历ID',
    project_name VARCHAR(200) NOT NULL COMMENT '项目名称',
    role         VARCHAR(50)  DEFAULT NULL COMMENT '担任角色',
    start_date   DATE         NOT NULL COMMENT '开始时间',
    end_date     DATE         DEFAULT NULL COMMENT '结束时间',
    description  TEXT         DEFAULT NULL COMMENT '项目描述',
    tech_stack   VARCHAR(500) DEFAULT NULL COMMENT '技术栈',
    deleted      TINYINT      DEFAULT 0,
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_resume (resume_id),
    CONSTRAINT fk_project_resume FOREIGN KEY (resume_id) REFERENCES stu_resume(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目经历表';

-- 技能标签表
CREATE TABLE IF NOT EXISTS stu_skill (
    id        BIGINT      NOT NULL AUTO_INCREMENT COMMENT '技能ID',
    resume_id BIGINT      NOT NULL COMMENT '简历ID',
    name      VARCHAR(50) NOT NULL COMMENT '技能名称',
    level     TINYINT     DEFAULT NULL COMMENT '熟练度(1-5)',
    deleted   TINYINT     DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_resume (resume_id),
    CONSTRAINT fk_skill_resume FOREIGN KEY (resume_id) REFERENCES stu_resume(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能标签表';

-- ============================================================
-- 3. 企业模块
-- ============================================================

-- 企业信息表
CREATE TABLE IF NOT EXISTS ent_enterprise (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '企业ID',
    user_id         BIGINT       NOT NULL COMMENT '用户ID',
    company_name    VARCHAR(200) NOT NULL COMMENT '企业名称',
    credit_code     VARCHAR(50)  NOT NULL COMMENT '统一社会信用代码',
    company_type    VARCHAR(50)  DEFAULT NULL COMMENT '企业类型(国企/民企/外企/合资/事业单位)',
    industry        VARCHAR(50)  DEFAULT NULL COMMENT '所属行业',
    company_size    VARCHAR(20)  DEFAULT NULL COMMENT '规模(1-50/50-200/200-1000/1000+)',
    province        VARCHAR(50)  DEFAULT NULL COMMENT '所在省',
    city            VARCHAR(50)  DEFAULT NULL COMMENT '所在市',
    address         VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    website         VARCHAR(200) DEFAULT NULL COMMENT '企业官网',
    description     TEXT         DEFAULT NULL COMMENT '企业简介',
    license_url     VARCHAR(500) DEFAULT NULL COMMENT '营业执照URL',
    logo            VARCHAR(500) DEFAULT NULL COMMENT '企业Logo',
    contact_name    VARCHAR(50)  DEFAULT NULL COMMENT '联系人姓名',
    contact_phone   VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    credit_rating   TINYINT      DEFAULT 3 COMMENT '信用等级(1-5)',
    audit_status    TINYINT      DEFAULT 0 COMMENT '审核状态(0待审/1通过/2驳回)',
    audit_remark    VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    deleted         TINYINT      DEFAULT 0,
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_credit_code (credit_code),
    KEY idx_user (user_id),
    KEY idx_audit_status (audit_status),
    KEY idx_industry (industry),
    CONSTRAINT fk_enterprise_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业信息表';

-- 招聘计划表
CREATE TABLE IF NOT EXISTS ent_recruit_plan (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '计划ID',
    enterprise_id   BIGINT       NOT NULL COMMENT '企业ID',
    plan_name       VARCHAR(200) NOT NULL COMMENT '计划名称',
    academic_year   VARCHAR(20)  NOT NULL COMMENT '学年(如2026-2027)',
    semester        VARCHAR(10)  NOT NULL COMMENT '学期(春季/秋季)',
    target_colleges TEXT         DEFAULT NULL COMMENT '目标院校ID列表(JSON)',
    target_majors   TEXT         DEFAULT NULL COMMENT '目标专业(JSON)',
    plan_headcount  INT          DEFAULT NULL COMMENT '计划招聘人数',
    start_date      DATE         DEFAULT NULL COMMENT '开始日期',
    end_date        DATE         DEFAULT NULL COMMENT '结束日期',
    status          TINYINT      DEFAULT 0 COMMENT '状态(0草稿/1进行中/2已结束)',
    deleted         TINYINT      DEFAULT 0,
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_enterprise (enterprise_id),
    KEY idx_academic_year (academic_year),
    CONSTRAINT fk_plan_enterprise FOREIGN KEY (enterprise_id) REFERENCES ent_enterprise(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招聘计划表';

-- ============================================================
-- 4. 岗位模块
-- ============================================================

-- 岗位表
CREATE TABLE IF NOT EXISTS pos_position (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
    enterprise_id   BIGINT       NOT NULL COMMENT '企业ID',
    recruit_plan_id BIGINT       DEFAULT NULL COMMENT '招聘计划ID',
    title           VARCHAR(200) NOT NULL COMMENT '岗位名称',
    category        VARCHAR(50)  DEFAULT NULL COMMENT '岗位类别(技术/市场/运营/职能/设计/产品)',
    type            TINYINT      DEFAULT 1 COMMENT '类型(1全职/2实习/3兼职)',
    headcount       INT          DEFAULT NULL COMMENT '招聘人数',
    degree_required VARCHAR(50)  DEFAULT NULL COMMENT '学历要求(不限/大专/本科/硕士/博士)',
    major_required  VARCHAR(500) DEFAULT NULL COMMENT '专业要求(JSON数组)',
    salary_min      DECIMAL(10,2) DEFAULT NULL COMMENT '薪资下限(K/月)',
    salary_max      DECIMAL(10,2) DEFAULT NULL COMMENT '薪资上限(K/月)',
    salary_detail   VARCHAR(500) DEFAULT NULL COMMENT '薪资说明',
    province        VARCHAR(50)  DEFAULT NULL COMMENT '工作省',
    city            VARCHAR(50)  DEFAULT NULL COMMENT '工作市',
    district        VARCHAR(50)  DEFAULT NULL COMMENT '工作区',
    address         VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    description     TEXT         DEFAULT NULL COMMENT '岗位描述',
    requirement     TEXT         DEFAULT NULL COMMENT '任职要求',
    benefit         TEXT         DEFAULT NULL COMMENT '福利待遇',
    view_count      INT          DEFAULT 0 COMMENT '浏览次数',
    apply_count     INT          DEFAULT 0 COMMENT '投递次数',
    status          TINYINT      DEFAULT 0 COMMENT '状态(0草稿/1待审核/2发布中/3已下架/4已截止)',
    audit_status    TINYINT      DEFAULT 0 COMMENT '审核状态(0待审/1通过/2驳回)',
    audit_remark    VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    deadline        DATETIME     DEFAULT NULL COMMENT '截止日期',
    publish_time    DATETIME     DEFAULT NULL COMMENT '发布时间',
    sort_order      INT          DEFAULT 0 COMMENT '排序权重',
    deleted         TINYINT      DEFAULT 0,
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_enterprise (enterprise_id),
    KEY idx_category_status (category, status),
    KEY idx_city (city),
    KEY idx_type (type),
    KEY idx_publish_time (publish_time),
    FULLTEXT KEY ft_title (title),
    CONSTRAINT fk_position_enterprise FOREIGN KEY (enterprise_id) REFERENCES ent_enterprise(id),
    CONSTRAINT fk_position_plan FOREIGN KEY (recruit_plan_id) REFERENCES ent_recruit_plan(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

-- 岗位技能标签表
CREATE TABLE IF NOT EXISTS pos_position_skill (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'ID',
    position_id BIGINT      NOT NULL COMMENT '岗位ID',
    skill_name  VARCHAR(50) NOT NULL COMMENT '技能名称',
    deleted     TINYINT     DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_position (position_id),
    CONSTRAINT fk_skill_position FOREIGN KEY (position_id) REFERENCES pos_position(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位技能标签表';

-- 学生收藏岗位表
CREATE TABLE IF NOT EXISTS stu_position_bookmark (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    student_id  BIGINT   NOT NULL,
    position_id BIGINT   NOT NULL,
    deleted     TINYINT  DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_position (student_id, position_id),
    KEY idx_student (student_id),
    CONSTRAINT fk_bookmark_student FOREIGN KEY (student_id) REFERENCES stu_student(id),
    CONSTRAINT fk_bookmark_position FOREIGN KEY (position_id) REFERENCES pos_position(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生收藏岗位表';

-- ============================================================
-- 5. 投递模块
-- ============================================================

-- 投递记录表
CREATE TABLE IF NOT EXISTS app_application (
    id                     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '投递ID',
    position_id            BIGINT       NOT NULL COMMENT '岗位ID',
    student_id             BIGINT       NOT NULL COMMENT '学生ID',
    resume_id              BIGINT       NOT NULL COMMENT '简历ID',
    status                 TINYINT      NOT NULL DEFAULT 0 COMMENT '状态(0已投递/1被查看/2筛选通过/3面试中/4已录用/5未通过/6已撤回)',
    enterprise_viewed      TINYINT      DEFAULT 0 COMMENT '企业是否已查看(0否/1是)',
    enterprise_viewed_time DATETIME     DEFAULT NULL COMMENT '查看时间',
    cover_message          VARCHAR(500) DEFAULT NULL COMMENT '投递附言',
    remark                 VARCHAR(500) DEFAULT NULL COMMENT '备注',
    deleted                TINYINT      DEFAULT 0,
    create_time            DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time            DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_position (student_id, position_id),
    KEY idx_position (position_id),
    KEY idx_student_status (student_id, status),
    KEY idx_enterprise_view (position_id, status),
    CONSTRAINT fk_application_position FOREIGN KEY (position_id) REFERENCES pos_position(id),
    CONSTRAINT fk_application_student FOREIGN KEY (student_id) REFERENCES stu_student(id),
    CONSTRAINT fk_application_resume FOREIGN KEY (resume_id) REFERENCES stu_resume(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投递记录表';

-- ============================================================
-- 6. 面试模块
-- ============================================================

-- 面试表
CREATE TABLE IF NOT EXISTS int_interview (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '面试ID',
    application_id  BIGINT       NOT NULL COMMENT '投递ID',
    enterprise_id   BIGINT       NOT NULL COMMENT '企业ID',
    student_id      BIGINT       NOT NULL COMMENT '学生ID',
    position_id     BIGINT       DEFAULT NULL COMMENT '岗位ID',
    interviewer     VARCHAR(100) DEFAULT NULL COMMENT '面试官',
    type            TINYINT      DEFAULT 1 COMMENT '面试方式(1线上/2线下)',
    meeting_url     VARCHAR(500) DEFAULT NULL COMMENT '线上面试链接',
    location        VARCHAR(500) DEFAULT NULL COMMENT '线下面试地点',
    start_time      DATETIME     NOT NULL COMMENT '面试开始时间',
    end_time        DATETIME     DEFAULT NULL COMMENT '面试结束时间',
    duration        INT          DEFAULT NULL COMMENT '时长(分钟)',
    status          TINYINT      DEFAULT 0 COMMENT '状态(0待确认/1已确认/2已拒绝/3已完成/4已取消)',
    feedback        TEXT         DEFAULT NULL COMMENT '面试反馈',
    result          TINYINT      DEFAULT NULL COMMENT '面试结果(0待定/1通过/2未通过)',
    round           TINYINT      DEFAULT 1 COMMENT '面试轮次',
    notify_sent     TINYINT      DEFAULT 0 COMMENT '是否已通知(0否/1是)',
    student_rating  TINYINT      DEFAULT NULL COMMENT '学生评分(1-5,匿名)',
    student_comment VARCHAR(500) DEFAULT NULL COMMENT '学生评价',
    is_anonymous    TINYINT      DEFAULT 1 COMMENT '是否匿名评价',
    deleted         TINYINT      DEFAULT 0,
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_application (application_id),
    KEY idx_enterprise (enterprise_id),
    KEY idx_student (student_id),
    KEY idx_start_time (start_time),
    KEY idx_status (status),
    CONSTRAINT fk_interview_application FOREIGN KEY (application_id) REFERENCES app_application(id),
    CONSTRAINT fk_interview_enterprise FOREIGN KEY (enterprise_id) REFERENCES ent_enterprise(id),
    CONSTRAINT fk_interview_student FOREIGN KEY (student_id) REFERENCES stu_student(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试表';

-- ============================================================
-- 7. Offer模块
-- ============================================================

-- Offer表
CREATE TABLE IF NOT EXISTS off_offer (
    id                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'OfferID',
    application_id       BIGINT       NOT NULL COMMENT '投递ID',
    enterprise_id        BIGINT       NOT NULL COMMENT '企业ID',
    student_id           BIGINT       NOT NULL COMMENT '学生ID',
    position_id          BIGINT       DEFAULT NULL COMMENT '岗位ID',
    offer_code           VARCHAR(50)  DEFAULT NULL COMMENT 'Offer编号',
    salary               DECIMAL(10,2) DEFAULT NULL COMMENT '录用薪资(K/月)',
    entry_date           DATE         DEFAULT NULL COMMENT '入职日期',
    entry_location       VARCHAR(500) DEFAULT NULL COMMENT '入职地点',
    contract_years       INT          DEFAULT NULL COMMENT '合同年限',
    probation_months     INT          DEFAULT NULL COMMENT '试用期(月)',
    description          TEXT         DEFAULT NULL COMMENT 'Offer说明',
    template_id          BIGINT       DEFAULT NULL COMMENT '模板ID',
    file_url             VARCHAR(500) DEFAULT NULL COMMENT 'Offer文件URL',
    status               TINYINT      DEFAULT 0 COMMENT '状态(0待发送/1已发送/2已接受/3已拒绝/4已过期)',
    student_response_time DATETIME    DEFAULT NULL COMMENT '学生响应时间',
    expire_time          DATETIME     DEFAULT NULL COMMENT '过期时间',
    deleted              TINYINT      DEFAULT 0,
    create_time          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_offer_code (offer_code),
    KEY idx_application (application_id),
    KEY idx_enterprise (enterprise_id),
    KEY idx_student_status (student_id, status),
    CONSTRAINT fk_offer_application FOREIGN KEY (application_id) REFERENCES app_application(id),
    CONSTRAINT fk_offer_enterprise FOREIGN KEY (enterprise_id) REFERENCES ent_enterprise(id),
    CONSTRAINT fk_offer_student FOREIGN KEY (student_id) REFERENCES stu_student(id),
    CONSTRAINT fk_offer_position FOREIGN KEY (position_id) REFERENCES pos_position(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Offer表';

-- Offer模板表
CREATE TABLE IF NOT EXISTS off_offer_template (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '模板ID',
    enterprise_id BIGINT       NOT NULL COMMENT '企业ID',
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    content       TEXT         NOT NULL COMMENT '模板内容',
    is_default    TINYINT      DEFAULT 0 COMMENT '是否默认(0否/1是)',
    deleted       TINYINT      DEFAULT 0,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_enterprise (enterprise_id),
    CONSTRAINT fk_template_enterprise FOREIGN KEY (enterprise_id) REFERENCES ent_enterprise(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Offer模板表';

-- ============================================================
-- 8. 通知模块
-- ============================================================

-- 通知表
CREATE TABLE IF NOT EXISTS not_notification (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    user_id     BIGINT       NOT NULL COMMENT '接收用户ID',
    title       VARCHAR(200) NOT NULL COMMENT '标题',
    content     TEXT         DEFAULT NULL COMMENT '内容',
    type        VARCHAR(20)  NOT NULL COMMENT '类型(system/apply/interview/offer/activity)',
    ref_id      BIGINT       DEFAULT NULL COMMENT '关联业务ID',
    is_read     TINYINT      DEFAULT 0 COMMENT '是否已读(0否/1是)',
    read_time   DATETIME     DEFAULT NULL COMMENT '阅读时间',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_read (user_id, is_read),
    KEY idx_type (type),
    KEY idx_create_time (create_time),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- 通知偏好表
CREATE TABLE IF NOT EXISTS not_preference (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    user_id   BIGINT       NOT NULL,
    type      VARCHAR(20)  NOT NULL COMMENT '通知类型',
    channel   VARCHAR(50)  NOT NULL COMMENT '通知渠道(email/sms/站内)',
    enabled   TINYINT      DEFAULT 1 COMMENT '是否启用',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_type_channel (user_id, type, channel),
    CONSTRAINT fk_pref_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知偏好表';

-- ============================================================
-- 9. 招聘会模块
-- ============================================================

-- 招聘会表
CREATE TABLE IF NOT EXISTS far_job_fair (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '招聘会ID',
    title           VARCHAR(200) NOT NULL COMMENT '标题',
    type            TINYINT      DEFAULT 1 COMMENT '类型(1线下/2线上)',
    description     TEXT         DEFAULT NULL COMMENT '描述',
    start_time      DATETIME     NOT NULL COMMENT '开始时间',
    end_time        DATETIME     NOT NULL COMMENT '结束时间',
    location        VARCHAR(500) DEFAULT NULL COMMENT '线下场地(线下)',
    online_url      VARCHAR(500) DEFAULT NULL COMMENT '线上链接(线上)',
    max_enterprises INT          DEFAULT NULL COMMENT '企业上限',
    max_students    INT          DEFAULT NULL COMMENT '学生上限',
    status          TINYINT      DEFAULT 0 COMMENT '状态(0筹备中/1报名中/2进行中/3已结束)',
    cover_url       VARCHAR(500) DEFAULT NULL COMMENT '封面图',
    create_by       BIGINT       DEFAULT NULL COMMENT '创建人',
    deleted         TINYINT      DEFAULT 0,
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status (status),
    KEY idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招聘会表';

-- 招聘会参展企业表
CREATE TABLE IF NOT EXISTS far_fair_participant (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    fair_id     BIGINT   NOT NULL COMMENT '招聘会ID',
    enterprise_id BIGINT NOT NULL COMMENT '企业ID',
    audit_status TINYINT DEFAULT 0 COMMENT '审核状态(0待审/1通过/2驳回)',
    booth_number VARCHAR(20) DEFAULT NULL COMMENT '展位号',
    deleted     TINYINT DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_fair_enterprise (fair_id, enterprise_id),
    KEY idx_fair (fair_id),
    KEY idx_enterprise (enterprise_id),
    CONSTRAINT fk_participant_fair FOREIGN KEY (fair_id) REFERENCES far_job_fair(id),
    CONSTRAINT fk_participant_enterprise FOREIGN KEY (enterprise_id) REFERENCES ent_enterprise(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='参展企业表';

-- 招聘会学生报名表
CREATE TABLE IF NOT EXISTS far_fair_registration (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    fair_id     BIGINT   NOT NULL COMMENT '招聘会ID',
    student_id  BIGINT   NOT NULL COMMENT '学生ID',
    status      TINYINT  DEFAULT 0 COMMENT '状态(0已报名/1已签到/2已取消)',
    deleted     TINYINT  DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_fair_student (fair_id, student_id),
    KEY idx_fair (fair_id),
    CONSTRAINT fk_registration_fair FOREIGN KEY (fair_id) REFERENCES far_job_fair(id),
    CONSTRAINT fk_registration_student FOREIGN KEY (student_id) REFERENCES stu_student(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生报名表';

-- ============================================================
-- 10. 职业测评模块
-- ============================================================

-- 测评表
CREATE TABLE IF NOT EXISTS asm_assessment (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(200) NOT NULL COMMENT '测评名称',
    type        VARCHAR(50)  NOT NULL COMMENT '测评类型(职业兴趣/性格/能力)',
    description TEXT         DEFAULT NULL COMMENT '测评说明',
    questions   TEXT         NOT NULL COMMENT '题目(JSON)',
    status      TINYINT      DEFAULT 1 COMMENT '状态(0草稿/1发布)',
    deleted     TINYINT      DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测评表';

-- 测评结果表
CREATE TABLE IF NOT EXISTS asm_assessment_result (
    id            BIGINT   NOT NULL AUTO_INCREMENT,
    student_id    BIGINT   NOT NULL COMMENT '学生ID',
    assessment_id BIGINT   NOT NULL COMMENT '测评ID',
    complete_time DATETIME DEFAULT NULL COMMENT '完成时间',
    result        TEXT     DEFAULT NULL COMMENT '测评结果(JSON)',
    report        TEXT     DEFAULT NULL COMMENT '测评报告(JSON)',
    deleted       TINYINT  DEFAULT 0,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_student (student_id),
    KEY idx_assessment (assessment_id),
    CONSTRAINT fk_result_student FOREIGN KEY (student_id) REFERENCES stu_student(id),
    CONSTRAINT fk_result_assessment FOREIGN KEY (assessment_id) REFERENCES asm_assessment(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测评结果表';

-- ============================================================
-- 11. 校企合作模块
-- ============================================================

-- 校企合作表
CREATE TABLE IF NOT EXISTS coop_cooperation (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    enterprise_id BIGINT       NOT NULL COMMENT '企业ID',
    college_id    BIGINT       NOT NULL COMMENT '院校ID',
    coop_type     VARCHAR(50)  NOT NULL COMMENT '合作类型(实习基地/联合培养/技术合作/就业基地)',
    description   TEXT         DEFAULT NULL COMMENT '合作说明',
    contact_name  VARCHAR(50)  DEFAULT NULL COMMENT '企业联系人',
    contact_phone VARCHAR(20)  DEFAULT NULL COMMENT '联系人电话',
    status        TINYINT      DEFAULT 0 COMMENT '状态(0待审核/1通过/2驳回)',
    audit_remark  VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    deleted       TINYINT      DEFAULT 0,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_enterprise_college_type (enterprise_id, college_id, coop_type),
    KEY idx_enterprise (enterprise_id),
    KEY idx_college (college_id),
    KEY idx_status (status),
    CONSTRAINT fk_coop_enterprise FOREIGN KEY (enterprise_id) REFERENCES ent_enterprise(id),
    CONSTRAINT fk_coop_college FOREIGN KEY (college_id) REFERENCES sys_college(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校企合作表';
