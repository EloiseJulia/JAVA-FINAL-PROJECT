# 功能说明与验证指引

## 项目概览
- **技术栈**：后端 Java 21、Spring Boot 3.3.5、Spring Web、Spring Data JPA、H2 (文件持久化)、Spring Validation、Spring Security + JWT、springdoc-openapi；前端 Vue 3、Vite、Bootstrap 5、Axios、Chart.js。
- **架构分层**：DTO → Controller → Service → Repository，异常通过 `@RestControllerAdvice` 统一处理。
- **数据库**：H2 文件数据库 (`jdbc:h2:file:./data/restaurantdb`)，数据持久化，H2 控制台 `/h2-console`。

## 后端功能与代码位置
- **餐厅**：创建/列表/详情/可用座位
  - 控制器：`reservation-api/src/main/java/com/restaurant/controller/RestaurantController.java`
  - 服务：`.../service/RestaurantService.java`（校验营业时间、同日、未来时间、容量、冲突查询）
- **预订**：创建/详情/取消/确认/完成、按顾客历史
  - 控制器：`.../controller/ReservationController.java`
  - 服务：`.../service/ReservationService.java`（业务规则：未来、同日、营业时间、容量、冲突、取消/确认/完成状态流转）
- **顾客**：注册、查看资料、查看历史预订、**管理员可查看所有顾客、删除顾客**
  - 控制器：`.../controller/CustomerController.java`
  - 服务：`.../service/CustomerService.java`（创建顾客并建立账号，邮箱唯一；新增 `getAllCustomers`, `deleteCustomer`）
- **忠诚度积分**：客户完成预订时自动获得积分
  - 实体：`.../model/Customer.java`（新增 `loyaltyPoints` 字段）
  - 服务：`.../service/ReservationService.java`（`completeReservation` 时增加积分）
  - DTO：`.../dto/response/CustomerResponse.java`（包含积分）
- **报表**：管理员可查看每月预订统计图表
  - 控制器：`.../controller/ReportController.java` (新增 `/api/reports/monthly`)
  - 服务：`.../service/ReservationService.java` (新增 `getMonthlyReport`)
  - 仓库：`.../repository/ReservationRepository.java` (新增原生查询 `getMonthlyReportRaw`)
  - DTO：`.../dto/response/MonthlyReportResponse.java` (新增)
- **点评**：仅已完成预订可评，防重复
  - 控制器：`.../controller/ReviewController.java`
  - 服务：`.../service/ReviewService.java`
- **认证与角色**：JWT 登录/注册，管理员建餐厅
  - 控制器：`.../controller/AuthController.java`（`/api/auth/register`，`/api/auth/login`）
  - 服务：`.../service/AuthService.java`
  - 安全配置：`.../config/SecurityConfig.java`（JWT 过滤，`/api/restaurants` POST 需 ADMIN；新增 `GET /api/customers`, `DELETE /api/customers/**`, `/api/reports/**` 需 ADMIN）
  - 账号模型：`.../model/UserAccount.java`、`.../model/UserRole.java`
  - 启动种子管理员：`.../config/AdminInitializer.java`（账号 `admin@example.com` / `admin123`）
- **H2 TCP Server**：为了外部工具连接而启动 TCP 服务
  - 配置：`.../config/H2ServerConfig.java` (新增，启动端口 9092)
- 异常与响应：`.../exception/GlobalExceptionHandler.java`，`dto/response/ErrorResponse.java`
- DTO：请求/响应定义位于 `reservation-api/src/main/java/com/restaurant/dto`
- OpenAPI：`.../config/OpenApiConfig.java`，Swagger UI `/swagger-ui.html`

## 前端功能与代码位置
- **整体框架**：Vue 3 + Vite，使用 `vue-router` 进行路由，`axios` 调用后端 API。
- **UI 框架**：Bootstrap 5，CSS/JS 文件引入 `src/main.js`。
- **代理配置**：`reservation-frontend/vite.config.js` 配置 `/api` 代理到后端 `localhost:8080`，解决跨域问题。
- **餐厅列表页**：`src/views/RestaurantList.vue`
  - 展示所有餐厅卡片，包含名称、地址、营业时间、占位图。
  - "Book Now" 按钮导航到预订页面。
