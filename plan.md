# 餐厅预订系统实现计划（极度细化版）

## 0. 目标与基准
- 必选功能：餐厅、餐桌、顾客、预订管理；可用性查询；业务规则（防双订、容量、营业时间、禁止过去时间、取消规则）。
- Clean Code：分层、DTO、方法 < 25 行（少量复杂可至 35）、无魔法数字、命名规范、全局异常、统一错误响应。
- 注释若必须写，用英文，解释“为什么”；能不用注释则用清晰命名。
- 命名：类 PascalCase，方法/变量 camelCase，常量 UPPER_SNAKE_CASE，包小写。
- 技术栈：Java 21，Spring Boot 3.x，Spring Web，Spring Data JPA，H2，Validation，(Lombok 可选)，SLF4J，JUnit5+Mockito（Bonus 单测），Spring Security+JWT（Bonus 认证）。
- 交付物：代码、api-tests.http、README（含设计说明）、至少 5+ 服务层单测（做 Bonus1 时），JWT/Review 有则文档说明。
- Git：学号分支，不在 main 开发；提交信息英文、语义清晰；提交 10+；.gitignore；按时提交。

## 1. 项目初始化
1. Spring Initializr：group `com.restaurant`，artifact `reservation-api`，Java 21。
2. 依赖：
   - 必选：spring-boot-starter-web、spring-boot-starter-data-jpa、spring-boot-starter-validation、h2、spring-boot-starter-test。
   - 可选：lombok。
   - Bonus JWT：spring-boot-starter-security + jjwt 或 nimbus-jose-jwt（二选一）。
3. .gitignore：target/、.idea/、*.iml、*.log、.vscode/、build/、out/、.DS_Store。
4. application.properties（可直接用）：
   ```
   # H2
   spring.datasource.url=jdbc:h2:mem:restaurantdb
   spring.datasource.driverClassName=org.h2.Driver
   spring.datasource.username=
   spring.datasource.password=
   spring.jpa.hibernate.ddl-auto=create-drop
   spring.jpa.show-sql=true
   spring.h2.console.enabled=true
   spring.h2.console.path=/h2-console

   # Jackson
   spring.jackson.date-format=yyyy-MM-dd HH:mm:ss
   spring.jackson.time-zone=Asia/Shanghai
   ```

## 2. 包结构规划
```
com.restaurant.reservation
├── controller
├── service
├── repository
├── model (entity + enum)
├── dto
│   ├── request
│   └── response
├── exception
├── config (security 等)
├── security (JWT 相关)
├── review (可单独分包，或与其他层保持结构对应)
└── mapper (手写映射工具)
```

## 3. 领域模型
- Enum `ReservationStatus`：PENDING, CONFIRMED, CANCELLED, COMPLETED。
- Restaurant：id, name, address, phone, openTime(LocalTime), closeTime(LocalTime), tables(List<RestaurantTable>)。约束：name/address/phone 非空；openTime < closeTime。
- RestaurantTable：id, tableNumber(String/Int), capacity(int), restaurant, reservations。约束：capacity>=1，tableNumber 非空。
- Customer：id, name, email, phone(optional), reservations。约束：name 非空，email @Email 非空。
- Reservation：id, reservationDate(LocalDate), startTime(LocalTime)（或 startDateTime 拆成 date+time），partySize, status, customer, restaurantTable, createdAt；约束：partySize>=1，reservationDate/startTime/status 非空；默认时长 SLOT_DURATION 2h。
- Review（Bonus）：id, rating(1-5), comment, createdAt, reservation, customer, restaurant；约束：rating 1-5，必须关联已 COMPLETED 预约且顾客匹配。

## 4. Repository
- JpaRepository：RestaurantRepository、RestaurantTableRepository、CustomerRepository、ReservationRepository、ReviewRepository。
- ReservationRepository 自定义：`findByRestaurantTableIdAndReservationDate(Long tableId, LocalDate date)`；可在 Service 判重叠，或写 JPQL/Specification。
- ReviewRepository：`findByRestaurantId`、`findByCustomerId`。

