# 餐厅预订系统 API

## 项目概述

这是一个基于 Spring Boot 的餐厅预订系统 REST API，支持餐厅管理、预订管理、客户管理和评价系统。系统实现了完整的业务规则验证、JWT 认证授权、以及 Swagger API 文档。

## 技术栈

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Data JPA** - 数据持久化
- **H2 Database** - 内存数据库（开发环境）
- **Spring Security** - 安全框架
- **JWT** - JSON Web Token 认证
- **Swagger/OpenAPI** - API 文档
- **JUnit 5 + Mockito** - 单元测试

## 功能特性

### 核心功能

1. **餐厅管理**
   - 查看所有餐厅
   - 查看餐厅详情（包括桌子信息）
   - 检查餐厅可用性（智能时间槽建议）

2. **预订管理**
   - 创建预订（自动分配可用桌子）
   - 查看预订详情
   - 取消预订
   - 查看客户预订历史

3. **客户管理**
   - 注册新客户
   - 查看客户资料

### 业务规则

系统严格实施以下业务规则：

1. **防止重复预订** - 同一桌子在同一时间不能重复预订
2. **容量检查** - 预订人数不能超过桌子容量
3. **营业时间验证** - 预订时间必须在餐厅营业时间内
4. **时间验证** - 不能预订过去的时间
5. **取消规则** - 只能取消 PENDING 或 CONFIRMED 状态的预订

### 加分功能

1. **JWT 认证授权** ✅
   - 用户注册和登录
   - 基于角色的访问控制（USER/ADMIN）
   - 受保护的端点

2. **评价系统** ✅
   - 客户可以对餐厅进行评价（1-5星）
   - 只有完成过预订的客户才能评价
   - 查看餐厅所有评价

3. **高级功能** ✅
   - 智能时间槽建议（2小时时间段）
   - 自动桌子分配（根据人数和可用性）
   - Swagger/OpenAPI 完整文档

4. **单元测试** ✅
   - 5+ 个有意义的单元测试
   - 覆盖成功和错误场景
   - 使用 Mockito 模拟依赖

## 项目结构

```
src/main/java/com/restaurant/reservation_api/
├── config/              # 配置类（Security, OpenAPI）
├── controller/         # REST 控制器
├── dto/                # 数据传输对象
├── entity/             # JPA 实体类
├── exception/          # 自定义异常和全局异常处理
├── filter/             # JWT 认证过滤器
├── repository/         # 数据访问层
└── service/            # 业务逻辑层
```

## API 端点

### 认证端点（公开）

- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录

### 餐厅端点（公开）

- `GET /api/restaurants` - 获取所有餐厅
- `GET /api/restaurants/{id}` - 获取餐厅详情
- `GET /api/restaurants/{id}/availability?date={date}` - 检查可用性

### 客户端点

- `POST /api/customers` - 注册新客户
- `GET /api/customers/{id}` - 获取客户资料

### 预订端点（需要认证）

- `POST /api/reservations` - 创建预订
- `GET /api/reservations/{id}` - 获取预订详情
- `PUT /api/reservations/{id}/cancel` - 取消预订
- `GET /api/reservations/customer/{customerId}` - 获取客户预订历史

### 评价端点

- `POST /api/reviews/customer/{customerId}` - 创建评价（需要认证）
- `GET /api/reviews/restaurant/{restaurantId}` - 获取餐厅评价

## 运行项目

### 前置要求

- Java 21+
- Maven 3.6+

### 启动步骤

1. 克隆项目
```bash
git clone <repository-url>
cd reservation-api/reservation-api
```

2. 编译项目
```bash
mvn clean install
```

3. 运行应用
```bash
mvn spring-boot:run
```

4. 访问应用
   - API 基础 URL: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - H2 Console: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:reservationdb`
     - Username: `sa`
     - Password: (空)

## 测试

### 使用 REST Client 测试

项目包含 `api-tests.http` 文件，可以在 VSCode 中使用 REST Client 扩展运行。

### 运行单元测试

```bash
mvn test
```

### 测试覆盖的场景

1. **成功场景**
   - 创建预订
   - 查看餐厅可用性
   - 取消预订
   - 创建评价

2. **错误场景**
   - 重复预订
   - 预订过去时间
   - 超出营业时间
   - 超出桌子容量
   - 无效输入验证

## 设计决策

### 数据模型

- **Restaurant** - 餐厅实体，包含营业时间
- **RestaurantTable** - 桌子实体，属于餐厅，有容量限制
- **Customer** - 客户实体
- **Reservation** - 预订实体，关联客户和桌子
- **Review** - 评价实体，关联客户和餐厅
- **User** - 用户实体，用于认证

### 预订状态

- `PENDING` - 待确认
- `CONFIRMED` - 已确认
- `CANCELLED` - 已取消
- `COMPLETED` - 已完成

### 时间槽设计

- 每个时间槽为 2 小时
- 系统自动计算可用时间槽
- 考虑营业时间和现有预订

### 安全设计

- JWT Token 认证
- 密码使用 BCrypt 加密
- 基于角色的访问控制
- 公开端点：餐厅查询、认证
- 受保护端点：预订、评价

## 代码质量

- ✅ 方法长度控制在 25 行以内（复杂方法最多 35 行）
- ✅ 无魔法数字，使用常量
- ✅ 遵循 DRY 原则
- ✅ 有意义的命名
- ✅ 单一职责原则
- ✅ 适当的封装
- ✅ 完整的异常处理
- ✅ 输入验证

## 开发过程

项目按照以下步骤开发：

1. ✅ 更新依赖配置
2. ✅ 创建实体类和枚举
3. ✅ 创建 Repository 层
4. ✅ 创建 DTO 类
5. ✅ 创建异常处理
6. ✅ 创建 Service 层（业务逻辑）
7. ✅ 创建 Controller 层
8. ✅ 实现 JWT 认证
9. ✅ 实现评价系统
10. ✅ 实现高级功能
11. ✅ 创建单元测试
12. ✅ 创建 API 测试文件
13. ✅ 配置和文档

## 作者

学生 ID: 2023901700

## 许可证

本项目为课程作业项目。

