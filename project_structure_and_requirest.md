com.leo.restaurant_reservation_api
├── controller      
├── service        
├── repository     
├── model
│   ├── entity      
│   └── dto       
├── exception       
├── config         
└── util




---

## 💻 餐厅预订系统 - 详细项目要求清单

### I. 项目设置与版本控制 (Git Workflow & Setup)

1.  **截止日期：** 12 月 7 日星期日 11:42 PM。
2.  **Gitee 邀请：** 必须在收到邀请后 **48 小时内** 接受。
3.  **分支命名：** 必须使用您的 **学号** 作为分支名称，不允许前缀或后缀。
4.  **技术栈：** 必须使用 **Spring Boot 3.x**、**Java 21**、**Spring Data JPA**、**H2 Database** 和 **Spring Validation**。
5.  **提交频率：** 推荐至少 **10 次** 有意义的提交，以确保获得 Git 评分的全部分数。
6.  **提交质量：**
    * 所有提交信息必须使用**英文**。
    * 信息必须清晰、具有描述性，并且提交应展示逻辑上的渐进式开发。
7.  **代码库操作：** 严禁在 `main` 分支上工作。

### II. 功能需求 (Functional Requirements)

1.  **餐厅管理：** 查看所有餐厅、查看餐厅详情（包括餐桌）、检查特定日期的餐厅可用性。
2.  **预订管理：** 创建新预订、查看预订详情、取消预订、查看客户的预订历史记录。
3.  **客户管理：** 注册新客户、查看客户资料。

### III. 业务规则（必须强制执行）(Business Rules)

1.  **禁止重复预订：** 同一餐桌在同一时间段内不能被预订两次。
2.  **容量检查：** 就餐人数不得超过餐桌的最大容量。
3.  **营业时间：** 预订必须在餐厅的营业时间内。
4.  **禁止过去预订：** 不能预订过去的时间或日期。
5.  **取消规则：** 只能取消状态为 **PENDING (待定)** 或 **CONFIRMED (已确认)** 的预订。

### IV. 架构与 Clean Code 规范 (Architecture & Clean Code)

1.  **分层架构：** 必须遵循 **Controller → Service → Repository** 的清晰分层，业务逻辑必须位于 Service 层。
2.  **DTO 模式：** 必须使用 DTO (Data Transfer Object) 模式，**禁止** 直接在 API 中暴露 JPA 实体。
3.  **方法长度：** 大多数方法应 $\le **25$ 行**。复杂逻辑最多容忍到 35 行。
4.  **命名规范：**
    * 类名：`PascalCase` (如 `ReservationService`)。
    * 方法/变量名：`camelCase` (如 `findByRestaurantId`)。
    * 常量名：`UPPER_SNAKE_CASE` (如 `MAX_GUESTS_PER_TABLE`)。
    * 名称必须有意义且具有描述性。
5.  **代码质量：** 遵循 **DRY** (无代码重复)、**使用常量** 代替魔法数字、遵循单一职责原则 (Single Responsibility)。
6.  **封装性：** 所有字段必须是 `private`。

### V. 验证与错误处理 (Validation & Error Handling)

1.  **输入验证：** 必须使用 Spring Validation 对 **所有输入** 进行验证 (`@NotNull`, `@Min`, `@Email` 等)。
2.  **自定义异常：** 必须为业务逻辑错误创建 **自定义异常**。
3.  **全局处理：** 必须实现 **GlobalExceptionHandler** (`@RestControllerAdvice`)。
4.  **HTTP 状态码：** 必须正确使用 HTTP 状态码：
    * **200 OK** (成功)。
    * **201 Created** (资源创建成功)。
    * **400 Bad Request** (验证失败、无效输入)。
    * **404 Not Found** (资源不存在)。
    * **409 Conflict** (业务规则冲突，如重复预订)。
    * **500 Internal Server Error** (服务器错误)。

### VI. 文档与测试 (Documentation & Testing)

1.  **`README.md` 文件：** 必须包含以下内容：
    * 作者信息（姓名、学号）。
    * 项目描述。
    * 运行方法。
    * API 端点列表。
    * **设计决策**（解释实体结构、可用性检查机制、状态流等）。
    * 遇到的挑战与解决方案。
2.  **API 测试文件：** 必须创建 `api-tests.http` 文件，展示以下场景：
    * **成功路径 (Happy Path)** 场景（创建、查看、取消）。
    * **错误场景**（尝试重复预订、预订过去时间、超出容量、验证失败）。
3.  **测试数量：** `api-tests.http` 中应至少包含 **10 个** 测试用例。

### VII. 可选加分项 (Bonus Features)

1.  **单元测试 (JUnit 5)：** 为 Service 层编写至少 5 个有意义的测试，使用 Mockito 模拟 Repository，覆盖成功和错误案例。
2.  **JWT 身份验证：** 实现用户注册、登录，并保护 API 端点。
3.  **评论系统：** 允许已完成预订的客户留下评论和评分。
4.  **高级功能：** 例如智能时间段建议、自动餐桌分配、Swagger/OpenAPI 文档。

---

请使用这份清单作为您的开发指南。