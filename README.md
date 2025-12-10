# Restaurant Reservation System - Final Project

## 🎯 项目概览

这是一个完整的餐厅预约系统，实现了以下功能：

### Phase 1: 多环境配置
- 开发环境 (H2 内存数据库)
- 生产环境 (PostgreSQL + Flyway)
- JWT 认证安全机制

### Phase 2: 数据库迁移
- 使用 Flyway 管理数据库版本
- 5 个迁移脚本确保数据库一致性

### Phase 3: JWT 安全认证
- 用户注册/登录功能
- JWT Token 生成与验证
- Spring Security 权限控制

### Phase 4: 前端界面
- HTML 简易版本
- Vue 3 完整版本 (Element Plus + Pinia)

### Phase 5: 容器化部署
- Docker Compose 一键部署
- PostgreSQL 数据库容器
- Spring Boot API 容器
- Metabase 分析仪表板

### Phase 6: DevOps 集成
- 多阶段 Docker 构建
- 健康检查机制
- 网络隔离与数据持久化

### Phase 7: API 文档与监控
- Swagger OpenAPI 文档
- Spring Boot Actuator 健康监控

## 🚀 快速开始

### 后端启动 (开发模式)
```bash
cd reservation-api
mvn spring-boot:run
```

### 前端启动 (Vue 3)
```bash
cd frontend
npm install
npm run dev
```

### 容器化部署
```bash
docker-compose up -d
```

## 📁 项目结构

```
├── reservation-api/          # Spring Boot 后端
│   ├── src/main/java/       # Java 源代码
│   ├── src/main/resources/  # 配置文件和迁移脚本
│   └── Dockerfile           # Docker 构建文件
├── frontend/                # Vue 3 前端
│   ├── src/                 # Vue 组件和页面
│   ├── public/              # 静态资源
│   └── package.json         # 前端依赖
├── frontend-simple/         # HTML 简易前端
│   └── index.html           # 简化的前端界面
├── docker-compose.yml       # 容器编排配置
└── README.md               # 项目说明文档
```

## 🔧 技术栈

### 后端
- Java 21
- Spring Boot 3.3.5
- Spring Security + JWT
- PostgreSQL + Flyway
- Swagger UI 文档
- Maven 构建工具

### 前端
- Vue 3 + Vite
- Element Plus UI 组件库
- Pinia 状态管理
- Axios HTTP 客户端
- Vue Router 路由

### DevOps
- Docker 容器化
- Docker Compose 编排
- Metabase 数据分析
- Nginx 反向代理 (可选)

## 🌐 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 后端 API | http://localhost:8080 | RESTful API |
| Swagger 文档 | http://localhost:8080/swagger-ui.html | API 文档 |
| Vue 前端 | http://localhost:5173 | Vue 3 应用 |
| HTML 前端 | http://localhost:8080 | 简化版前端 |
| Metabase | http://localhost:3001 | 数据分析仪表板 |
| PostgreSQL | localhost:5432 | 数据库 |

## 🔐 默认用户

系统初始化时会创建以下默认角色：
- ROLE_CUSTOMER (普通用户)
- ROLE_STAFF (员工)
- ROLE_MANAGER (经理)
- ROLE_SUPER_ADMIN (超级管理员)

注册新用户会自动分配 ROLE_CUSTOMER 角色。

## 📊 数据库设计

使用 Flyway 管理的数据库迁移脚本：
1. V1__create_restaurants_table.sql - 餐厅表
2. V2__create_tables_table.sql - 餐桌表
3. V3__create_customers_table.sql - 客户表
4. V4__create_reservations_table.sql - 预约表
5. V5__create_users_and_roles.sql - 用户和角色表

## 🛠️ 开发指南

### 环境变量
```properties
# 开发环境 (application-dev.properties)
spring.datasource.url=jdbc:h2:mem:restaurantdb
jwt.secret=dev-secret-key-please-change-in-production-min-256-bits
cors.allowed-origins=http://localhost:5173,http://localhost:3000

# 生产环境 (application-prod.properties)
spring.datasource.url=jdbc:postgresql://localhost:5432/restaurantdb
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
jwt.secret=production-secret-key-change-me-at-least-256-bits-long-for-security
```

### Docker 构建参数
- Java 基础镜像: eclipse-temurin:21-jre-alpine
- 多阶段构建优化镜像大小
- 健康检查确保服务可用性

## 📈 Metabase 分析

通过 Metabase 可以创建以下分析报表：
1. 餐厅预约趋势分析
2. 用户行为统计
3. 收入预测模型
4. 高峰时段分析
5. 客户满意度调查

访问 Metabase 进行初始化配置：
1. 打开 http://localhost:3001
2. 选择数据库类型: PostgreSQL
3. 连接信息:
   - Host: postgres
   - Port: 5432
   - Database name: restaurantdb
   - Username: postgres
   - Password: postgres

## 🚨 安全注意事项

1. 生产环境中必须更改 JWT 密钥
2. 数据库密码不应硬编码在配置文件中
3. 建议使用环境变量或密钥管理服务
4. 启用 HTTPS 加密传输
5. 定期更新依赖包修复安全漏洞

## 📦 部署选项

### 本地开发
- 使用 H2 内存数据库
- 简化配置便于调试

### 生产部署
- PostgreSQL 持久化存储
- Docker 容器化部署
- Metabase 数据分析
- 可扩展的微服务架构

## 🤝 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交更改
4. 发起 Pull Request

## 📄 许可证

本项目仅供学习和参考使用。

---
🎉 **恭喜完成所有 Phase！** 这是一个完整的现代化餐厅预约系统，包含了企业级应用的所有关键特性。