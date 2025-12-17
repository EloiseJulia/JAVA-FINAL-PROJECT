# Restaurant Reservation System - 项目演讲大纲

## 演讲者信息
- **姓名**: Kane 许杰翔
- **学号**: 2023901702
- **项目**: Restaurant Reservation System (餐厅预订系统)

---

## 一、项目概述 (2分钟)

### 1.1 项目简介
- **项目名称**: Restaurant Reservation System
- **项目类型**: 全栈 Web 应用（Spring Boot + Vue.js）
- **业务场景**: 类似 OpenTable、TheFork 的餐厅预订平台
- **核心功能**: 餐厅浏览、桌位查询、在线预订、订单管理

### 1.2 技术栈
- **后端**: Spring Boot 3.3.4 + Java 21
- **前端**: Vue 3 + Element Plus + Vite
- **数据库**: PostgreSQL 16 (生产) / H2 (开发)
- **部署**: Docker + Docker Compose + Nginx
- **其他**: Flyway (数据库迁移)、JWT 认证、Swagger API 文档

---

## 二、项目文件目录结构详解 (5分钟)

### 2.1 项目根目录结构

```
java-final-project/
├── reservation-api/          # 后端 Spring Boot 项目
├── frontend/                 # 前端 Vue.js 项目
├── nginx/                    # Nginx 反向代理配置
├── docker-compose.prod.yml   # 生产环境 Docker 编排
├── docker-compose.analytics.yml  # 数据分析服务编排
├── README.md                 # 项目主文档
├── subject.md               # 项目需求文档
├── DEPLOYMENT.md            # 部署文档
├── api-tests.http           # API 测试用例
├── backup.sql              # 数据库备份
└── ressources/              # 项目资源文件
```

---

### 2.2 后端项目结构 (`reservation-api/`)

#### 2.2.1 项目配置文件
```
reservation-api/
├── pom.xml                  # Maven 项目配置
│   ├── Spring Boot 3.3.4
│   ├── Java 21
│   ├── Spring Data JPA
│   ├── Flyway 数据库迁移
│   ├── JWT 认证库
│   └── Swagger/OpenAPI 文档
```

#### 2.2.2 源代码结构 (`src/main/java/`)
```
com/restaurant/reservationapi/
├── ReservationApiApplication.java  # Spring Boot 主启动类
│
├── controller/              # REST API 控制器层
│   ├── RestaurantController.java      # 餐厅相关 API
│   ├── ReservationController.java     # 预订相关 API
│   ├── CustomerController.java        # 客户相关 API
│   ├── ReviewController.java         # 评价相关 API
│   └── AuthController.java           # 认证相关 API
│
├── service/                 # 业务逻辑层
│   ├── RestaurantService.java
│   ├── ReservationService.java       # 核心业务逻辑
│   ├── CustomerService.java
│   ├── ReviewService.java
│   └── AuthService.java              # JWT 认证服务
│
├── repository/              # 数据访问层 (Spring Data JPA)
│   ├── RestaurantRepository.java
│   ├── ReservationRepository.java    # 包含冲突检测查询
│   ├── CustomerRepository.java
│   ├── TableRepository.java
│   └── ReviewRepository.java
│
├── model/                   # 实体类 (JPA Entities)
│   ├── Restaurant.java              # 餐厅实体
│   ├── RestaurantTable.java         # 桌位实体
│   ├── Reservation.java             # 预订实体
│   ├── Customer.java                # 客户实体
│   ├── Review.java                  # 评价实体
│   ├── ReservationStatus.java       # 预订状态枚举
│   └── UserRole.java                # 用户角色枚举
│
├── dto/                      # 数据传输对象
│   ├── request/             # 请求 DTO
│   │   ├── CreateReservationRequest.java
│   │   ├── CreateCustomerRequest.java
│   │   ├── CreateReviewRequest.java
│   │   ├── LoginRequest.java
│   │   └── RegisterRequest.java
│   └── response/            # 响应 DTO
│       ├── RestaurantResponse.java
│       ├── ReservationResponse.java
│       ├── CustomerResponse.java
│       ├── ReviewResponse.java
│       └── AuthResponse.java
│
├── exception/                # 自定义异常
│   ├── BusinessException.java        # 业务异常
│   ├── ResourceNotFoundException.java # 资源未找到
│   ├── DuplicateResourceException.java # 重复资源
│   ├── ForbiddenException.java      # 权限不足
│   └── GlobalExceptionHandler.java # 全局异常处理
│
└── config/                   # 配置类
    ├── SecurityConfig.java           # Spring Security 配置
    ├── JwtAuthenticationFilter.java # JWT 认证过滤器
    ├── JwtProperties.java           # JWT 配置属性
    ├── ReservationProperties.java   # 预订配置 (时长等)
    ├── OpenApiConfig.java           # Swagger 配置
    └── DataInitializer.java         # 测试数据初始化
```

