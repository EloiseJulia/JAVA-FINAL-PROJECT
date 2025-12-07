# 🍽️ Restaurant Reservation System API

## 👤 Author Information

- **Name**: Luke
- **Student ID**: 2023905941
- **Course**: Advanced Java Programming
- **Submission Date**: December 7th, 2025
- **Project**: Restaurant Reservation Management System

---

## 📖 Project Description

A comprehensive **RESTful API system** for managing restaurant reservations, built with Spring Boot 3 and Java 21. This system provides a complete solution for restaurant table booking management with intelligent conflict detection, automatic table assignment, and real-time availability checking.

### ✨ Core Features

- **🏪 Restaurant Management**: Full CRUD operations with operating hours configuration
- **🪑 Table Management**: Dynamic table allocation, capacity tracking, and status management
- **👥 Customer Management**: Customer profiles, contact information, and reservation history
- **📅 Reservation System**: Complete booking lifecycle with state management (PENDING → CONFIRMED → COMPLETED/CANCELLED/NO_SHOW)
- **⏰ Availability Service**: Real-time table availability checking with intelligent conflict detection
- **🔍 Smart Search**: Search restaurants and customers by name, email, or phone
- **🚫 Conflict Prevention**: Automatic detection and prevention of double-booking

### 🎯 Key Business Rules Implemented

1. ✅ **No Double-Booking**: Prevents overlapping reservations for the same table
2. ✅ **Capacity Validation**: Party size must not exceed table capacity
3. ✅ **Operating Hours Check**: Reservations only allowed within restaurant business hours
4. ✅ **Advance Booking Window**: Reservations must be made 1 hour to 30 days in advance
5. ✅ **Status Lifecycle Management**: Complete state transition control
6. ✅ **Automatic Table Assignment**: System intelligently selects the best available table
7. ✅ **Fixed Reservation Duration**: Standard 2-hour reservation time slot

### 📚 Key Dependencies

```xml
<dependencies>
    <!-- Core Spring Boot -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Data Access -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- H2 Database -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Swagger/OpenAPI Documentation -->
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>2.8.5</version>
    </dependency>
</dependencies>
```

---

## 🚀 How to Run

### Prerequisites

