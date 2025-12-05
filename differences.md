# 与 `ressources/01_JWT_lesson.md`、`ressources/02_JWT_lesson.md` 的差异（含文件/行号）

- 角色/授权：仅做认证未做角色授权；`SecurityConfig.java:26-36` 只放行 `/api/auth/**`、`/h2-console/**` 并要求其余认证，没有基于角色的控制；`AuthController.java:41-55` 始终写死 `Role.USER`。
- 刷新/注销：项目未实现 Refresh Token、注销、黑名单等端点/存储（全项目缺失）。
- 秘钥管理：`application.properties:20-22` 直接配置 Base64 JWT secret/过期时间，未用环境变量或轮换策略。
- 错误处理：`JwtAuthenticationFilter.java:48-53` 和 `GlobalExceptionHandler.java:39-48` 部分异常直接 401/500，未细分 JWT/业务错误体。
- 响应一致性：`AuthController.java:41-56` 注册返回裸字符串，未使用统一响应 DTO。
- 安全加固：`SecurityConfig.java:26-36` 未配置 CORS/安全响应头/角色链，且开放 `/h2-console` 未限 dev。
- 审计日志：认证/业务均无日志记录（如 `ReservationService.java:23-133`、`AuthController.java:41-67` 全文件无 Logger）。

## 补齐建议

- 引入角色模型与方法/路径级授权。
- 增加 Refresh/注销/黑名单流程。
- 将 JWT 密钥改为环境变量，设计轮换策略。
- 统一错误响应格式，区分 401/403/业务错误。
- 统一登录/注册/业务响应 DTO。
- 配置 CORS、安全头，限制 H2 控制台为开发环境。
- 为认证和关键业务添加审计日志。

# 与 `ressources/clean_code.md` 的差异（含文件/行号）

- 方法长度：`ReservationService.java:43-112` 包含多项校验与映射，可再拆分以降低单个方法长度。
- 日志缺失：`ReservationService.java:23-133`、`AuthController.java:41-67`、`RestaurantController.java:25-39` 等无 Logger。
- 异常模型：`ReservationService.java:43-112` 直接抛 `ResponseStatusException`，未用领域异常集中处理。
- DTO 一致性：`AuthController.java:41-56` 注册返回字符串，未用统一响应 DTO。
- 硬编码/常量：`ReservationService.java:66-112` 等处的文案、状态列表硬编码，可提取常量/枚举说明。

# 与 `ressources/Database_Integration_Validation.md` 的差异（含文件/行号）

- 配置/profile：`application.properties:5-15` 默认暴露 H2 console，未用 profile 隔离/限制。
- 校验/DTO：`AuthController.java:41-67` 的响应未统一 DTO；`ReservationService.java:43-112` 仍用 `ResponseStatusException`。
- 业务校验集中度：唯一性检查仅在 `AuthController.java:43-47`，其他资源的重复/冲突校验缺失。
- 日志/审计：服务与控制器无日志记录（参考 `ReservationService.java:23-133`）。
- 持久化/迁移：`application.properties:9` 使用 `create-drop` 内存库，无持久化或迁移方案说明。

# 与 `ressources/hints.md` 的差异（含文件/行号）

- 测试覆盖：缺少重复预订、容量、时间校验等服务层测试（当前 `src/test/java` 未覆盖这些业务规则）。
- 状态机/设计显性化：代码/文档未描述预订状态流与实体关系（`ReservationStatus` 仅枚举，未有说明）。
- 日志：关键业务无日志（如 `ReservationService.java:23-133`、`AuthController.java:41-67`）。
- 查询/历史端点：`ReservationController.java:25-39` 仅创建/查询/取消，缺少历史/过滤列表接口。
- 异常统一：`ReservationService.java:43-112` 使用 `ResponseStatusException`，错误体/日志未统一。

# 与 `ressources/Inheritance_&_Polymorphism.md` 的差异（含文件/行号）

- 接口/抽象缺失：服务层直接注入具体类（如 `ReservationService.java:23`），无接口抽象或多实现演示。
- 基类/审计：实体未使用公共基类/审计抽象（项目中无相关基类）。
- 多态示例：代码与测试未演示覆盖/重写/多态调用。

# 与 `ressources/J03_Primitive Types.md` 的差异（含文件/行号）

- 原始类型/装箱示例：项目未包含相关示例或测试（全项目缺失）。
- 数值边界/精度：未覆盖 `int/long` 边界或 `float/double` 精度问题（全项目缺失）。
- 类型选择说明：未对金额/容量类字段提供 `BigDecimal` 等类型选择说明（全项目缺失）。

# 与 `ressources/JAVA_OOP.md` 的差异（含文件/行号）

- 面向接口/抽象：服务和控制器未定义接口，直接使用具体类（如 `ReservationService.java:23`）。
- 封装：实体/DTO 广泛暴露 setter，未体现不可变/Builder 等封装实践（项目普遍如此）。
- 设计原则：代码和文档未显式体现 SOLID 等原则应用。
- 多态/继承实践：项目未通过继承/多态共享行为。

# 与 `ressources/RESTFUL_API_LESSON.md` 的差异（含文件/行号）

- REST 细化：`ReservationController.java:25-39` 等端点无分页/过滤/HATEOAS。
- 响应格式：`AuthController.java:41-56` 注册返回字符串；错误体在 `GlobalExceptionHandler.java:14-54` 与业务处不完全统一。
- 401/403 区分：`SecurityConfig.java:26-36` 仅认证，无基于角色的授权细分；`GlobalExceptionHandler.java:39-48` 对异常统一 500。
- 文档：README 未提供系统化 API 契约/OpenAPI，`api-tests.http` 仅手工脚本。

# 与 `ressources/Setup_API.md` 的差异（含文件/行号）

- 环境变量/配置：`application.properties:20-22` 内嵌 JWT secret，README 未指导使用环境变量/profile。
- 插件/脚手架：项目未配置额外的校验插件或自动化脚手架（全项目缺失）。
- 示例请求/响应：README 未系统列出 cURL/示例响应；`api-tests.http` 有脚本但未生成 OpenAPI。