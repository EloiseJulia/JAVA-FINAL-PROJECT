# 餐厅预订系统 - 技术提示 💡

**本文档提供指导，而非解决方案。**

您必须自己设计和实现所有内容。

---

## 🧭 设计指导

### 需要考虑的实体关系

思考这些问题：

```
Restaurant ──────── ?
     │
     └── has many ──── Tables ──────── ?
                           │
                           └── can have ──── Reservations ──────── ?
                                                  │
                                                  └── belongs to ──── Customer
```

**需要回答的问题：**

- 每个关系的基数是什么？
- JPA 中关系的哪一方拥有关系？
- 哪些级联类型有意义？

### 数据模型提示

#### Restaurant 可能需要：

- 基本信息（名称、地址、电话...）
- 营业时间（何时开门/关门？）
- 保存其桌子的东西

#### Table 可能需要：

- 标识（桌号？）
- 可以坐多少人？
- 属于哪个餐厅？

#### Reservation 可能需要：

- 何时？（日期和时间）
- 谁？（顾客）
- 哪里？（哪张桌子）
- 多少人？
- 当前状态是什么？（状态）

#### Customer 可能需要：

- 身份
- 联系信息
- 跟踪其预订的东西

### 状态流程

考虑预订的状态机：

```
        ┌─────────────┐
        │   PENDING   │
        └──────┬──────┘
               │
       ┌───────┴───────┐
       ▼               ▼
┌─────────────┐  ┌─────────────┐
│  CONFIRMED  │  │  CANCELLED  │
└──────┬──────┘  └─────────────┘
       │
       ▼
┌─────────────┐
│  COMPLETED  │
└─────────────┘
```

**什么操作触发每个转换？**

---

## 🌐 API 设计指导

### REST 约定

| 操作     | HTTP 方法 | URL 模式                    |
| -------- | --------- | --------------------------- |
| 获取全部 | GET       | `/api/resources`            |
| 获取一个 | GET       | `/api/resources/{id}`       |
| 创建     | POST      | `/api/resources`            |
| 更新     | PUT       | `/api/resources/{id}`       |
| 删除     | DELETE    | `/api/resources/{id}`       |
| 操作     | POST/PUT  | `/api/resources/{id}/action` |

### 嵌套资源

对于相关资源，考虑：

```
GET /api/restaurants/{id}/tables        ← 餐厅的桌子
GET /api/restaurants/{id}/availability  ← 可用时间段
GET /api/customers/{id}/reservations    ← 顾客的预订
```

### 查询参数

用于过滤/搜索：

```
GET /api/restaurants?city=Paris
GET /api/restaurants/{id}/availability?date=2025-12-01
GET /api/reservations?status=PENDING
```

---

## ⏰ 处理时间

### 时间表示

考虑使用：

- `LocalDate` 用于日期（例如，预订日期）
- `LocalTime` 用于时间（例如，营业/关门时间）
- `LocalDateTime` 用于精确时刻（例如，确切的预订时间）

### 时间段方法

一种常见方法是将一天分成时间段：

- 餐厅营业 12:00-22:00
- 2 小时时间段：12:00, 14:00, 16:00, 18:00, 20:00

**但您可以以不同的方式设计这个！**

### 检查可用性

思考：

- 什么使两个预订"冲突"？
- 同一张桌子 + 重叠时间 = 冲突
- 如何在 JPA 中查询冲突？

---

## 🛡️ 验证模式

### 实体级验证

```java
// 示例模式（适应您的设计）
@Entity
public class SomeEntity {
    @NotBlank(message = "Field X is required")
    private String fieldX;

    @Min(value = 1, message = "Field Y must be positive")
    private int fieldY;

    @Email(message = "Invalid email format")
    private String email;
}
```

### 自定义验证

对于复杂的业务规则，考虑：

1. 在 Service 层进行验证
2. 自定义验证器注解
3. 抛出自定义异常

### 自定义异常模式示例

```java
// 基础异常
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}

// 特定异常
public class ResourceNotFoundException extends BusinessException { ... }
public class ConflictException extends BusinessException { ... }
public class ValidationException extends BusinessException { ... }
```

---

## 🔍 JPA 查询提示

### 查找冲突

您可能需要如下查询：

- 查找特定日期特定桌子的预订
- 检查时间段是否已被占用
- 查找给定时间可用的所有桌子

### 自定义查询方法

Spring Data JPA 支持：

```java
// 通过方法名（简单情况）
List<Entity> findByFieldAndOtherField(Type field, Type otherField);

// 自定义 JPQL（复杂情况）
@Query("SELECT e FROM Entity e WHERE ...")
List<Entity> customQuery(@Param("param") Type param);
```

### 思考：

- 您需要哪些查询来检查可用性？
- 如何查找冲突的预订？

---

## 🎭 DTO 模式提醒

### 为什么使用 DTO？

1. **安全性：** 不暴露内部结构
2. **灵活性：** 请求 ≠ 实体 ≠ 响应
3. **验证：** 在边界验证输入

### 请求 vs 响应

```
Client Request    →    Controller    →    Service    →    Repository
    DTO                                                        ↓
                                                            Entity
Client Response   ←    Controller    ←    Service    ←    Repository
    DTO
```

### 常见 DTO 类型

- `CreateXxxRequest` - 用于 POST 请求
- `UpdateXxxRequest` - 用于 PUT 请求
- `XxxResponse` - 用于响应
- `XxxSummary` - 用于列表视图（较少细节）