- **预订表单页**：`src/views/ReservationForm.vue`
  - 两步流程：
    1.  **Guest Details**：输入姓名、邮箱、密码，自动注册/登录（无缝获取用户 ID 和 Token）。
    2.  **Reservation Details**：选择日期、时间、人数，检查可用性，选择桌位，提交预订。
  - 时间处理：手动格式化，避免时区及跨天问题。
- **登录页**：`src/views/Login.vue`
  - 管理员或普通用户登录入口。
  - 登录时清除 `localStorage` 中旧的 token，避免认证冲突。
- **Admin Dashboard**：`src/views/AdminDashboard.vue`
  - **User Management** 标签：显示所有注册用户（ID、姓名、邮箱、电话、**忠诚度积分**），并可删除用户。
  - **Reports** 标签：通过 `vue-chartjs` 和 Chart.js 绘制柱状图，展示每个餐厅每月预订数量报告。
- **API 服务**：`src/services/api.js`，封装了所有后端 API 调用。

## 业务规则落实点
1.  同桌同时间段不可冲突：`ReservationRepository.findConflicts` + 服务层检查。
2.  人数不超容量：`ReservationService.ensureCapacity`。
3.  仅未来、同一天、营业时间内：`ReservationService` 与 `RestaurantService` 中的校验。
4.  取消仅限 PENDING/CONFIRMED：`ReservationService.cancelReservation`。
5.  完成仅限 CONFIRMED；点评仅限 COMPLETED 且一单一评：`ReservationService.completeReservation`、`ReviewService.createReview`。
6.  邮箱唯一：`CustomerService` / `UserAccountRepository`。
7.  **新增**：预订完成时（`completeReservation`）客户获得忠诚度积分。

## 启动方式（推荐使用脚本）
1)  **一键启动脚本**：在项目根目录 PowerShell 运行 `.\start_project.ps1`。
2)  **手动启动后端**：在 `reservation-api` 目录运行 `mvn spring-boot:run`。
3)  **手动启动前端**：在 `reservation-frontend` 目录运行 `npm run dev`。
默认端口：后端 8080，前端 5173。H2 Console `/h2-console`，Swagger `/swagger-ui.html`。

## 快速验证路径
1)  **前端**：访问 `http://localhost:5173`
    *   **首页**：查看餐厅列表。
    *   **Admin 登录**：点击导航栏 "Admin Login"，使用 `admin@example.com` / `admin123` 登录。
    *   **Admin Dashboard**：
        *   User Management：应看到 Admin 用户（或空的）。
        *   Reports：应看到空白图表（因为还没有预订）。
    *   **注册预订**：回到首页，点击 "Book Now"，注册一个新用户，完成预订。
    *   **确认预订**：登录 Swagger UI (`http://localhost:8080/swagger-ui.html`)，用新用户的 Token 授权，找到 `/api/reservations/{id}/confirm` 和 `/api/reservations/{id}/complete`，将预订状态改为 COMPLETED。
    *   **查看积分和报表**：再次登录 Admin Dashboard，查看新注册客户的积分是否为 10，Reports 图表是否有数据。

## 自动化与手动测试
- **自动化**：在 `reservation-api` 目录运行 `mvn test`（包含所有服务规则的单测，已全部通过）。
- **手动**：使用 `api-tests.http`（VS Code REST Client）进行详细 API 测试。

## Swagger 使用提示
- 授权：点击右上角 “Authorize”，在 `bearerAuth` 输入框填入 **纯 token 字符串**（不要带 “Bearer ”），确认保存。

## Bonus 对应关系（已实现并可验证）
- **Bonus 1: Service 层单元测试（JUnit5 + Mockito）**：已在 `mvn test` 中验证。
- **Bonus 2: JWT 鉴权**：用户注册/登录、权限、角色（ADMIN/CUSTOMER），受保护端点。
- **Bonus 3: 餐厅点评系统**：已实现。
- **Bonus 4: 进阶功能**：
  - Swagger/OpenAPI。
  - **新增**：Admin Dashboard (用户管理、报表)。
  - **新增**：忠诚度积分系统。
  - **新增**：Vue 3 SPA 前端。
