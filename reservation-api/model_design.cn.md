# Restaurant Reservation System - 实体类属性与约束列表

## 1. Customer（顾客）

| 属性名 | 数据类型 | 约束条件 | 数据库约束 | 说明 |
|--------|----------|----------|------------|------|
| id | Long | - | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, 主键自增 | 顾客唯一标识符 |
| name | String | `@NotBlank(message = "Customer name is required")` | `@Column(nullable = false)` | 顾客姓名，不能为空 |
| email | String | `@NotBlank(message = "Email is required")`, `@Email(message = "Email should be valid")` | `@Column(nullable = false, unique = true)` | 电子邮件，唯一且不能为空 |
| phoneNumber | String | `@NotBlank(message = "Phone number is required")`, `@Pattern(regexp = "^\\+?[1-9]\\d{1,14}$")` | `@Column(nullable = false)` | 电话号码，必须符合国际格式 |
| reservations | `List<Reservation>` | - | `@OneToMany(mappedBy = "customer")`, 级联删除 | 顾客的预订列表 |
| createdAt | LocalDateTime | - | `@Column(nullable = false, updatable = false)` | 创建时间，不可更新 |
| updatedAt | LocalDateTime | - | `@Column(nullable = false)` | 更新时间 |

**关联关系：**
- 一对多：Customer → Reservation（一个顾客可以有多个预订）

**特殊方法：**
- `addReservation(Reservation reservation)`：添加预订
- `removeReservation(Reservation reservation)`：移除预订
- `@PrePersist`, `@PreUpdate`：自动设置时间戳

## 2. Restaurant（餐厅）

| 属性名 | 数据类型 | 约束条件 | 数据库约束 | 说明 |
|--------|----------|----------|------------|------|
| id | Long | - | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, 主键自增 | 餐厅唯一标识符 |
| name | String | `@NotBlank(message = "Restaurant name is required")`, `@Size(min = 2, max = 100)` | `@Column(nullable = false)` | 餐厅名称，2-100个字符 |
| address | String | `@NotBlank(message = "Address is required")`, `@Size(max = 200)` | `@Column(nullable = false)` | 地址，最多200个字符 |
| phoneNumber | String | `@NotBlank(message = "Phone number is required")`, `@Pattern(regexp = "^\\+?[1-9]\\d{1,14}$")` | `@Column(nullable = false)` | 餐厅电话 |
| description | String | `@NotBlank(message = "Description is required")`, `@Size(max = 500)` | `@Column(nullable = false)` | 描述，最多500个字符 |
| tables | `List<RestaurantTable>` | - | `@OneToMany(mappedBy = "restaurant")`, 级联删除 | 餐厅的所有餐桌 |
| openingHours | `List<RestaurantOpeningHours>` | - | `@OneToMany(mappedBy = "restaurant")`, 级联删除 | 餐厅的营业时间 |
| reservations | `List<Reservation>` | - | `@OneToMany(mappedBy = "restaurant")` | 餐厅的所有预订 |
| createdAt | LocalDateTime | - | `@Column(nullable = false, updatable = false)` | 创建时间 |
| updatedAt | LocalDateTime | - | `@Column(nullable = false)` | 更新时间 |

**关联关系：**
- 一对多：Restaurant → RestaurantTable（一个餐厅有多个餐桌）
- 一对多：Restaurant → RestaurantOpeningHours（一个餐厅有多个营业时间配置）
- 一对多：Restaurant → Reservation（一个餐厅有多个预订）

**特殊方法：**
- `addTable(RestaurantTable table)`：添加餐桌
- `addOpeningHours(RestaurantOpeningHours hours)`：添加营业时间
- `@PrePersist`, `@PreUpdate`：自动设置时间戳

## 3. RestaurantTable（餐桌）

