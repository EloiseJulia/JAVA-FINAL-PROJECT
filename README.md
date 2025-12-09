# Restaurant Reservation API

A professional RESTful API built with Spring Boot for managing restaurant tables, customers, and reservations. This system is designed to handle real-world scenarios including capacity checking, double-booking prevention, and operating hour validation.

## Author Information

- **Name:** Charles
- **Student ID:** 2023900902
- **Course:** Java Programming

---

## 🚀 How to Run

### Prerequisites
- Java 21 (JDK)
- Maven 3.x
- PostgreSQL 16 (本地或容器，默认连接 `jdbc:postgresql://localhost:5432/dumplinghouse`)

### Steps

1. **启动数据库（示例：Docker）**
   ```bash
   docker run --name pg-dumpling \
     -e POSTGRES_PASSWORD=postgres \
     -e POSTGRES_USER=postgres \
     -e POSTGRES_DB=dumplinghouse \
     -p 5432:5432 -d postgres:16
   ```

2. **启动后端**
   ```bash
   cd reservation-api
   mvn spring-boot:run
   ```

3. **访问 API**
   - Base URL: `http://localhost:8080/api`
   - 生产/开发数据源配置：`src/main/resources/application.properties`（Flyway 负责建表与校验）
   - 测试使用 H2 + Flyway：`src/test/resources/application.properties`

---

## 🔌 API Endpoints

### 0. Auth

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/auth/register` | 用户注册（同时创建 Customer，返回 JWT） |
| `POST` | `/api/auth/login` | 登录获取 access/refresh token |
| `POST` | `/api/auth/refresh` | 使用 refresh token 换新 access token |

### 1. Restaurants (公开)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/restaurants` | Get a list of all restaurants |
| `GET` | `/api/restaurants/{id}` | Get restaurant details (including tables) |
| `GET` | `/api/restaurants/{id}/availability` | Check available tables for a specific date/time |

### 2. Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/customers` | Admin 创建客户 |
| `GET` | `/api/customers/{id}` | Admin 或本人查看客户信息 |
| `GET` | `/api/customers/{id}/reservations` | Admin 或本人查看历史 |

### 3. Reservations

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/reservations` | Authenticated USER/ADMIN 创建预订（按权限校验 owner） |
| `GET` | `/api/reservations/{id}` | Authenticated 查看详情（本人或 Admin） |
| `POST` | `/api/reservations/{id}/cancel` | Authenticated 取消本人预订；Admin 也可取消 |
| `POST` | `/api/reservations/{id}/confirm` | Admin 确认 |
| `POST` | `/api/reservations/{id}/complete` | Admin 标记完成 |
| `POST` | `/api/reservations/{id}/no-show` | Admin 标记未到店 |

---

## 🏗️ Design Decisions

### 1. Architecture Pattern
I implemented a **Layered Architecture** strictly following **Clean Code principles**:
- **Controller Layer:** Handles HTTP requests and input validation (`@Valid`). Returns DTOs, never Entities.
- **Service Layer:** Contains all business logic (e.g., checking conflicts, verifying capacity).
- **Repository Layer:** Handles data access using Spring Data JPA.

### 2. Entity Relationships
- **Restaurant 1:N Table:** Configured with `CascadeType.ALL` to manage lifecycle.
- **Customer 1:N Reservation:** Using helper methods (`addReservation`) to ensure bidirectional consistency and prevent FK issues.
- **Reservation N:1 Table:** Linked to ensure a table can be tracked across dates.

### 3. Availability & Conflict Logic
To prevent **Double-Booking**, I implemented a custom algorithm in `ReservationService`:
1. Query all existing reservations for the specific table on the requested date.
2. Filter out `CANCELLED` reservations.
3. Check for time overlaps using the formula:
   > (RequestStart < ExistingEnd) && (RequestEnd > ExistingStart)
   
   If this condition is true, a `ConflictException` (409) is thrown.

---

## 🛡️ Business Rules Implemented

1. **No Double Booking:** A table cannot be reserved if the time slot overlaps with an existing reservation.
2. **Capacity Check:** The number of guests (`numGuests`) must not exceed the table's `capacity`.
3. **Opening Hours:** Reservations are only allowed within the restaurant's `openTime` and `closeTime`.
4. **Future Dates:** Cannot book reservations in the past (validated using `@FutureOrPresent` and custom logic).
5. **Cancellation Policy:** Only `PENDING` or `CONFIRMED` reservations can be cancelled.

---

## 🧩 Challenges & Solutions

### Challenge 1: Handling "LazyInitializationException"
**Problem:** Returning Entities directly from the Controller caused serialization errors due to `FetchType.LAZY`.  
**Solution:** I implemented the **DTO Pattern**. I created separate Request and Response DTOs (e.g., `ReservationResponse`) and manually mapped entities to DTOs in the Service layer.

### Challenge 2: Checking Availability Efficiently
**Problem:** Checking if a restaurant has space requires checking every single table against all reservations.  
**Solution:** I utilized a JPA custom query to fetch table reservations and then used Java Streams to filter and sort tables by capacity, setting an `available` boolean flag for the frontend.

### Challenge 3: Flyway + 多环境
**Problem:** 同时支持 Postgres（生产）与 H2（测试）时，Schema 一致性容易偏离。  
**Solution:** 使用 Flyway 统一管理迁移（V1..V4），`ddl-auto=validate` 强制校验；测试环境同样运行迁移。

---

## 🧪 Testing

- `mvn test`：H2 + Flyway + JUnit/Mockito/MockMvc 覆盖服务层与 JWT 鉴权流程。
- `api-tests.http`：包含注册/登录/刷新、预订创建、冲突、越界等场景的手动验证脚本。