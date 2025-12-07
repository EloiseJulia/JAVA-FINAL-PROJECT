# 🍽️ Restaurant Reservation API (餐厅预订系统)

## 📖 项目概述 (Project Overview)
该系统模拟了真实世界的预订流程，允许客户浏览餐厅、检查空房情况并进行实时预订。

---

## 🏗️ 架构设计与构造思路 (Architecture & Design Decisions)

本项目严格遵循 **分层架构 (Layered Architecture)** 原则，确保关注点分离：

### 1. 分层设计
*   **Controller Layer (`controller`)**: 仅负责处理 HTTP 请求和响应，不包含任何业务逻辑。
*   **Service Layer (`service`)**: 核心业务逻辑层。负责验证规则（如防止重复预订、检查营业时间）。所有方法均遵循单一职责原则，代码行数严格控制在 25 行以内。
*   **Repository Layer (`repository`)**: 负责数据持久化。包含自定义 JPQL 查询以处理复杂的 SQL 逻辑（如时间段冲突检测）。

### 2. 关键设计决定
*   **DTO 模式 (Data Transfer Object)**:
    *   使用 `ReservationRequest` 和 `ReservationResponse` 将内部数据库实体 (`Entity`) 与外部 API 隔离。
    *   避免了 JSON 无限递归问题（Infinite Recursion）。
*   **全局异常处理 (Global Exception Handling)**:
    *   使用 `@RestControllerAdvice` 和自定义异常 (`BusinessException`, `ConflictException`)。
    *   将所有错误（如验证失败、资源未找到）转换为标准化的 JSON 格式 (HTTP 400, 404, 409)，提供对前端友好的错误信息。
*   **数据模型优化**:
    *   使用 `@JsonIgnore` 处理双向关联（餐厅<->桌子，客户<->预订），防止序列化时的死循环。

---

## 📊 实体关系图 (E-R Diagram)

以下是系统的核心数据模型及其关系：

```mermaid
erDiagram
    %% 1. 客户
    Customer {
        Long id PK
        String firstName
        String lastName
        String email "Unique"
        String phoneNumber
    }

    %% 2. 餐厅
    Restaurant {
        Long id PK
        String name
        String address
        LocalTime openTime
        LocalTime closeTime
    }

    %% 3. 餐桌
    RestaurantTable {
        Long id PK
        Integer tableNumber
        Integer capacity
        Long restaurant_id FK
    }

    %% 4. 预订
    Reservation {
        Long id PK
        LocalDateTime reservationTime
        Integer guestCount
        Enum status "PENDING, CONFIRMED, CANCELLED"
        Long customer_id FK
        Long table_id FK
    }

    %% 关系描述
    Restaurant ||--o{ RestaurantTable : "has"
    Customer ||--o{ Reservation : "makes"
    RestaurantTable ||--o{ Reservation : "hosts"
```

---

## 📂 项目文件结构 (Project Structure)

```text
src/main/java/com/restaurant/reservation_api
├── ReservationApiApplication.java    
├── config
│   └── DataSeeder.java               
├── controller                        
│   ├── CustomerController.java
│   ├── ReservationController.java
│   └── RestaurantController.java
├── dto                               
│   ├── ErrorResponse.java
│   ├── ReservationRequest.java
│   └── ReservationResponse.java
├── entity                            
│   ├── Customer.java
│   ├── Reservation.java
│   ├── ReservationStatus.java
│   ├── Restaurant.java
│   └── RestaurantTable.java
├── exception                        
│   ├── BusinessException.java
│   ├── ConflictException.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── repository                       
│   ├── CustomerRepository.java
│   ├── ReservationRepository.java
│   ├── RestaurantRepository.java
│   └── TableRepository.java
└── service                         
    ├── CustomerService.java
    ├── ReservationService.java
    └── RestaurantService.java
```

---

## 如何运行 (How to Run)

### 1. 启动服务器
在项目根目录下运行 Maven Wrapper：

```bash
./mvnw clean spring-boot:run
```

服务器将在端口 `8080` 启动。
启动时，`DataSeeder` 会自动向 H2 内存数据库插入测试数据（餐厅、桌子和客户）。

### 2. API 测试
项目根目录包含 `api-tests.http` 文件。可以直接运行该文件中的测试用例。

它包含了：
*   成功创建预订 (Happy Path)
*   验证业务规则（过去时间、容量超标、重复预订等）
*   取消预订流程

### 3. 数据库控制台
由于使用的是 H2 内存数据库，你可以通过浏览器访问数据库：

*   **URL**: `http://localhost:8080/h2-console`
*   **JDBC URL**: `jdbc:h2:mem:appdb`
*   **User**: `sa`

## 功能介绍


### 1. 系统功能：预订管理 (核心功能)

#### **功能：创建新预订 (Create Reservation)**
*   **输入**：前端发送 JSON 数据（包含时间、人数等）。
*   **入口**：`ReservationController` 的 `createReservation()` 接收请求，自动将其映射为 **`ReservationRequest` (DTO)**。
*   **逻辑处理**：
    1.  调用 `ReservationService.createReservation()`。
    2.  内部调用 `validateReservationTime()` 检查营业时间。
    3.  内部调用 `findAvailableTable()` 和 `isTableFree()` 筛选空桌子。
*   **转化**：预订成功后，调用 `mapToResponse()` 辅助方法，将数据库实体 **`Reservation`** 转化为 **`ReservationResponse` (DTO)**。
*   **输出**：返回 HTTP 201 状态码和转化后的 DTO JSON 数据。

#### **功能：取消预订 (Cancel Reservation)**
*   **输入**：前端发送预订 ID (DELETE 请求)。
*   **入口**：`ReservationController` 的 `cancelReservation()`。
*   **逻辑处理**：
    1.  调用 `ReservationService.cancelReservation()`。
    2.  检查是否为过去的时间、检查当前状态（是否已取消）。
    3.  调用 `ReservationRepository.save()` 更新状态为 `CANCELLED`。
*   **输出**：返回 HTTP 204 No Content（不返回具体数据，只返回成功状态）。

---

### 2. 系统功能：客户管理

#### **功能：注册新客户 (Register Customer)**
*   **输入**：前端发送客户 JSON 数据。
*   **入口**：`CustomerController` 的 `register()`。
*   **逻辑处理**：调用 `CustomerService.registerCustomer()` -> 调用 `CustomerRepository.save()` 写入数据库。
*   **输出**：直接返回保存后的 `Customer` 实体 JSON。

#### **功能：查看客户详情 (View Profile)**
*   **输入**：前端发送客户 ID。
*   **入口**：`CustomerController` 的 `getProfile()`。
*   **逻辑处理**：调用 `CustomerService.getCustomer()` -> 调用 `CustomerRepository.findById()`。
*   **过滤**：利用实体类中的 **`@JsonIgnore`** 注解，自动切断与预订记录的死循环嵌套。
*   **输出**：返回 `Customer` 实体 JSON。

---

### 3. 系统功能：餐厅管理

#### **功能：查看餐厅详情 (View Restaurant)**
*   **输入**：前端发送餐厅 ID。
*   **入口**：`RestaurantController` 的 `getDetails()`。
*   **逻辑处理**：调用 `RestaurantService.getRestaurant()` -> 调用 `RestaurantRepository.findById()`。
*   **连带查询**：由于 JPA 的关联关系，会自动连带查询出所属的 `tables`（桌子列表）。
*   **输出**：返回包含桌子信息的 `Restaurant` 实体 JSON。