| 属性名 | 数据类型 | 约束条件 | 数据库约束 | 说明 |
|--------|----------|----------|------------|------|
| id | Long | - | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, 主键自增 | 餐桌唯一标识符 |
| tableNumber | String | `@NotBlank(message = "Table number is required")` | `@Column(nullable = false)` | 桌号，如"A1" |
| capacity | Integer | `@Min(value = 1, message = "Table capacity must be at least 1")` | `@Column(nullable = false)` | 餐桌容量，至少1人 |
| restaurant | Restaurant | - | `@ManyToOne`, `@JoinColumn(nullable = false)`, 外键 | 所属餐厅 |
| reservations | `List<Reservation>` | - | `@ManyToMany(mappedBy = "tables")` | 使用此餐桌的预订 |
| createdAt | LocalDateTime | - | `@Column(nullable = false, updatable = false)` | 创建时间 |
| updatedAt | LocalDateTime | - | `@Column(nullable = false)` | 更新时间 |

**关联关系：**
- 多对一：RestaurantTable → Restaurant（多个餐桌属于一个餐厅）
- 多对多：RestaurantTable ↔ Reservation（一个餐桌可以用于多个预订，一个预订可以占用多个餐桌）

**特殊方法：**
- `@PrePersist`, `@PreUpdate`：自动设置时间戳

## 4. Reservation（预订）

| 属性名 | 数据类型 | 约束条件 | 数据库约束 | 说明 |
|--------|----------|----------|------------|------|
| id | Long | - | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, 主键自增 | 预订唯一标识符 |
| reservationNumber | String | - | `@Column(unique = true, nullable = false)` | 预订编号，唯一 |
| startTime | LocalDateTime | `@NotNull(message = "Start time is required")`, `@Future(message = "Start time must be in the future")` | `@Column(nullable = false)` | 预订开始时间 |
| endTime | LocalDateTime | `@NotNull(message = "End time is required")`, `@Future(message = "End time must be in the future")` | `@Column(nullable = false)` | 预订结束时间 |
| numberOfGuests | Integer | `@Min(value = 1, message = "Number of guests must be at least 1")` | `@Column(nullable = false)` | 客人数量 |
| status | Reservation.Status (内部枚举) | - | `@Enumerated(EnumType.STRING)`, `@Column(nullable = false)` | 预订状态（PENDING, CONFIRMED, CANCELLED, COMPLETED, NO_SHOW） |
| specialRequests | String | - | 无约束 | 特殊要求 |
| customer | Customer | - | `@ManyToOne`, `@JoinColumn(nullable = false)`, 外键 | 预订的顾客 |
| restaurant | Restaurant | - | `@ManyToOne`, `@JoinColumn(nullable = false)`, 外键 | 预订的餐厅 |
| tables | `List<RestaurantTable>` | - | `@ManyToMany`, `@JoinTable` | 预订占用的餐桌 |
| createdAt | LocalDateTime | - | `@Column(nullable = false, updatable = false)` | 创建时间 |
| updatedAt | LocalDateTime | - | `@Column(nullable = false)` | 更新时间 |

**内部枚举 Reservation.Status：**

| 枚举值 | 显示名称 | 可取消 | 活跃状态 | 状态转换规则 |
|--------|----------|--------|----------|--------------|
| PENDING | "Pending" | 是 | 是 | → CONFIRMED, → CANCELLED |
| CONFIRMED | "Confirmed" | 是 | 是 | → COMPLETED, → CANCELLED, → NO_SHOW |
| CANCELLED | "Cancelled" | 否 | 否 | 终态 |
| COMPLETED | "Completed" | 否 | 否 | 终态 |
| NO_SHOW | "No Show" | 否 | 否 | 终态 |

**关联关系：**
- 多对一：Reservation → Customer（多个预订属于一个顾客）
- 多对一：Reservation → Restaurant（多个预订属于一个餐厅）
- 多对多：Reservation ↔ RestaurantTable（一个预订可以占用多个餐桌）