---

## 🚨 错误处理模式

### 全局异常处理器结构

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SomeException.class)
    public ResponseEntity<ErrorResponse> handleSomeException(SomeException e) {
        // 将异常映射到适当的响应
        // 选择正确的 HTTP 状态
        // 返回有意义的错误消息
    }
}
```

### HTTP 状态指南

| 情况               | 状态码                   |
| ------------------ | ------------------------ |
| 验证失败           | 400 Bad Request          |
| 未认证             | 401 Unauthorized         |
| 未授权             | 403 Forbidden            |
| 资源未找到         | 404 Not Found            |
| 业务规则违反       | 409 Conflict             |
| 服务器错误         | 500 Internal Server Error |

---

## 📁 建议的包结构

这是一个建议，不是要求：

```
com.restaurant/
├── controller/
│   ├── RestaurantController.java
│   ├── ReservationController.java
│   └── CustomerController.java
├── service/
│   ├── RestaurantService.java
│   ├── ReservationService.java
│   ├── CustomerService.java
│   └── AvailabilityService.java (?)
├── repository/
│   └── ...
├── model/
│   └── ...
├── dto/
│   ├── request/
│   │   └── ...
│   └── response/
│       └── ...
├── exception/
│   └── ...
└── Application.java
```

**以对您的设计有意义的方式组织。**

---

## 🧪 测试检查清单

### 要测试的场景：

**正常路径：**

- [ ] 创建带桌子的餐厅
- [ ] 注册顾客
- [ ] 检查可用性（可用）
- [ ] 成功进行预订
- [ ] 查看预订详情
- [ ] 取消预订
- [ ] 查看顾客历史

**业务规则违反：**

- [ ] 重复预订同一桌子/时间 → 409 Conflict
- [ ] 预订过去的时间 → 400 Bad Request
- [ ] 超过桌子容量 → 400 Bad Request
- [ ] 在营业时间外预订 → 400 Bad Request
- [ ] 取消已完成的预订 → 409 Conflict

**验证错误：**

- [ ] 缺少必需字段 → 400 Bad Request
- [ ] 无效的电子邮件格式 → 400 Bad Request
- [ ] 无效的日期格式 → 400 Bad Request
- [ ] 负值 → 400 Bad Request

**未找到：**

- [ ] 餐厅未找到 → 404
- [ ] 预订未找到 → 404
- [ ] 顾客未找到 → 404

---

## 💾 示例 application.properties

```properties
# 数据库
spring.datasource.url=jdbc:h2:mem:restaurantdb
spring.datasource.driverClassName=org.h2.Driver
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true

# 日期格式（可选 - 用于一致的 JSON）
spring.jackson.date-format=yyyy-MM-dd HH:mm:ss
spring.jackson.time-zone=Asia/Shanghai
```

---

## 🤔 要问自己的问题

在编码之前，回答这些：

1. **我的实体及其关系是什么？**
2. **每个实体需要哪些字段？**
3. **我的 API 端点是什么？**
4. **如何表示时间段？**
5. **如何检查预订冲突？**
6. **可能发生哪些异常？**
7. **哪些状态转换是有效的？**

**如果您无法在纸上回答这些，您还没有准备好编码。**

---

## ⚠️ 要避免的常见错误

1. ❌ 没有计划就开始编码
2. ❌ 在 API 中直接暴露实体
3. ❌ 忽略验证
4. ❌ 没有自定义异常（只有通用错误）
5. ❌ 控制器中的业务逻辑
6. ❌ 到处都是魔法数字
7. ❌ 方法超过 25 行（如果合理，最多 35 行）
8. ❌ 没有处理边缘情况的错误处理
9. ❌ 提交损坏的代码
10. ❌ 等到最后一天

---

**本文档为您提供方向。实现是您 100% 的责任。**

**先设计，后编码！📝**

---

## 🧪 加分：单元测试提示（JUnit 5）

如果您想实现测试加分，这里有一些指导：

### 要添加的依赖（pom.xml）

Spring Boot Starter Test 通常默认包含。如果没有：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

### 测试结构

```
src/test/java/com/restaurant/
├── service/
│   ├── ReservationServiceTest.java
│   └── RestaurantServiceTest.java
└── controller/
    └── ReservationControllerTest.java (可选)
```

### 要测试什么

专注于**Service 层**测试：

- 业务规则验证（重复预订、容量等）
- 成功场景
- 异常抛出

### 示例模式（适应您的代码）

```java
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void shouldThrowExceptionWhenTableAlreadyBooked() {
        // Given: 设置您的测试数据
        // When: 调用方法
        // Then: 验证结果或异常
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        // Given - When - Then
    }
}
```

### 有用的注解

- `@Test` - 标记测试方法
- `@Mock` - 创建模拟对象
- `@InjectMocks` - 将模拟注入到被测试类
- `@BeforeEach` - 在每个测试之前运行

### Mockito 基础

```java
// 让模拟返回某些内容
when(repository.findById(1L)).thenReturn(Optional.of(entity));

// 验证方法被调用
verify(repository).save(any(Reservation.class));

// 断言结果
assertEquals(expected, actual);
assertThrows(SomeException.class, () -> service.method());
```

**记住：** 测试是关于证明您的代码正确工作。专注于测试您的业务规则！

