类别 (Category),要求功能 (Requirement/Function),对应测试位置 (Test Location),状态 (Status)
核心功能,注册/登录 (Register/Login),Phase 1 (1.2) & Phase 6,✅ 覆盖 (含 Bonus 2)
核心功能,创建餐厅 (Manage Restaurants),Phase 1 (1.1),✅ 覆盖
核心功能,查看餐厅 (View Restaurants),Phase 2 (2.1),✅ 覆盖
核心功能,创建预订 (Create Reservation),Phase 2 (2.3),✅ 覆盖
核心功能,查看预订 (View Reservation),Phase 2 (2.4),✅ 覆盖
核心功能,取消预订 (Cancel Reservation),Phase 5 (5.2),✅ 覆盖
业务规则,禁止重复预订 (No Double Booking),Phase 3 (3.1),✅ 覆盖
业务规则,容量检查 (Capacity Check),Phase 3 (3.2),✅ 覆盖
业务规则,营业时间检查 (Opening Hours),Phase 3 (3.3),✅ 覆盖
业务规则,禁止过去时间 (No Past Dates),Phase 3 (3.4),✅ 覆盖
Bonus 功能,身份验证 (Security),"Phase 6 (6.1, 6.2)",✅ 覆盖
Bonus 功能,评论系统 (Reviews),Phase 4 (4.1 - 4.4),✅ 覆盖
-----

# Phase 1: 初始化数据 (Setup)

### 1.1 创建餐厅

**Status:** `201 Created`
**Body:**

```json
{
  "id": 1,
  "name": "Java Bistro",
  "address": "123 Spring Boot Ave",
  "phoneNumber": "0123456789",
  "openTime": "10:00:00",
  "closeTime": "22:00:00",
  "tables": [
    { "id": 1, "tableNumber": 1, "capacity": 4 },
    { "id": 2, "tableNumber": 2, "capacity": 2 }
  ]
}
```

### 1.2 注册客户

**Status:** `201 Created`
**Body:**

```json
{
  "id": 1,
  "firstName": "Alice",
  "lastName": "Wonderland",
  "email": "alice@example.com",
  "phoneNumber": "111-222-3333"
  // 注意：出于安全考虑，password 字段通常不返回
}
```

-----

# Phase 2: 核心功能测试 (Authenticated Core)

### 2.1 获取所有餐厅

**Status:** `200 OK`
**Body:**

```json
[
  {
    "id": 1,
    "name": "Java Bistro",
    "address": "123 Spring Boot Ave",
    "phoneNumber": "0123456789",
    "openTime": "10:00:00",
    "closeTime": "22:00:00"
  }
]
```

### 2.1.1 获取单个餐厅详情

**Status:** `200 OK`
**Body:**

```json
{
  "id": 1,
  "name": "Java Bistro",
  "tables": [
    { "tableNumber": 1, "capacity": 4 },
    { "tableNumber": 2, "capacity": 2 }
  ]
  // ...其他详细信息
}
```

### 2.2 获取客户详情

**Status:** `200 OK`
**Body:**

```json
{
  "id": 1,
  "firstName": "Alice",
  "lastName": "Wonderland",
  "email": "alice@example.com"
}
```

### 2.2.1 获取客户历史预订

**Status:** `200 OK`
**Body:**

```json
[]
// 此时列表为空，因为尚未创建预订
```

### 2.3 创建成功预订

**Status:** `201 Created`
**Body:**

```json
{
  "id": 1,
  "customerId": 1,
  "restaurantId": 1,
  "reservationTime": "2025-12-25T18:00:00",
  "guestCount": 2,
  "status": "PENDING",  // 或者 CONFIRMED
  "tableNumber": 2      // 系统自动分配了2人桌
}
```

### 2.4 查看预订详情

**Status:** `200 OK`
**Body:**

```json
{
  "id": 1,
  "restaurantName": "Java Bistro",
  "reservationTime": "2025-12-25T18:00:00",
  "guestCount": 2,
  "status": "PENDING"
}
```

-----

# Phase 3: 错误场景测试 (Error Scenarios)

### 3.1 测试：重复预订/无空桌 (Conflict)

**Status:** `409 Conflict`
**Body:**

```json
{
  "timestamp": "2025-12-04T12:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "No available tables for this time slot."
}
```

### 3.2 测试：超出容量 (Capacity Exceeded)

**Status:** `409 Conflict`
**Body:**

```json
{
  "timestamp": "2025-12-04T12:01:00",
  "status": 409,
  "error": "Conflict",
  "message": "Guest count exceeds maximum table capacity (4)."
}
```

### 3.3 测试：营业时间外 (Outside Opening Hours)

**Status:** `409 Conflict` (或 400)
**Body:**

```json
{
  "timestamp": "2025-12-04T12:02:00",
  "status": 409,
  "error": "Conflict",
  "message": "Reservation time is outside of restaurant opening hours (10:00 - 22:00)."
}
```

### 3.4 测试：过去的时间 (Past Date)

**Status:** `400 Bad Request`
**Body:**

```json
{
  "timestamp": "2025-12-04T12:03:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Reservation time must be in the future."
}
```

### 3.5 测试：缺少必填字段 (Validation)

**Status:** `400 Bad Request`
**Body:**

```json
{
  "timestamp": "2025-12-04T12:04:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed: customerId cannot be null, reservationTime cannot be null"
}
```

-----

# Phase 4: Bonus 3 评论系统 (Review System)

### 4.1 错误测试：尝试评论未完成的预订

**Status:** `409 Conflict`
**Body:**

```json
{
  "status": 409,
  "message": "You can only review reservations with status 'COMPLETED'."
}
```

### 4.2 将预订标记为 COMPLETED

**Status:** `200 OK`
**Body:**

```json
{
  "id": 1,
  "status": "COMPLETED",
  "updatedAt": "2025-12-04T12:05:00"
}
```

### 4.3 成功测试：评论已完成的预订

**Status:** `201 Created`
**Body:**

```json
{
  "id": 1,
  "reservationId": 1,
  "rating": 5,
  "comment": "Amazing service and delicious steak!",
  "createdAt": "2025-12-04T12:06:00"
}
```

### 4.4 验证：获取餐厅平均评分

**Status:** `200 OK`
**Body:**

```json
{
  "restaurantId": 1,
  "averageRating": 5.0,
  "reviewCount": 1
}
```

-----

# Phase 5: 取消流程测试 (Cancellation)

### 5.1 创建一个新的临时预订 (ID: 2)

**Status:** `201 Created`
**Body:**

```json
{
  "id": 2,
  "customerId": 1,
  "restaurantId": 1,
  "reservationTime": "2025-12-31T20:00:00",
  "guestCount": 2,
  "status": "PENDING"
}
```

### 5.2 取消预订 (Happy Path)

**Status:** `204 No Content`
**Body:**
*(无内容)*

### 5.3 错误测试：取消已取消的预订

**Status:** `409 Conflict`
**Body:**

```json
{
  "status": 409,
  "message": "Reservation is already cancelled."
}
```

-----

# Phase 6: 安全性测试 (Security Check)

### 6.1 测试保护：未登录尝试创建预订

**Status:** `401 Unauthorized`
**Body:**

```json
{
  "timestamp": "...",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required to access this resource"
}
```

### 6.2 测试失败：使用错误的密码

**Status:** `401 Unauthorized`
**Body:**

```json
{
  "timestamp": "...",
  "status": 401,
  "error": "Unauthorized",
  "message": "Bad credentials"
}
```