#### 2.2.3 资源文件 (`src/main/resources/`)
```
resources/
├── application.properties           # 主配置文件
├── application-local.properties     # 本地开发配置 (H2)
├── application-postgres.properties # PostgreSQL 配置
├── application-test.properties      # 测试配置
└── db/migration/                    # Flyway 数据库迁移脚本
    ├── V1__init_schema.sql         # 初始化数据库表结构
    └── V2__add_customer_auth_fields.sql  # 添加认证字段
```

#### 2.2.4 测试代码 (`src/test/java/`)
```
test/java/com/restaurant/reservationapi/
├── ReservationApiApplicationTests.java  # 应用启动测试
└── service/
    └── ReservationServiceTest.java     # 服务层单元测试
```

---

### 2.3 前端项目结构 (`frontend/`)

#### 2.3.1 项目配置
```
frontend/
├── package.json              # NPM 依赖配置
├── vite.config.js            # Vite 构建配置
└── index.html                # HTML 入口文件
```

#### 2.3.2 源代码结构 (`src/`)
```
src/
├── main.js                   # Vue 应用入口
├── App.vue                   # 根组件
├── theme.css                 # 全局样式
│
├── router/                   # 路由配置
│   └── index.js             # Vue Router 路由定义
│
├── services/                 # API 服务层
│   └── api.js               # Axios API 客户端
│       ├── 基础 URL 配置
│       ├── JWT Token 拦截器
│       └── API 方法封装
│
├── pages/                    # 页面组件
│   ├── HomePage.vue         # 首页 (餐厅列表)
│   ├── LoginPage.vue        # 登录页
│   ├── MyReservationsPage.vue  # 我的预订
│   └── AnalyticsPage.vue    # 数据分析页
│
└── components/              # 可复用组件
    ├── RestaurantList.vue   # 餐厅列表组件
    └── ReservationForm.vue  # 预订表单组件
```

#### 2.3.3 构建输出 (`dist/`)
```
dist/                         # 生产环境构建输出
├── index.html
└── assets/
    ├── index-*.js           # 主应用代码
    ├── index-*.css          # 样式文件
    ├── vue-vendor-*.js      # Vue 核心库
    └── element-plus-*.js    # Element Plus UI 库
```

---

### 2.4 Nginx 配置 (`nginx/`)

```
nginx/
├── nginx.conf                # Nginx 主配置文件
└── conf.d/
    └── restaurant.conf       # 站点配置
        ├── 前端静态文件服务
        ├── /api 代理到后端
        ├── /swagger-ui.html 代理
        └── /metabase/ 代理到数据分析服务
```

---

### 2.5 Docker 配置

#### 2.5.1 Docker Compose 文件
```
docker-compose.prod.yml       # 生产环境服务编排
├── postgres                  # PostgreSQL 数据库
├── backend                   # Spring Boot 后端
├── nginx                     # Nginx 反向代理
└── metabase                  # 数据分析平台

docker-compose.analytics.yml  # 数据分析服务
└── metabase                  # Metabase 实例
```

---

### 2.6 文档和资源文件

```
根目录/
├── README.md                 # 项目主文档
│   ├── 项目描述
│   ├── API 端点文档
│   ├── 业务规则说明
│   ├── 技术栈介绍
│   └── 设计决策
│
├── subject.md               # 项目需求文档
│   └── 课程作业要求
│
├── DEPLOYMENT.md            # 部署文档
│   └── 生产环境部署指南
│
├── api-tests.http           # API 测试用例
│   ├── 成功场景测试
│   └── 错误场景测试
│
├── backup.sql              # 数据库备份文件
│
└── ressources/              # 项目资源
    ├── entity-relationship-design.md  # 数据库设计
    ├── start.md             # 开始指南
    ├── hints.md             # 提示文档
    └── grade.md             # 评分标准
```

---

## 三、核心功能模块详解 (5分钟)

### 3.1 餐厅管理模块
- **实体**: `Restaurant`, `RestaurantTable`
- **控制器**: `RestaurantController`
- **功能**: 餐厅列表、详情查询、桌位查询、可用性检查