**特殊方法：**
- `addTable(RestaurantTable table)`：添加餐桌到预订
- `removeTable(RestaurantTable table)`：从预订移除餐桌
- `getTotalCapacity()`：计算预订的总容量
- `isCapacitySufficient()`：检查容量是否足够
- `isActive()`：检查是否活跃状态
- `canBeCancelled()`：检查是否可以取消
- `tryChangeStatus(Status)`：尝试转换状态
- `confirm()`：确认预订
- `cancel()`：取消预订
- `markAsCompleted()`：标记为已完成
- `markAsNoShow()`：标记为未到店
- `conflictsWith(Reservation)`：检查与另一个预订是否冲突
- `generateReservationNumber()`：生成预订编号
- `@PrePersist`, `@PreUpdate`：自动设置时间戳和生成编号

## 5. RestaurantOpeningHours（餐厅营业时间）

| 属性名 | 数据类型 | 约束条件 | 数据库约束 | 说明 |
|--------|----------|----------|------------|------|
| id | Long | - | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, 主键自增 | 营业时间唯一标识符 |
| dayOfWeek | DayOfWeek | `@NotNull(message = "Day of week is required")` | `@Column(nullable = false)` | 星期几（MONDAY-SUNDAY） |
| openTime | LocalTime | `@NotNull(message = "Open time is required")` | `@Column(nullable = false)` | 开门时间 |
| closeTime | LocalTime | `@NotNull(message = "Close time is required")` | `@Column(nullable = false)` | 关门时间 |
| isHoliday | Boolean | - | 默认值：false | 是否为节假日 |
| holidayName | String | - | 无约束 | 节假日名称 |
| restaurant | Restaurant | - | `@ManyToOne`, `@JoinColumn(nullable = false)`, 外键 | 所属餐厅 |
| createdAt | LocalDateTime | - | `@Column(nullable = false, updatable = false)` | 创建时间 |
| updatedAt | LocalDateTime | - | `@Column(nullable = false)` | 更新时间 |

**关联关系：**
- 多对一：RestaurantOpeningHours → Restaurant（多个营业时间配置属于一个餐厅）

**特殊方法：**
- `isWithinOpeningHours(LocalTime time)`：检查时间是否在营业时间内
- `isWithinOpeningHours(LocalTime startTime, LocalTime endTime)`：检查时间段是否在营业时间内
- `@PrePersist`, `@PreUpdate`：自动设置时间戳

## 6. TimeSlot（时间段 - 非实体类）

| 属性名 | 数据类型 | 约束条件 | 说明 |
|--------|----------|----------|------|
| startTime | LocalDateTime | - | 时间段开始时间 |
| endTime | LocalDateTime | - | 时间段结束时间 |
| available | boolean | - | 是否可用 |
| availableTables | int | - | 可用餐桌数量 |
| totalCapacity | int | - | 总容量 |

## 7. ReservationConstants（常量类）

| 常量名 | 值 | 说明 |
|--------|----|------|
| MIN_RESERVATION_DURATION_MINUTES | 60 | 最小预订持续时间（分钟） |
| MAX_RESERVATION_DURATION_MINUTES | 240 | 最大预订持续时间（分钟，4小时） |
| MAX_ADVANCE_BOOKING_DAYS | 90 | 最多提前预订天数 |
| DEFAULT_OPEN_HOUR | 11 | 默认开门时间（小时） |
| DEFAULT_CLOSE_HOUR | 22 | 默认关门时间（小时） |
| RESERVATION_PREFIX | "RES" | 预订编号前缀 |
| MAX_CONTINUOUS_BOOKING_MINUTES | 180 | 最大连续预订时间（分钟） |
| MIN_ADVANCE_BOOKING_MINUTES | 60 | 最小预订提前时间（分钟） |
| MIN_CANCELLATION_HOURS | 2 | 预订取消的最短提前时间（小时） |
