# 餐厅预约系统（期末项目）规划说明

> 本文档用于在正式编码前梳理范围与注意事项，确保所有要求与扣分项都被覆盖，避免重复沟通。

## 项目定位
- Spring Boot 3 + Java 21 构建的 **REST API**，模拟真实餐厅预约系统。
- 面向移动端/网页前端，必须提供稳定的餐厅、顾客、预约相关接口。

## 核心目标
1. **餐厅管理**：查询餐厅列表/详情、查看指定日期可用座位。
2. **预约管理**：创建、查看、取消预约，并展示顾客历史。
3. **顾客管理**：注册新顾客、查询档案。
4. **业务规则**：防止重复预订、检查容量、限制营业时间、禁止过去时间预订、控制状态流转。
5. **验证与错误处理**：Bean Validation + 全局异常，返回一致的 JSON 与正确 HTTP 状态码。

## 关键业务规则（来自 subject.md）
- 同一张桌子同一时间段只能被预约一次（double-booking）。
- 预约人数不得超过桌子容量。
- 仅允许在餐厅营业时间内预约。
- 不得预约过去的日期/时间。
- 仅 PENDING/CONFIRMED 预约可取消，状态流转需合理。

## 技术与架构要求
- Spring Boot 3.x、Spring Data JPA、H2、Spring Validation、全局异常处理。
- 严格分层：Controller（HTTP）、Service（业务）、Repository（数据）。
- 使用 DTO，禁止直接暴露实体；字段私有化，遵循 Clean Code 命名/方法长度规范。
- 自定义业务异常 + `@RestControllerAdvice` 统一错误响应。

## 交付物与评分关注点（来自 grade.md）
- **README.md**：需要说明设计与使用方式（本文即初始版本，后续可补充接口调用说明）。
- **api-tests.http**：至少 10 条请求，涵盖成功场景与各类违反规则的错误场景。
- **Git 记录**：至少 10 次有意义的英文提交，过程可回溯，避免“一次性大提交”。
- **Bonus（可选）**：服务层单测（JUnit + Mockito）、JWT 登录/鉴权、评价系统、Swagger 或其他创新功能。

## 覆盖要求速览（来自 subject.md / start.md / hints.md / grade.md）
- **API 能力**：餐厅、顾客、预约全套 CRUD，支持可用性查询；所有端点遵循 RESTful URL、HTTP 方法与状态码约定，输入输出采用 JSON 格式。
- **业务规则**：阻止重复占桌、容量/营业时间/过去时间校验、状态机（PENDING → CONFIRMED → COMPLETED / CANCELLED，只有 PENDING/CONFIRMED 可取消），以及任何额外的自定义规则。
- **Clean Code**：方法 ≤25 行（特殊 ≤35 行），类/方法/变量命名符合约定；字段私有、只暴露必要 getter/setter；禁止魔法数字和重复代码，保持单一职责。
- **分层架构**：Controller 只处理 HTTP，Service 封装业务，Repository 负责数据；所有外部接口通过 DTO，实体内部细节不得直接暴露；使用自定义异常 + `@RestControllerAdvice` 统一响应。
- **验证与异常**：Bean Validation 注解保证输入正确；全局异常返回明确消息与对应 HTTP 状态（400/404/409/500 等）。
- **Git 要求**：以学号为分支名，≥10 条英文、描述清晰的提交，展示循序渐进的开发过程；不要在 `main` 上开发。
- **测试与文档**：`api-tests.http` 至少 10 条（成功 + 各类失败）；README 需包含作者信息、运行方式、接口清单、设计决策、挑战记录等内容。
- **Bonus 方向**：服务层单测（JUnit + Mockito ≥5 条）、JWT 鉴权、评价体系、Swagger/Smart Availability 等，可酌情规划。

## 必备文件与目录结构
```
java-final-project/
├── README.md                      # 需求回顾、设计、运行指南、接口说明
├── api-tests.http                 # 至少 10 条 API 调用示例
├── ressources/
│   ├── start.md                   # 须知与流程
│   ├── hints.md                   # 技术提示
│   └── grade.md                   # 评分细则
├── subject.md                     # 项目说明（务必逐条满足）
└── reservation-api/               # Spring Boot 主工程（名称可自定义）
    ├── src/main/java/com/restaurant/
    │   ├── controller/            # `RestaurantController` 等
    │   ├── service/               # `ReservationService` 等
    │   ├── repository/            # JPA 接口
    │   ├── dto/                   # request/response/summaries
    │   ├── entity/                # `Restaurant`、`DiningTable`、`Reservation`、`Customer`
    │   ├── enums/                 # `ReservationStatus` 等
    │   └── exception/             # 业务异常、全局异常处理
    ├── src/main/resources/
    │   ├── application.yml        # H2 + Jackson 配置
    │   └── data.sql (可选)        # 初始化数据
    └── src/test/java/...          # Bonus: JUnit + Mockito
```

## 重要节点与扣分风险
- **时间**：12 月 1 日开放邀请链接，12 月 7 日 23:42 截止；逾期、未接收邀请、错误分支名、缺 README、项目无法编译均有自动扣分。
- **流程**：接受邀请 → 克隆仓库 → 切换到学号分支 → 设计 → 编码 → 测试 → 文档 → 频繁推送；任何步骤遗漏都有扣分风险。
- **常见问题**：直接在 `main` 开发、提交信息非英文、一次性堆积提交、忘记 `.gitignore`、未验证输入、未捕获异常、业务逻辑写在 Controller、DTO 缺失等。

## 初步文件/包规划
- `controller/`：`RestaurantController`、`ReservationController`、`CustomerController`
- `service/`：对应服务类，封装业务规则
- `repository/`：JPA 接口
- `dto/`：请求/响应对象（创建预约、餐厅详情、顾客信息等）
- `entity/`：`Restaurant`、`DiningTable`、`Reservation`、`Customer`
- `enums/`：`ReservationStatus`
- `exception/`：自定义异常、错误响应、全局异常处理
- `api-tests.http`、`application.yml`（H2 配置）、`README.md`

## 下一步计划
1. 设计实体与关系（ER 图或文字描述），明确字段及约束。
2. 列出 RESTful 接口清单（URL、方法、请求/响应结构）。
3. 定义 DTO 与校验注解。
4. 编写服务层业务逻辑及 Repository 查询。
5. 实现全局异常、错误码、统一响应格式。
6. 准备 `api-tests.http`，覆盖 happy path + 各种违规场景。
7. 根据时间决定是否实现 Bonus（单测/JWT/评价/Swagger）。

请在开始编码前再次对照 `subject.md` 与 `ressources/grade.md`，确保没有遗漏任何“硬性”要求或扣分点。

