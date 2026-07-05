# 高校就业招聘系统 — 文档索引

> **项目名称**：Campus Recruitment System  
> **技术栈**：Spring Boot 3.2 + Vue 3 + MySQL + Redis + RabbitMQ + Elasticsearch + MinIO  
> **角色**：学生 / 企业 / 就业办  
> **版本**：v1.0

---

## 文档列表

| # | 文档名称 | 说明 |
|:-:|----------|------|
| 1 | [需求规格说明书](01-需求规格说明书.md) | 系统功能需求、用例模型、数据模型、非功能需求 |
| 2 | [系统设计文档](02-系统设计文档.md) | 架构设计、技术选型、模块设计、数据库设计、安全设计 |
| 3 | [API接口文档](03-API接口文档.md) | 18个模块共200+个RESTful API接口定义 |
| 4 | [部署文档](04-部署文档.md) | 开发/测试/生产环境部署、Docker编排、CI/CD、运维指南 |

## 项目快速概览

### 用户角色

| 角色 | 说明 |
|------|------|
| 🎓 在校学生 | 简历管理、岗位搜索、投递简历、面试管理、Offer确认 |
| 🏢 企业用户 | 企业信息、岗位管理、简历筛选、面试安排、Offer发放 |
| 📋 就业办 | 企业审核、岗位审核、招聘会管理、数据大屏、统计分析 |

### 创新功能亮点

- 🤖 **AI智能推荐**：基于学生画像的岗位个性化推荐
- 📄 **OCR简历解析**：上传简历图片/PDF自动识别填充
- 📊 **就业数据大屏**：实时就业数据可视化看板
- 🎥 **线上面试集成**：支持第三方视频会议平台
- 📈 **招聘漏斗分析**：从投递到录用的全流程转化分析
- 🔍 **Offer对比**：多维度Offer对比辅助决策
- 🧭 **职业测评**：在线职业兴趣测评与建议
- 🤝 **校企合作**：校企合作关系管理与维护

### 核心技术栈

```
后端: Java 17 + Spring Boot 3.2 + Spring Security + MyBatis-Plus
前端: Vue 3 + TypeScript + Element Plus + ECharts
数据库: MySQL 8.0 + Redis 7.0 + Elasticsearch 8.x
中间件: RabbitMQ + MinIO + Nacos
部署: Docker + Docker Compose + Nginx
监控: Prometheus + Grafana + ELK
CI/CD: GitLab CI / Jenkins
```
