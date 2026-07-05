# 高校就业招聘系统 (Campus Recruitment System)

> 基于 Spring Boot 3 + Vue 3 的全流程校园招聘管理平台

## 📋 系统概述

本系统服务于**高校就业办、企业、在校学生**三类核心用户，覆盖校园招聘全流程，包括岗位发布、简历投递、筛选面试、录用管理、数据分析等功能。

## 🏗 技术架构

### 后端
- **框架**: Spring Boot 3.2 + Spring Security + MyBatis-Plus
- **数据库**: MySQL 8.0 + Redis 7.0
- **消息队列**: RabbitMQ
- **搜索引擎**: Elasticsearch (预留)
- **文件存储**: MinIO (兼容 S3)
- **API文档**: Knife4j (Swagger)

### 前端
- **框架**: Vue 3 + TypeScript + Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **数据可视化**: ECharts

## 🚀 快速开始

### 前置条件

- JDK 17+
- Maven 3.8+
- Node.js 18+
- Docker & Docker Compose

### 1. 启动中间件

```bash
docker compose -f docker/docker-compose.yml up -d
```

### 2. 初始化数据库

```bash
# 数据库表会自动初始化
mysql -h 127.0.0.1 -u root -proot123 campus_recruitment < sql/init_schema.sql
mysql -h 127.0.0.1 -u root -proot123 campus_recruitment < sql/init_data.sql
```

### 3. 启动后端

```bash
cd backend
mvn clean install -DskipTests
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

API 文档访问: http://localhost:8080/doc.html

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端访问: http://localhost:5173

## 📁 项目结构

```
├── backend/                          # 后端项目 (Spring Boot)
│   └── src/main/java/com/campus/recruitment/
│       ├── common/                   # 公共模块 (通用返回体、异常、配置)
│       ├── security/                 # 安全模块 (JWT认证、权限)
│       ├── modules/                  # 业务模块
│       │   ├── auth/                 # 认证模块
│       │   ├── user/                 # 用户管理
│       │   ├── student/              # 学生模块
│       │   ├── resume/               # 简历模块
│       │   ├── enterprise/           # 企业模块
│       │   ├── position/             # 岗位模块
│       │   ├── application/          # 投递模块
│       │   ├── interview/            # 面试模块
│       │   ├── offer/                # Offer模块
│       │   ├── notification/         # 通知模块
│       │   ├── audit/                # 审核模块
│       │   ├── jobfair/              # 招聘会模块
│       │   ├── announcement/         # 公告模块
│       │   ├── analytics/            # 数据统计模块
│       │   ├── assessment/           # 职业测评模块
│       │   ├── file/                 # 文件管理模块
│       │   └── cooperation/          # 校企合作模块
│       └── resources/
├── frontend/                         # 前端项目 (Vue 3)
│   └── src/
│       ├── api/                      # API调用层
│       ├── layouts/                  # 布局组件
│       ├── views/                    # 页面视图
│       │   ├── auth/                 # 登录注册
│       │   ├── student/              # 学生端
│       │   ├── enterprise/           # 企业端
│       │   └── admin/                # 就业办端
│       ├── stores/                   # Pinia状态管理
│       ├── router/                   # 路由配置
│       └── utils/                    # 工具函数
├── sql/                              # 数据库脚本
├── docker/                           # Docker编排
└── docs/                             # 项目文档
```

## 👥 用户角色

| 角色 | 说明 | 核心功能 |
|------|------|----------|
| 🎓 学生 | 在校学生 | 简历管理、岗位搜索、投递简历、面试管理 |
| 🏢 企业 | 招聘单位 | 岗位管理、简历筛选、面试安排、Offer管理 |
| 📋 就业办 | 高校管理方 | 企业审核、岗位审核、数据统计、招聘会管理 |

## ✨ 创新功能

- **AI智能岗位推荐**: 基于学生专业与技能画像的个性化推荐
- **OCR简历解析**: 上传简历图片/PDF自动识别填充
- **就业数据大屏**: 实时数据可视化看板
- **线上面试集成**: 支持第三方视频会议
- **Offer对比**: 多维度对比辅助决策
- **简历完整度评分**: AI检测缺失项并给出优化建议
- **职业测评**: 在线职业兴趣与能力测评
- **校企合作**: 合作关系管理与维护

## 📄 文档

详见 [docs/](docs/) 目录：
- [需求规格说明书](docs/01-需求规格说明书.md)
- [系统设计文档](docs/02-系统设计文档.md)
- [API接口文档](docs/03-API接口文档.md)
- [部署文档](docs/04-部署文档.md)

## 📊 默认账户
  ┌────────────┬──────────────────────────────────────────────────────────┬───────────────────────┐
  │    角色    │                          用户名                          │         说明          │
  ├────────────┼──────────────────────────────────────────────────────────┼───────────────────────┤
  │ 超级管理员 │ admin                                                    │ 系统管理员            │
  ├────────────┼──────────────────────────────────────────────────────────┼───────────────────────┤
  │ 就业办     │ jobcenter                                                │ 就业办管理员          │
  ├────────────┼──────────────────────────────────────────────────────────┼───────────────────────┤
  │ 学生       │ zhangsan / lisi / wangwu / zhaoliu / sunqi               │ 不同专业/年级         │
  ├────────────┼──────────────────────────────────────────────────────────┼───────────────────────┤
  │ 企业       │ techstar / cloudwise / futurebank / healthcare / edutech │ 互联网/金融/医疗/教育 │
  └────────────┴──────────────────────────────────────────────────────────┴───────────────────────

> 学生和企业账户需通过注册流程创建。