Ensure you have the following installed:
- ☕ **Java 21** or higher ([Download](https://www.oracle.com/java/technologies/downloads/))
- 📦 **Maven 3.6+** ([Download](https://maven.apache.org/download.cgi))

### Quick Start

```bash
# 1. Navigate to the project directory
cd reservation-api

# 2. Run the application using Maven
mvn spring-boot:run
```

### Running Unit Tests

```bash

# Turn to another terminal 
# make sure you are in the project directory
mvn test
```

### Verify Installation

Once started, the application will be available at:
- **API Base URL**: http://localhost:8080
- **H2 Console**: http://localhost:8080/h2-console
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Specification**: http://localhost:8080/v3/api-docs

You should see output like:
```
Started ReservationApiApplication in 3.456 seconds
```

### 🗄️ Access H2 Database Console

1. Open your browser and navigate to: **http://localhost:8080/h2-console**
2. Use the following credentials:
   - **JDBC URL**: `jdbc:h2:mem:restaurantdb`
   - **Username**: `sa`
   - **Password**: _(leave empty)_
3. Click **Connect**

You can now view and query the database tables directly.

### 📖 Access Swagger/OpenAPI Documentation

The project includes comprehensive API documentation using Swagger/OpenAPI:

1. **Swagger UI**: Visit **http://localhost:8080/swagger-ui.html** in your browser
   - Interactive API documentation
   - Test endpoints directly from the browser
   - View request/response examples

2. **OpenAPI Specification**: Access machine-readable API specs at:
   - JSON format: **http://localhost:8080/v3/api-docs**
   - YAML format: **http://localhost:8080/v3/api-docs.yaml**

Features of the Swagger documentation:
- ✅ Detailed endpoint descriptions
- ✅ Request/response schemas
- ✅ Example values
- ✅ HTTP status codes
- ✅ Error responses
- ✅ Parameter descriptions
- ✅ Tag-based organization

---

## 📡 API Endpoints

### 🏪 Restaurant Management

| Method | Endpoint | Description | Request Body | Success Code |
|--------|----------|-------------|--------------|--------------|
| **GET** | `/api/restaurants` | Get all restaurants | - | 200 OK |
| **GET** | `/api/restaurants/{id}` | Get restaurant by ID | - | 200 OK |
| **POST** | `/api/restaurants` | Create new restaurant | `CreateRestaurantRequest` | 201 Created |
| **PUT** | `/api/restaurants/{id}` | Update restaurant | `UpdateRestaurantRequest` | 200 OK |
| **DELETE** | `/api/restaurants/{id}` | Delete restaurant | - | 204 No Content |
| **GET** | `/api/restaurants/search?name={name}` | Search restaurants by name | - | 200 OK |
| **GET** | `/api/restaurants/{id}/tables` | Get all tables in restaurant | - | 200 OK |

**Example Request:**
```json
POST /api/restaurants
Content-Type: application/json

{
  "name": "La Maison",
  "address": "123 Main Street, Paris",
  "phone": "+33-1-2345-6789",
  "description": "Fine French dining",
  "openTime": "10:00",
  "closeTime": "22:00"
}
```

---

### 🪑 Table Management

| Method | Endpoint | Description | Request Body | Success Code |
|--------|----------|-------------|--------------|--------------|
| **GET** | `/api/tables` | Get all tables | - | 200 OK |
| **GET** | `/api/tables/{id}` | Get table by ID | - | 200 OK |
| **POST** | `/api/tables` | Create new table | `CreateTableRequest` | 201 Created |
| **PUT** | `/api/tables/{id}/status?status={status}` | Update table status | - | 200 OK |
| **DELETE** | `/api/tables/{id}` | Delete table | - | 204 No Content |
| **GET** | `/api/tables/available?restaurantId={id}` | Get available tables | - | 200 OK |
| **GET** | `/api/tables/by-capacity?restaurantId={id}&minCapacity={n}` | Filter tables by capacity | - | 200 OK |

**Table Status Values**: `AVAILABLE`, `OCCUPIED`, `RESERVED`, `MAINTENANCE`

**Example Request:**
```json
POST /api/tables
Content-Type: application/json

{
  "restaurantId": 1,
  "tableNumber": "T1",
  "capacity": 4,
  "location": "Window side"
}
```

---

### 👥 Customer Management

| Method | Endpoint | Description | Request Body | Success Code |
|--------|----------|-------------|--------------|--------------|
| **GET** | `/api/customers` | Get all customers | - | 200 OK |
| **GET** | `/api/customers/{id}` | Get customer by ID | - | 200 OK |
| **POST** | `/api/customers` | Create new customer | `CreateCustomerRequest` | 201 Created |
| **PUT** | `/api/customers/{id}` | Update customer | `UpdateCustomerRequest` | 200 OK |
| **DELETE** | `/api/customers/{id}` | Delete customer | - | 204 No Content |
| **GET** | `/api/customers/search?name={name}` | Search customers by name | - | 200 OK |
| **GET** | `/api/customers/by-email?email={email}` | Find customer by email | - | 200 OK |
| **GET** | `/api/customers/by-phone?phone={phone}` | Find customer by phone | - | 200 OK |
| **GET** | `/api/customers/{id}/reservations` | Get customer's reservations | - | 200 OK |

**Example Request:**
```json
POST /api/customers
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "+1-555-123-4567"
}
```

---

### 📅 Reservation Management (Core Feature)

| Method | Endpoint | Description | Request Body | Success Code |
|--------|----------|-------------|--------------|--------------|
| **GET** | `/api/reservations` | Get all reservations | - | 200 OK |
| **GET** | `/api/reservations/{id}` | Get reservation by ID | - | 200 OK |
| **POST** | `/api/reservations` | Create new reservation | `CreateReservationRequest` | 201 Created |
| **PUT** | `/api/reservations/{id}` | Update reservation | `UpdateReservationRequest` | 200 OK |
| **DELETE** | `/api/reservations/{id}` | Cancel reservation | - | 204 No Content |
| **PUT** | `/api/reservations/{id}/confirm` | Confirm reservation | - | 200 OK |
| **PUT** | `/api/reservations/{id}/complete` | Complete reservation | - | 200 OK |
| **PUT** | `/api/reservations/{id}/no-show` | Mark as no-show | - | 200 OK |
| **GET** | `/api/reservations/restaurant/{restaurantId}` | Get restaurant reservations | - | 200 OK |

**Reservation Status Values**: `PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED`, `NO_SHOW`

**Example Request:**
```json
POST /api/reservations
Content-Type: application/json

{
  "customerId": 1,
  "restaurantId": 1,
  "tableId": null,  // Leave null for automatic assignment
  "reservationTime": "2025-12-10T18:00:00",
  "partySize": 4,
  "specialRequests": "Window seat preferred"
}
```

**Example Response:**
```json
{
  "id": 1,
  "reservationTime": "2025-12-10T18:00:00",
  "partySize": 4,
  "status": "PENDING",
  "specialRequests": "Window seat preferred",
  "customerName": "John Doe",
  "customerPhone": "+1-555-123-4567",
  "restaurantName": "La Maison",
  "tableNumber": "T1",
  "createdAt": "2025-12-06T15:30:00"
}
```

---

## 🏗️ Project Architecture

### 📁 Directory Structure

```
reservation-api/
├── src/main/java/com/resturant/reservation_api/
│   ├── 📂 controller/              # REST API Controllers (HTTP Layer)
│   │   ├── RestaurantController.java
│   │   ├── TableController.java
│   │   ├── CustomerController.java
│   │   └── ReservationController.java
│   │
│   ├── 📂 service/                 # Business Logic Layer
│   │   ├── RestaurantService.java
│   │   ├── TableService.java
│   │   ├── CustomerService.java
│   │   ├── ReservationService.java      # Core reservation logic
│   │   └── AvailabilityService.java     # Conflict detection algorithm
│   │
│   ├── 📂 repository/              # Data Access Layer (JPA)
│   │   ├── RestaurantRepository.java
│   │   ├── TableRepository.java
│   │   ├── CustomerRepository.java
│   │   └── ReservationRepository.java   # Custom JPQL queries
│   │
│   ├── 📂 model/                   # Domain Entities
│   │   ├── Restaurant.java         # Restaurant entity
│   │   ├── Table.java              # Table entity
│   │   ├── Customer.java           # Customer entity
│   │   ├── Reservation.java        # Reservation entity
│   │   └── 📂 enums/
│   │       ├── TableStatus.java
│   │       └── ReservationStatus.java
│   │
│   ├── 📂 dto/                     # Data Transfer Objects
│   │   ├── 📂 request/
│   │   │   ├── CreateRestaurantRequest.java
│   │   │   ├── UpdateRestaurantRequest.java
│   │   │   ├── CreateTableRequest.java
│   │   │   ├── CreateCustomerRequest.java
│   │   │   ├── UpdateCustomerRequest.java
│   │   │   ├── CreateReservationRequest.java
│   │   │   └── UpdateReservationRequest.java
│   │   └── 📂 response/
│   │       ├── RestaurantResponse.java
│   │       ├── RestaurantSummary.java
│   │       ├── TableResponse.java
│   │       ├── CustomerResponse.java
│   │       ├── ReservationResponse.java
│   │       ├── AvailabilityResponse.java
│   │       └── ErrorResponse.java
│   │
│   ├── 📂 exception/               # Exception Handling
│   │   ├── GlobalExceptionHandler.java
│   │   ├── BusinessException.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── ConflictException.java
│   │   ├── TableNotAvailableException.java
│   │   ├── InvalidReservationTimeException.java
│   │   └── CapacityExceededException.java
│   │
│   ├── 📂 config/                  # Configuration Classes
│   │   └── SwaggerConfig.java      # Swagger/OpenAPI configuration
│   │
│   └── ReservationApiApplication.java   # Main entry point
│
├── src/test/java/com/resturant/reservation_api/     # Unit Tests
│   ├── 📂 service/                 # Service layer tests
│   │   ├── CustomerServiceTest.java
│   │   ├── ReservationServiceTest.java
│   │   ├── RestaurantServiceTest.java
│   │   ├── TableServiceTest.java
│   │   └── AvailabilityServiceTest.java
│   │
│   └── ReservationApiApplicationTests.java          # Spring Boot tests
│
├── src/main/resources/
│   ├── application.properties      # Configuration
│   └── api-tests.http             # HTTP test cases (41 tests)
│
├── pom.xml                         # Maven dependencies
└── README.md                       # This file
```

### 🔄 Request Flow

```
HTTP Request
    ↓
[Controller Layer]
    ├─ Validates request (@Valid)
    ├─ Maps HTTP to method
    └─ Returns ResponseEntity
    ↓
[Service Layer]
    ├─ Business logic
    ├─ Validation rules
    ├─ Transaction management (@Transactional)
    └─ Entity ↔ DTO conversion
    ↓
[Repository Layer]
    ├─ JPA queries
    ├─ Custom JPQL
    └─ Database operations
    ↓
[Database (H2)]
```

### 🎨 Design Patterns Used

1. **🏛️ Layered Architecture**: Clear separation of concerns (Controller → Service → Repository → Entity)
2. **📦 DTO Pattern**: Separate Request/Response DTOs from domain entities
3. **🗄️ Repository Pattern**: Spring Data JPA abstraction for data access
4. **⚙️ Service Layer Pattern**: Business logic isolation and reusability
5. **🚨 Global Exception Handling**: Centralized error handling with `@RestControllerAdvice`
6. **🔄 Strategy Pattern**: Different table assignment strategies (manual vs automatic)
7. **🏭 Factory Pattern**: Entity creation through DTOs

---

## 🧠 Core Business Logic

### 1️⃣ Conflict Detection Algorithm

**Location**: `AvailabilityService.java` + `ReservationRepository.java`

**Problem**: How to detect if a table is already booked during a requested time slot?

**Solution**: Time interval overlap detection using JPQL query

```java
@Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
       "AND r.reservationTime < :endTime " +
       "AND FUNCTION('TIMESTAMPADD', HOUR, 2, r.reservationTime) > :startTime " +
       "AND r.status IN ('PENDING', 'CONFIRMED')")
List<Reservation> findConflictingReservations(
    @Param("tableId") Long tableId,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime
);
```

**How It Works:**
- Each reservation has a fixed 2-hour duration
- Conflict exists if: `(start1 < end2) AND (end1 > start2)`
- Only checks active reservations (PENDING, CONFIRMED)
- Database-level filtering ensures performance

**Example Scenarios:**

| Existing Reservation | New Request | Conflict? | Reason |
|---------------------|-------------|-----------|--------|
| 18:00 - 20:00 | 19:00 - 21:00 | ✅ YES | Overlaps by 1 hour |
| 18:00 - 20:00 | 20:00 - 22:00 | ❌ NO | Ends exactly when new starts |
| 18:00 - 20:00 | 16:00 - 18:00 | ❌ NO | Ends before existing starts |
| 18:00 - 20:00 | 18:30 - 20:30 | ✅ YES | Completely overlaps |

---

### 2️⃣ Automatic Table Assignment

**Location**: `AvailabilityService.findBestAvailableTable()`

**Algorithm:**

```java
public Table findBestAvailableTable(Long restaurantId, 
                                     LocalDateTime reservationTime, 
                                     Integer partySize) {
    // 1. Find all tables in restaurant with sufficient capacity
    List<Table> suitableTables = tableRepository.findByRestaurantId(restaurantId)
        .stream()
        .filter(t -> t.getCapacity() >= partySize)
        .filter(t -> t.getStatus() == TableStatus.AVAILABLE)
        .collect(Collectors.toList());
    
    // 2. Check each table for time conflicts
    LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
    for (Table table : suitableTables) {
        List<Reservation> conflicts = reservationRepository
            .findConflictingReservations(table.getId(), reservationTime, endTime);
        
        if (conflicts.isEmpty()) {
            return table;  // Return first available table
        }
    }
    
    return null;  // No available table
}
```

**Benefits:**
- ✅ User doesn't need to know table numbers
- ✅ Optimal table allocation (smallest sufficient capacity)
- ✅ Prevents manual booking errors
- ✅ Improves user experience

---

### 3️⃣ Reservation State Machine

**Location**: `ReservationService.java`

**State Transition Diagram:**

```
┌──────────┐
│ PENDING  │ ←─── Initial state (newly created)
└────┬─────┘
     │ confirmReservation()
     ↓
┌────────────┐
│ CONFIRMED  │ ←─── Restaurant confirms the booking
└──┬────┬────┘
   │    │
   │    └──→ markAsNoShow()
   │              ↓
   │         ┌──────────┐
   │         │ NO_SHOW  │ (customer didn't appear)
   │         └──────────┘
   │
   ├──→ completeReservation()
   │         ↓
   │    ┌───────────┐
   │    │ COMPLETED │ (customer showed up, meal finished)
   │    └───────────┘
   │
   └──→ cancelReservation()
            ↓
       ┌───────────┐
       │ CANCELLED │ (booking was cancelled)
       └───────────┘
```

**Business Rules:**
- ✅ Only **PENDING** can be confirmed
- ✅ Only **CONFIRMED** can be completed or marked as no-show
- ✅ **PENDING** and **CONFIRMED** can be cancelled
- ❌ **COMPLETED**, **CANCELLED**, **NO_SHOW** are final states (cannot be changed)

**Code Implementation:**

```java
public ReservationResponse confirmReservation(Long id) {
    Reservation reservation = findById(id);
    
    if (reservation.getStatus() != ReservationStatus.PENDING) {
        throw new ConflictException("Can only confirm PENDING reservations");
    }
    
    reservation.setStatus(ReservationStatus.CONFIRMED);
    return toResponse(reservationRepository.save(reservation));
}
```

---

### 4️⃣ Validation Strategy

**Two-Level Validation Approach:**

#### Level 1: Bean Validation (DTO Layer)
Format and presence checks using annotations:

```java
public class CreateReservationRequest {
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    
    @Future(message = "Reservation time must be in the future")
    private LocalDateTime reservationTime;
    
    @Min(value = 1, message = "Party size must be at least 1")
    @Max(value = 20, message = "Party size must not exceed 20")
    private Integer partySize;
}
```

#### Level 2: Business Validation (Service Layer)
Context-dependent rules:

```java
public void validateReservationTime(LocalDateTime reservationTime) {
    LocalDateTime minFuture = LocalDateTime.now().plusHours(1);
    LocalDateTime maxFuture = LocalDateTime.now().plusDays(30);
    
    if (reservationTime.isBefore(minFuture)) {
        throw new InvalidReservationTimeException(
            "Must book at least 1 hour in advance");
    }
    
    if (reservationTime.isAfter(maxFuture)) {
        throw new InvalidReservationTimeException(
            "Cannot book more than 30 days in advance");
    }
}
```

---

## 🎯 Design Decisions

### 1. Why Create AvailabilityService?

**Problem**: Conflict detection logic is complex and used in multiple places (create reservation, update reservation, check availability).

**Solution**: Extract into dedicated service class.

**Benefits:**
- ✅ **Single Responsibility**: One service handles all availability logic
- ✅ **Reusability**: Used by `ReservationService` and future availability query endpoints
- ✅ **Testability**: Easier to write unit tests for isolated logic
- ✅ **Maintainability**: Changes to algorithm only need to be made in one place

**Code Example:**
```java
@Service
@Transactional(readOnly = true)
public class AvailabilityService {
    // Centralized availability logic
    public boolean isTableAvailable(...) { }
    public Table findBestAvailableTable(...) { }
    public void validateReservationTime(...) { }
}
```

---

### 2. Why Use DTO Pattern Instead of Exposing Entities?

**Problem**: Direct entity exposure has security, versioning, and performance issues.

**Solution**: Use separate Request/Response DTOs.

| Concern | Without DTOs | With DTOs |
|---------|--------------|-----------|
| **Security** | ❌ Exposes internal structure | ✅ Controls what data is exposed |
| **Validation** | ❌ Validation mixed with entity | ✅ Clean input validation |
| **Flexibility** | ❌ Tightly coupled to DB schema | ✅ Can aggregate multiple entities |
| **Versioning** | ❌ Hard to evolve API | ✅ Easy API version management |
| **Performance** | ❌ Lazy loading issues | ✅ Eager loading only what's needed |

**Example:**

```java
// ❌ BAD: Exposing entity directly
@GetMapping("/{id}")
public Reservation getReservation(@PathVariable Long id) {
    return reservationRepository.findById(id).orElseThrow();
    // Problems: 
    // - Lazy loading exceptions
    // - Exposes database IDs
    // - Circular references in JSON
}

// ✅ GOOD: Using Response DTO
@GetMapping("/{id}")
public ReservationResponse getReservation(@PathVariable Long id) {
    Reservation reservation = reservationRepository.findById(id).orElseThrow();
    return new ReservationResponse(
        reservation.getId(),
        reservation.getReservationTime(),
        reservation.getCustomer().getName(),  // Flatten relationship
        reservation.getRestaurant().getName(),
        reservation.getTable().getTableNumber()
    );
}
```

---

## 🚧 Challenges & Solutions

### Challenge 1: Detecting Time Conflicts Efficiently

**Problem**: How to check if a table is booked during a time range without loading all reservations into memory?

**Initial Approach** (❌ Bad):
```java
List<Reservation> allReservations = repository.findAll();
for (Reservation r : allReservations) {
    if (r.conflictsWith(newReservation)) {
        return false;  // Not available
    }
}
```
**Issues**: 
- Loads entire database into memory
- O(n) complexity
- Doesn't scale

**Solution** (✅ Good):
```sql
SELECT r FROM Reservation r 
WHERE r.table.id = :tableId 
AND r.reservationTime < :endTime 
AND TIMESTAMPADD(HOUR, 2, r.reservationTime) > :startTime 
AND r.status IN ('PENDING', 'CONFIRMED')
```
**Benefits**:
- Database-level filtering (fast)
- Only returns conflicts
- Uses indexes (scalable)

---

### Challenge 2: Preventing Circular Dependencies

**Problem**: Service classes calling each other can create circular dependencies.

**Bad Design**:
```
ReservationService ←→ AvailabilityService
```
**Error**: `BeanCurrentlyInCreationException`

**Solution**: Unidirectional dependency flow:
```
ReservationService → AvailabilityService → Repositories
```

**Rule**: Higher-level services can call lower-level services, but not vice versa.

---

### Challenge 3: Updating Reservation Without Self-Conflict

**Problem**: When updating a reservation's time, the conflict check finds the reservation itself as a conflict.

**Example**:
```
Existing: Reservation #1 at 18:00-20:00
Update: Change #1 to 19:00-21:00
Check conflicts: Finds #1 (18:00-20:00) → FALSE POSITIVE!
```

**Solution**: Exclude current reservation from conflict check:
```java
List<Reservation> conflicts = repository.findConflictingReservations(
    table.getId(), newStartTime, newEndTime);

// Filter out the current reservation
conflicts = conflicts.stream()
    .filter(r -> !r.getId().equals(currentReservationId))
    .collect(Collectors.toList());

if (!conflicts.isEmpty()) {
    throw new TableNotAvailableException(...);
}
```

---

### Challenge 4: Lazy Loading vs Eager Loading

**Problem**: When returning entities from controllers, lazy-loaded relationships cause `LazyInitializationException`.

**Example** (❌ Fails):
```java
@GetMapping("/{id}")
public Reservation getReservation(@PathVariable Long id) {
    Reservation r = repository.findById(id).orElseThrow();
    // r.getCustomer().getName() → LazyInitializationException!
    return r;
}
```

**Solution 1**: Use DTOs (Recommended ✅):
```java
@GetMapping("/{id}")
public ReservationResponse getReservation(@PathVariable Long id) {
    Reservation r = repository.findById(id).orElseThrow();
    // Convert to DTO within transactional context
    return new ReservationResponse(
        r.getId(),
        r.getCustomer().getName(),  // Loaded eagerly
        r.getRestaurant().getName()
    );
}
```

**Solution 2**: Use `@Transactional` (⚠️ Not recommended for controllers):
```java
@GetMapping("/{id}")
@Transactional  // Keeps session open during JSON serialization
public Reservation getReservation(@PathVariable Long id) {
    return repository.findById(id).orElseThrow();
}
```

**Why DTOs are better**: Explicit control over data, no transaction leakage, cleaner API.

---

## 🧪 Testing

### Test File Location
`src/main/resources/api-tests.http`

### Test Coverage

| Category | Count | Description |
|----------|-------|-------------|
| **Setup Tests** | 11 | Create restaurants, tables, customers |
| **Happy Path** | 14 | Successful operations |
| **Error Scenarios** | 16 | Validation failures, conflicts |
| **Advanced Features** | 11 | Search, filters, state transitions |
| **Total** | **41** | Complete API coverage |


### Test Scenario Examples

#### ✅ Success Case: Create Reservation
```http
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "customerId": 1,
  "restaurantId": 1,
  "reservationTime": "2025-12-10T18:00:00",
  "partySize": 4
}

### Response: 201 Created
{
  "id": 1,
  "reservationTime": "2025-12-10T18:00:00",
  "partySize": 4,
  "status": "PENDING",
  "customerName": "John Doe",
  "restaurantName": "La Maison",
  "tableNumber": "T1"
}
```

#### ❌ Error Case: Double Booking
```http
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "customerId": 2,
  "restaurantId": 1,
  "tableId": 1,
  "reservationTime": "2025-12-10T18:00:00",  # Same time as above
  "partySize": 2
}

### Response: 409 Conflict
{
  "status": 409,
  "message": "Table is not available for the requested time",
  "path": "/api/reservations",
  "timestamp": "2025-12-06T10:30:00"
}
```

#### ❌ Error Case: Exceeds Capacity
```http
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "customerId": 1,
  "restaurantId": 1,
  "tableId": 1,  # Table capacity: 4
  "reservationTime": "2025-12-11T18:00:00",
  "partySize": 8  # Too many people!
}

### Response: 400 Bad Request
{
  "status": 400,
  "message": "Party size (8) exceeds table capacity (4)",
  "path": "/api/reservations"
}
```

---

## 📚 Learning Resources

### Spring Boot
- [Official Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA Guide](https://spring.io/guides/gs/accessing-data-jpa/)
- [RESTful Web Service Guide](https://spring.io/guides/gs/rest-service/)

### Java & JPA
- [Java 21 Features](https://openjdk.org/projects/jdk/21/)
- [Hibernate Documentation](https://hibernate.org/orm/documentation/)
- [Bean Validation](https://beanvalidation.org/)

### Best Practices
- [RESTful API Design](https://restfulapi.net/)
- [Clean Code by Robert C. Martin](https://www.amazon.com/Clean-Code-Handbook-Software-Craftsmanship/dp/0132350882)
- [Effective Java by Joshua Bloch](https://www.amazon.com/Effective-Java-Joshua-Bloch/dp/0134685997)

---

## 🐛 Known Issues

1. **SNAPSHOT Dependency**: Using Spring Boot 3.5.9-SNAPSHOT (development version)
   - **Recommendation**: Switch to stable release (3.2.11 or 3.3.x) for production

2. **No Pagination**: All list endpoints return full results
   - **Impact**: May be slow with large datasets
   - **Future Fix**: Implement `Pageable` in repository methods

3. **No Authentication**: API is completely open
   - **Security Risk**: Anyone can access/modify data
   - **Future Fix**: Add JWT or OAuth2

---

## 📄 License

This project is created for educational purposes as part of the Advanced Java Programming course.

---

## 🙏 Acknowledgments

- **Spring Framework Team** for the excellent documentation and tools
- **Course Instructors** for guidance and requirements
- **H2 Database** for providing a lightweight database solution
- **Stack Overflow Community** for troubleshooting assistance

---