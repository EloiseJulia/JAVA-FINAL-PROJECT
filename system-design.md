# 餐厅预订系统 - 系统设计文档

## 1. 实体设计 (Entity Design)

### 1.1 核心实体

#### Restaurant (餐厅)
```java
@Entity
public class Restaurant {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String description;
    private int capacity;
    private LocalTime openTime;
    private LocalTime closeTime;
    // 一对多关系
    private List<Table> tables;
    private List<Reservation> reservations;
}
```

#### Table (餐桌)
```java
@Entity
public class Table {
    private Long id;
    private int tableNumber;
    private int capacity;
    private TableStatus status;
    // 多对一关系
    private Restaurant restaurant;
    // 一对多关系
    private List<Reservation> reservations;
}
```

#### Customer (顾客)
```java
@Entity
public class Customer {
    private Long id;
    private String name;
    private String phone;
    private String email;
    // 一对多关系
    private List<Reservation> reservations;
}
```

#### Reservation (预订)
```java
@Entity
public class Reservation {
    private Long id;
    private LocalDateTime reservationTime;
    private int partySize;
    private ReservationStatus status;
    private String specialRequests;
    // 多对一关系
    private Customer customer;
    private Restaurant restaurant;
    private Table table;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 1.2 枚举类型

#### TableStatus
```java
public enum TableStatus {
    AVAILABLE,    // 可用
    OCCUPIED,     // 占用中
    RESERVED,     // 已预订
    MAINTENANCE   // 维护中
}
```

#### ReservationStatus
```java
public enum ReservationStatus {
    PENDING,      // 待确认
    CONFIRMED,    // 已确认
    CANCELLED,    // 已取消
    COMPLETED,    // 已完成
    NO_SHOW       // 未到场
}
```

### 1.3 实体关系图

```
Restaurant (1) ─────── (N) Table
    │                      │
    │                      │
    │ (1)                  │ (1)
    │                      │
    └────── (N) Reservation ──────── (N) Customer
               │
               │ (N)
               │
          Table (1)
```

## 2. API 设计

### 2.1 餐厅管理 API

| 方法 | 路径 | 描述 | 参数 |
|------|------|------|------|
| GET | `/api/restaurants` | 获取所有餐厅列表 | - |
| GET | `/api/restaurants/{id}` | 获取特定餐厅详情 | id |
| POST | `/api/restaurants` | 创建新餐厅 | RestaurantDTO |
| PUT | `/api/restaurants/{id}` | 更新餐厅信息 | id, RestaurantDTO |
| DELETE | `/api/restaurants/{id}` | 删除餐厅 | id |
| GET | `/api/restaurants/{id}/tables` | 获取餐厅的餐桌列表 | id |
| GET | `/api/restaurants/{id}/availability` | 检查餐厅可用性 | id, date, time, partySize |

### 2.2 餐桌管理 API

| 方法 | 路径 | 描述 | 参数 |
|------|------|------|------|
| GET | `/api/tables` | 获取所有餐桌 | - |
| GET | `/api/tables/{id}` | 获取特定餐桌详情 | id |
| POST | `/api/tables` |添加新餐桌 | TableDTO |
| PUT | `/api/tables/{id}` | 更新餐桌信息 | id, TableDTO |
| DELETE | `/api/tables/{id}` | 删除餐桌 | id |
| PUT | `/api/tables/{id}/status` | 更新餐桌状态 | id, status |

### 2.3 预订管理 API

| 方法 | 路径 | 描述 | 参数 |
|------|------|------|------|
| GET | `/api/reservations` | 获取所有预订 | - |
| GET | `/api/reservations/{id}` | 获取特定预订详情 | id |
| POST | `/api/reservations` | 创建新预订 | ReservationDTO |
| PUT | `/api/reservations/{id}` | 更新预订信息 | id, ReservationDTO |
| DELETE | `/api/reservations/{id}` | 取消预订 | id |
| GET | `/api/reservations/customer/{customerId}` | 获取客户的所有预订 | customerId |
| GET | `/api/reservations/restaurant/{restaurantId}` | 获取餐厅的所有预订 | restaurantId |
| PUT | `/api/reservations/{id}/status` | 更新预订状态 | id, status |

### 2.4 客户管理 API

| 方法 | 路径 | 描述 | 参数 |
|------|------|------|------|
| GET | `/api/customers` | 获取所有客户 | - |
| GET | `/api/customers/{id}` | 获取特定客户详情 | id |
| POST | `/api/customers` | 注册新客户 | CustomerDTO |
| PUT | `/api/customers/{id}` | 更新客户信息 | id, CustomerDTO |
| DELETE | `/api/customers/{id}` | 删除客户 | id |

## 3. 业务规则设计

### 3.1 防止重复预订

#### 时间冲突检测
```java
// 检查时间重叠的逻辑
public boolean hasTimeConflict(LocalDateTime existingStart, LocalDateTime existingEnd,
                             LocalDateTime newStart, LocalDateTime newEnd) {
    return newStart.isBefore(existingEnd) && newEnd.isAfter(existingStart);
}
```

#### 餐桌可用性检查
1. 检查餐桌在预订时间段内是否已被占用
2. 检查餐桌容量是否满足预订人数
3. 检查餐厅在预订时间是否营业

### 3.2 预订状态转换

```
PENDING → CONFIRMED → COMPLETED
   ↓         ↓