## 5. DTO
- Request：CreateRestaurantRequest、CreateTableRequest、CreateCustomerRequest、CreateReservationRequest、CreateReviewRequest（Bonus）、AuthRegisterRequest/AuthLoginRequest（Bonus）。
- Response：RestaurantResponse、TableResponse、CustomerResponse、ReservationResponse、AvailabilitySlotResponse（可用桌或带 available 标记）、ReviewResponse（Bonus）、AuthTokenResponse（Bonus）。
- 校验：@NotBlank/@NotNull/@Email/@Min 等；时间字段可 @Pattern 或自定义反序列化。

## 6. Mapper（手写）
- 静态工具类或 @Component：Entity -> Response，Request -> Entity/领域对象（或在 Service 组装）。
- 方法保持短小（<25 行），命名清晰（toResponse/fromRequest 等）。

## 7. Service 业务规则
- RestaurantService：列表/详情（含 tables）；可用性查询：校验营业时间，过滤冲突预约后返回可用桌。
- CustomerService：创建顾客，查顾客，查顾客预订历史（倒序）。
- ReservationService：
  1) create：查 customer/table（404）；partySize<=capacity（400）；营业时间校验；不早于当前时间；查该桌该日 active(PENDING/CONFIRMED) 预约，重叠则 409；保存（默认 CONFIRMED 或 PENDING）。
  2) get：404。
  3) cancel：仅 PENDING/CONFIRMED 可取消，否则 409；改 CANCELLED。
  4) complete（可选）：仅 CONFIRMED -> COMPLETED。
- ReviewService（Bonus）：createReview（预约必须 COMPLETED 且顾客匹配，rating 合法），listByRestaurant，listByCustomer。
- AuthService（Bonus JWT）：register（BCrypt 加密密码，发 JWT），login（验证密码，发 JWT）；可设角色 USER/ADMIN，保护写接口。
- 工具 isOverlapping(startA, startB, duration)：`!(endB <= startA || endA <= startB)`。

## 8. Controller（REST）
- RestaurantController `/api/restaurants`：GET `/`，GET `/{id}`，GET `/{id}/availability?date=YYYY-MM-DD&time=HH:mm`。
- ReservationController `/api/reservations`：POST `/` (201)，GET `/{id}`，POST `/{id}/cancel`。
- CustomerController `/api/customers`：POST `/`，GET `/{id}`，GET `/{id}/reservations`。
- ReviewController `/api/reviews`（Bonus）：POST `/`（需认证），GET `/restaurant/{id}`，GET `/customer/{id}`。
- AuthController `/api/auth`（Bonus）：POST `/register`，POST `/login`。
- 仅处理 DTO + @Valid；写操作可用 JWT 保护；方法 <25 行。

## 9. 异常与全局处理
- 自定义：ResourceNotFoundException(404)、BusinessConflictException(409)、BadRequestException(400) 等。
- ErrorResponse：timestamp, status, error, message, path。
- GlobalExceptionHandler：映射自定义异常；MethodArgumentNotValidException -> 字段错误信息（400）；兜底 500。
- 状态码：200/201 成功，204 删除，400 验证，404 未找到，409 冲突。

## 10. 常量与配置
- ReservationConstants：SLOT_DURATION_MINUTES=120；ACTIVE_STATUSES={PENDING, CONFIRMED}。
- 业务/校验数字集中常量化，杜绝魔法数字。
- JWT（Bonus）：SECRET、EXPIRATION_MINUTES、TOKEN_PREFIX、HEADER_NAME、AUTHORITIES_CLAIM；PasswordEncoder(BCrypt)；SecurityFilterChain 放行注册/登录/公共 GET，保护写接口。

## 11. 数据初始化（可选）
- data.sql 或 CommandLineRunner：示例餐厅/桌/顾客/预约；如做 JWT/Review，可预置用户。

## 12. api-tests.http
- `@baseUrl = http://localhost:8080`。
- 覆盖至少 10+ 请求：
  1) 创建顾客。
  2) 创建餐厅+桌（如有接口，否则依赖初始化）。
  3) 查餐厅列表。
  4) 查可用性（成功）。
  5) 创建预约成功。
  6) 同桌同时间 -> 409。
  7) 超容量 -> 400。
  8) 过去时间 -> 400。
  9) 营业时间外 -> 400。
  10) 取消预约成功。
  11) 已取消/完成再取消 -> 409。
  12) Bonus JWT：注册、登录取 token，携带 token 创建预约/评价。
  13) Bonus Review：创建评价，查餐厅/顾客评价。