### 3.2 预订管理模块
- **实体**: `Reservation`
- **控制器**: `ReservationController`
- **核心业务逻辑**: 
  - 冲突检测（防止重复预订）
  - 容量验证
  - 营业时间验证
  - 状态流转管理

### 3.3 客户管理模块
- **实体**: `Customer`
- **控制器**: `CustomerController`
- **功能**: 客户注册、个人信息查询、预订历史

### 3.4 认证授权模块
- **JWT Token** 生成和验证
- **Spring Security** 配置
- **角色管理**: CUSTOMER, ADMIN

### 3.5 评价系统模块
- **实体**: `Review`
- **控制器**: `ReviewController`
- **业务规则**: 仅已完成预订可评价

---

## 四、技术亮点 (3分钟)

### 4.1 架构设计
- **分层架构**: Controller → Service → Repository
- **DTO 模式**: 实体不直接暴露给 API
- **全局异常处理**: `@RestControllerAdvice`
- **配置外部化**: 多环境配置支持

### 4.2 数据库设计
- **Flyway 数据库迁移**: 版本化管理数据库结构
- **JPA 关系映射**: One-to-Many, Many-to-One
- **索引优化**: 关键查询字段建立索引

### 4.3 业务规则实现
- **冲突检测算法**: 时间范围重叠检测
- **状态机模式**: 预订状态流转
- **验证链**: 多层验证（容量、时间、冲突）

### 4.4 前端架构
- **组件化设计**: 可复用 Vue 组件
- **路由管理**: Vue Router
- **API 封装**: 统一的 API 调用接口
- **响应式设计**: 支持移动端和桌面端

---

## 五、部署架构 (2分钟)

### 5.1 容器化部署
- **Docker Compose** 编排多个服务
- **网络隔离**: 服务间通过 Docker 网络通信
- **数据持久化**: PostgreSQL 数据卷

### 5.2 反向代理
- **Nginx** 作为前端服务器和 API 网关
- **静态文件服务**: 前端构建产物
- **API 代理**: `/api` 路径代理到后端
- **负载均衡**: 可扩展为多实例

### 5.3 数据分析
- **Metabase** 集成: 数据可视化
- **独立服务**: 不影响主应用性能

---

## 六、项目亮点总结 (1分钟)

### 6.1 功能完整性
- ✅ 完整的 CRUD 操作
- ✅ 业务规则严格实施
- ✅ 用户认证和授权
- ✅ 评价系统

### 6.2 代码质量
- ✅ Clean Code 原则
- ✅ 单元测试覆盖
- ✅ API 文档完整
- ✅ 异常处理完善

### 6.3 工程实践
- ✅ 数据库迁移管理
- ✅ 多环境配置
- ✅ Docker 容器化
- ✅ 生产级部署

---

## 七、演示环节 (3分钟)

### 7.1 功能演示
1. **用户登录/注册**
2. **浏览餐厅列表**
3. **查看餐厅详情和桌位**
4. **创建预订**
5. **查看我的预订**
6. **取消预订**
7. **查看数据分析**

### 7.2 技术演示
1. **Swagger API 文档**
2. **数据库结构**
3. **代码结构浏览**

---

## 八、Q&A 准备

### 8.1 可能的问题
- **Q: 如何处理并发预订？**
  - A: 数据库事务隔离 + 应用层冲突检测

- **Q: 为什么选择 Flyway？**
  - A: 版本化管理、团队协作、生产环境安全

- **Q: 前端如何与后端通信？**
  - A: RESTful API + JWT Token 认证

- **Q: 如何保证数据一致性？**
  - A: 数据库约束 + 业务逻辑验证 + 事务管理

---

## 演讲时间分配

| 部分 | 时间 | 内容 |
|------|------|------|
| 一、项目概述 | 2分钟 | 项目介绍、技术栈 |
| 二、目录结构 | 5分钟 | 详细文件结构说明 |
| 三、核心功能 | 5分钟 | 各模块功能详解 |
| 四、技术亮点 | 3分钟 | 架构和设计亮点 |
| 五、部署架构 | 2分钟 | Docker 部署说明 |
| 六、亮点总结 | 1分钟 | 项目优势 |
| 七、演示 | 3分钟 | 功能演示 |
| 八、Q&A | 预留 | 回答问题 |
| **总计** | **约 21分钟** | |

---

## 演讲技巧提示

1. **开场**: 清晰介绍自己和项目
2. **目录结构**: 使用树状图或幻灯片展示
3. **代码展示**: 重点展示核心业务逻辑
4. **演示**: 提前准备好测试数据
5. **结尾**: 总结项目亮点和学习收获

---

**祝演讲顺利！** 🎉