CANCELLED  NO_SHOW
```

#### 状态转换规则
- **PENDING → CONFIRMED**: 需要验证餐桌可用性
- **CONFIRMED → CANCELLED**: 可以随时取消（提前时间限制）
- **CONFIRMED → NO_SHOW**: 超过预订时间30分钟自动触发
- **CONFIRMED → COMPLETED**: 用餐结束后手动确认

### 3.3 预订时间规则

#### 营业时间检查
```java
public boolean isWithinOperatingHours(LocalDateTime reservationTime, Restaurant restaurant) {
    LocalTime time = reservationTime.toLocalTime();
    return !time.isBefore(restaurant.getOpenTime()) && 
           !time.isAfter(restaurant.getCloseTime());
}
```

#### 最小/最大预订时间
- 最少提前1小时预订
- 最多提前30天预订
- 单次预订最长3小时

### 3.4 餐桌分配策略

#### 自动分配算法
1. 根据预订人数筛选合适的餐桌（容量 ≥ 预订人数）
2. 在合适餐桌中找最小的（避免浪费空间）
3. 检查选定餐桌的可用时间段
4. 如果没有完全匹配，考虑合并相邻餐桌

## 4. 数据传输对象 (DTO) 设计

### 4.1 请求 DTOs

#### ReservationDTO
```java
public class ReservationDTO {
    private Long restaurantId;
    private Long tableId; // 可选，自动分配时为空
    private Long customerId;
    private LocalDateTime reservationTime;
    private int partySize;
    private String specialRequests;
    // 验证注解
    @NotNull @Future
    private LocalDateTime reservationTime;
    @Min(1) @Max(20)
    private int partySize;
}
```

#### RestaurantDTO
```java
public class RestaurantDTO {
    private String name;
    private String address;
    private String phone;
    private String description;
    private int capacity;
    private LocalTime openTime;
    private LocalTime closeTime;
    @NotEmpty
    private String name;
    @Size(max = 200)
    private String address;
}
```

### 4.2 响应 DTOs

#### ReservationResponseDTO
```java
public class ReservationResponseDTO {
    private Long id;
    private String restaurantName;
    private String tableName;
    private String customerName;
    private LocalDateTime reservationTime;
    private int partySize;
    private ReservationStatus status;
    private String specialRequests;
    private LocalDateTime createdAt;
}
```

## 5. 异常处理设计

### 5.1 自定义异常类

#### 业务异常
```java
@ResponseStatus(HttpStatus.CONFLICT)
public class TableNotAvailableException extends RuntimeException {
    public TableNotAvailableException(String message) {
        super(message);
    }
}

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidReservationTimeException extends RuntimeException {
    public InvalidReservationTimeException(String message) {
        super(message);
    }
}

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

### 5.2 全局异常处理器
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(TableNotAvailableException.class)
    public ResponseEntity<ErrorResponse> handleTableNotAvailable(TableNotAvailableException ex) {
        ErrorResponse error = new ErrorResponse("TABLE_NOT_AVAILABLE", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        // 处理验证错误
    }
}
```

## 6. 数据验证策略

### 6.1 输入验证
- 使用 Bean Validation 注解
- 自定义验证器（如时间格式、业务规则）
- 前后端双重验证

### 6.2 业务逻辑验证
- 餐厅营业时间检查
- 餐桌容量匹配验证
- 预订时间冲突检测
- 客户信息完整性检查

## 7. 性能优化考虑

### 7.1 数据库优化
- 为常用查询字段添加索引
- 使用连接池管理数据库连接
- 批量操作优化

### 7.2 缓存策略
- 餐厅信息缓存（变化频率低）
- 餐桌状态实时性要求高，慎用缓存
- 预订统计数据定期缓存

## 8. 安全考虑

### 8.1 API 安全
- 基础认证/授权
- 请求频率限制
- 输入数据清理

### 8.2 数据保护
- 敏感信息加密存储
- 日志脱敏处理
- 数据库访问权限控制

---

**设计原则总结：**
1. **单一职责**: 每个实体和服务都有明确的职责
2. **开放封闭**: 对扩展开放，对修改封闭
3. **依赖倒置**: 依赖抽象而非具体实现
4. **高内聚低耦合**: 模块内部高内聚，模块间低耦合
5. **可测试性**: 设计易于单元测试的架构