## 13. 单元测试计划（Bonus）
- JUnit5 + Mockito。
- ReservationServiceTest：成功创建；冲突 409；超容量 400；过去时间 400（可封装 Clock）；非法取消 409。
- RestaurantServiceTest：可用性过滤正确。
- ReviewServiceTest：未完成预约拒绝；rating 越界异常；成功创建评价。
- AuthServiceTest：注册返回 token；错误密码异常；登录成功生成 token（可 mock JwtProvider）。

## 14. 日志
- Service 关键路径 log.info/log.warn：创建预约、冲突、取消、评价创建、认证失败等。
- 不记录敏感数据（密码、token）。

## 15. README
- 运行指南（mvn spring-boot:run）、API 列表。
- 数据模型、可用性算法、状态流转。
- 测试说明：api-tests.http；单测 `mvn test`。
- 如有 JWT/Review，写清认证流程、保护端点、示例请求。

## 16. 开发顺序（里程碑）
1) Git 分支与初始化：学号分支，.gitignore 生效；生成骨架能运行；提交。
2) 基础配置：application.properties 写完；如用 Lombok，编译通过；提交。
3) 领域与持久层：枚举 + 实体（含 Review）；Repository；提交。
4) DTO 与 Mapper：Request/Response DTO（含 Auth/Review）；映射方法；提交。
5) 异常与全局处理：自定义异常、ErrorResponse、GlobalExceptionHandler；提交。
6) Service 核心：Restaurant/Customer/Reservation 业务规则（含冲突判定、营业时间、容量、过去时间、取消规则）；常量类；提交。
7) Controller：核心 API 上线，@Valid；本地手测；提交。
8) 数据初始化（可选）：样例数据；提交。
9) api-tests.http：编写并手跑；提交。
10) 单元测试（Bonus）：JUnit5+Mockito 通过；提交。
11) JWT（Bonus）：Security 配置、Auth 流程、保护写接口，补 http 测试；提交。
12) Review 系统（Bonus）：业务与接口，补 http 测试；提交。
13) README：完善说明；提交。
14) 最终自查与验收：跑应用/测试，按自检和评分细则核对；必要补提交。

## 17. 自检清单（结合 grade.md 评分点）
- 功能/业务规则：
  - [ ] 餐厅/预订/顾客接口工作；可用性查询正确。
  - [ ] 防双订、容量校验、营业时间校验、禁止过去时间、取消只限 PENDING/CONFIRMED。
  - [ ] REST 语义和状态码正确，JSON 返回一致。
- Clean Code：
  - [ ] 命名遵循规范；无魔法数字；无重复代码；方法 <25 行（必要时 <=35）。
  - [ ] 单一职责；封装到位；DTO 使用，不暴露实体；注释若有为英文。
- 架构设计：
  - [ ] 控制器/服务/仓库分层清晰；实体关系正确；枚举/约束合理。
  - [ ] 自定义异常 + GlobalExceptionHandler，错误消息清晰，无栈信息泄露。
- Git：
  - [ ] 学号分支；提交 ≥10；提交消息英文且清晰；未在 main 工作；.gitignore 存在。
- 验证与测试：
  - [ ] 所有输入验证到位，Bean Validation 生效。
  - [ ] api-tests.http 覆盖 Happy/错误/业务规则（至少 10 个场景）。
  - [ ] 单测（如做 Bonus）：服务层 5+ 有意义测试，成功/错误兼顾，全通过。
- Bonus：
  - [ ] JWT 认证：注册/登录、保护写接口、角色控制（如有）。
  - [ ] Review 系统：仅已完成预约可评，rating 1-5。
  - [ ] 其他高级功能（如 Swagger）如有说明。
- 警戒扣分点：
  - [ ] 方法超长，魔法数字，注释非英文，暴露实体，HTTP 状态码不符，api-tests.http 覆盖不足，未遵守 Git 规范。
