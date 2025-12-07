# Restaurant Reservation System - Restaurant Reservation API 🍽️

**Project Name:** Restaurant Reservation API  
**Tech Stack:** Spring Boot 3.2.0 + Java 21 + Spring Data JPA + H2 Database  
**Author:** [Your Name]  
**Student ID:** [Your Student ID]

---

## 📋 Project Description

The Restaurant Reservation System is a RESTful API built with Spring Boot for managing restaurant reservation business. The system supports restaurant information queries, customer registration, table management, and reservation creation, while enforcing core business rules to ensure reservation validity and consistency.

### Core Features

- **Restaurant Management** - View restaurant information, view restaurant table list, check available time slots
- **Customer Management** - Customer registration, view customer profile, view reservation history
- **Reservation Management** - Create reservations, view reservation details, cancel reservations

### Business Rules

The system enforces the following business rules:

1. **No Double-Booking** - The same table cannot be reserved twice for the same time slot
2. **Capacity Check** - Number of guests must not exceed table capacity
3. **Opening Hours** - Reservations can only be accepted during restaurant opening hours
4. **Time Validation** - Cannot make reservations for past dates/times
5. **Cancellation Rules** - Can only cancel reservations with PENDING or CONFIRMED status

---

## 🚀 How to Run

### Prerequisites

- Java 21 or higher
- Maven 3.6+
- IDE (IntelliJ IDEA or Eclipse recommended)

### Running Steps

1. **Clone the Repository**

```bash
git clone [repository-url]
cd java-final-project
```

2. **Compile the Project**

```bash
mvn clean compile
```

3. **Run the Application**

```bash
mvn spring-boot:run
```

or

```bash
java -jar target/reservation-api-0.0.1-SNAPSHOT.jar
```

4. **Access the Application**

- API Base URL: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:restaurantdb`
  - Username: `sa`
  - Password: (empty)

### Running Tests

Use VSCode REST Client extension or Postman to execute test cases in the `api-tests.http` file.

---

## 📡 API Endpoints Documentation

### Restaurant Endpoints

#### Get All Restaurants
```
GET /api/restaurants
```
**Response:** 200 OK
```json
[
  {
    "id": 1,
    "name": "Delicious Restaurant",
    "address": "123 Main Street, Beijing",
    "phone": "010-12345678",
    "openingTime": "12:00",
    "closingTime": "22:00",
    "tables": [...]
  }
]
```

#### Get Restaurant Details
```
GET /api/restaurants/{id}
```
**Response:** 200 OK

#### Get Restaurant Tables
```
GET /api/restaurants/{id}/tables
```
**Response:** 200 OK
```json
[
  {
    "id": 1,
    "tableNumber": "T01",
    "capacity": 4
  }
]
```

#### Check Availability
```
GET /api/restaurants/{id}/availability?date=2025-12-10
```
**Parameters:**
- `date` (query parameter) - Date in format: yyyy-MM-dd

**Response:** 200 OK
```json
["12:00", "14:00", "16:00", "18:00", "20:00"]
```

### Customer Endpoints

#### Register Customer
```
POST /api/customers
Content-Type: application/json
```
**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "13800138000"
}
```
**Response:** 201 Created

#### Get Customer Profile
```
GET /api/customers/{id}
```
**Response:** 200 OK

#### Get Customer Reservation History
```
GET /api/customers/{id}/reservations
```
**Response:** 200 OK

### Reservation Endpoints

#### Create Reservation
```
POST /api/reservations
Content-Type: application/json
```
**Request Body:**
```json
{
  "restaurantId": 1,
  "tableId": 1,
  "customerId": 1,
  "reservationDate": "2025-12-10",
  "reservationTime": "18:00",
  "numberOfGuests": 4
}
```
**Response:** 201 Created

#### Get Reservation Details
```
GET /api/reservations/{id}
```
**Response:** 200 OK

#### Cancel Reservation
```
DELETE /api/reservations/{id}
```
**Response:** 200 OK

---

## 🏗️ Design Decisions

### Architecture Design

The system adopts a classic three-layer architecture:

1. **Controller Layer** - Handles HTTP requests and responses
2. **Service Layer** - Implements business logic and rule validation
3. **Repository Layer** - Data access and persistence

### Entity Relationship Design

```
Restaurant (1) ──── (N) Table (1) ──── (N) Reservation (N) ──── (1) Customer
```

- One restaurant has multiple tables
- One table belongs to one restaurant
- One table can have multiple reservations
- One reservation belongs to one table and one customer
- One customer can have multiple reservations

### Time Slot Design

- Each reservation occupies a **2-hour** time slot (DEFAULT_TIME_SLOT_DURATION_HOURS)
- Available time slots start from restaurant opening time, every 2 hours
- Time slot conflict detection uses time overlap algorithm

### DTO Pattern

- Use DTOs (Data Transfer Objects) to separate API interface from entity model
- Request DTOs contain validation annotations, validated at Controller layer
- Response DTOs only contain information needed by clients
- Use DtoMapper utility class for conversion between Entity and DTO

### Exception Handling

- Custom exception class hierarchy: BusinessException → specific exception classes
- Use @RestControllerAdvice for global exception handling
- Unified error response format (ErrorResponse)
- Appropriate HTTP status code mapping

### Validation Strategy

- Request DTOs use Bean Validation annotations (@NotNull, @NotBlank, @Email, etc.)
- Service layer performs business rule validation
- Use custom exceptions to clarify error types

---

## 🎯 Challenges and Solutions

### Challenge 1: Time Slot Conflict Detection

**Problem:** How to accurately detect if two reservations' time slots conflict?

**Solution:**
- Use time slot overlap algorithm: Two time slots (start1, end1) and (start2, end2) conflict if:
  ```java
  start1.isBefore(end2) && start2.isBefore(end1)
  ```
- Query active reservations (excluding cancelled ones) at Repository layer, perform conflict check at Service layer

### Challenge 2: Availability Checking Logic

**Problem:** How to efficiently check available time slots for a restaurant on a specific date?

**Solution:**
- Generate time slots every 2 hours starting from opening time
- For each time slot, check if at least one table has no conflicting reservations in that time slot
- Use Repository's custom query method `findActiveReservationsByTableAndDate` to improve query efficiency

### Challenge 3: Business Rule Validation Order

**Problem:** Creating a reservation requires validating multiple business rules. How to organize validation logic?

**Solution:**
- Extract each validation rule as an independent private method
- Validate in logical order: resource existence → relationships → business rules → conflict check
- Throw appropriate exception immediately when each validation fails

### Challenge 4: Method Length Control

**Problem:** Clean Code requires methods to be no more than 25 lines (35 max). How to implement complex business logic?

**Solution:**
- Split complex logic into multiple private methods
- Each method has single responsibility with clear naming
- For example: `createReservation` method calls multiple validation methods, each validation method is no more than 15 lines

### Challenge 5: Entity Class Naming Conflict

**Problem:** Table entity class name conflicts with JPA's @Table annotation.

**Solution:**
- Use fully qualified name `@jakarta.persistence.Table` to avoid conflict
- Keep entity class name clear and understandable (Table is more concise than DiningTable)

---

## 📦 Project Structure

```
src/main/java/com/restaurant/
├── controller/          # Controller layer
│   ├── RestaurantController.java
│   ├── CustomerController.java
│   └── ReservationController.java
├── service/             # Service layer
│   ├── RestaurantService.java
│   ├── RestaurantServiceImpl.java
│   ├── CustomerService.java
│   ├── CustomerServiceImpl.java
│   ├── ReservationService.java
│   └── ReservationServiceImpl.java
├── repository/          # Data access layer
│   ├── RestaurantRepository.java
│   ├── CustomerRepository.java
│   ├── TableRepository.java
│   └── ReservationRepository.java
├── model/               # Entity classes
│   ├── Restaurant.java
│   ├── Table.java
│   ├── Reservation.java
│   ├── Customer.java
│   └── ReservationStatus.java
├── dto/                 # Data Transfer Objects
│   ├── request/
│   │   ├── CreateRestaurantRequest.java
│   │   ├── CreateCustomerRequest.java
│   │   └── CreateReservationRequest.java
│   ├── response/
│   │   ├── RestaurantResponse.java
│   │   ├── CustomerResponse.java
│   │   ├── ReservationResponse.java
│   │   └── ErrorResponse.java
│   └── mapper/
│       └── DtoMapper.java
├── exception/           # Custom exceptions
│   ├── BusinessException.java
│   ├── ResourceNotFoundException.java
│   ├── ConflictException.java
│   └── ValidationException.java
├── config/              # Configuration classes
│   └── GlobalExceptionHandler.java
├── util/                # Utility classes
│   └── Constants.java
└── Application.java     # Main application class
```

---

## 🧪 Testing

The project includes a comprehensive API test file `api-tests.http`, covering:

- ✅ Happy path scenarios (11 test cases)
- ✅ Business rule violation tests (6 test cases)
- ✅ Input validation tests (6 test cases)
- ✅ Resource not found tests (6 test cases)
- ✅ Boundary condition tests (4 test cases)
- ✅ Comprehensive scenario tests (3+ test cases)

**Total: 36+ test cases**

Execute the test file using VSCode REST Client extension or import into Postman.

---

## 📝 Code Quality

The project strictly follows Clean Code principles:

- ✅ Method length ≤ 25 lines (35 max in exceptional cases)
- ✅ No magic numbers (using Constants class)
- ✅ No code duplication (DRY principle)
- ✅ Meaningful naming
- ✅ Single Responsibility Principle
- ✅ Proper encapsulation (all fields private)
- ✅ DTOs use Record type (immutable)

---

## 🔧 Tech Stack Details

- **Spring Boot 3.2.0** - Application framework
- **Java 21** - Programming language
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database (development environment)
- **Spring Validation** - Input validation
- **Jackson** - JSON serialization/deserialization

---

## 📄 License

This project is a course assignment project.

---

## 👨‍💻 Development Log

### Commit History

1. **Initial Spring Boot project setup** - Project initialization and configuration
2. **Add Customer and Restaurant entities** - Create entity classes
3. **Add Table and Reservation entities** - Complete entity relationships
4. **Add repository interfaces** - Repository layer implementation
5. **Add DTOs and mapper utility** - DTOs and mapping utilities
6. **Add custom exceptions and GlobalExceptionHandler** - Exception handling
7. **Implement CustomerService and RestaurantService** - Service layer implementation
8. **Implement ReservationService** - Core business logic
9. **Add RestaurantController and CustomerController** - Controller layer
10. **Add ReservationController** - Complete API endpoints
11. **Add comprehensive API tests** - Test cases
12. **Add complete README documentation** - Documentation and optimization

---

**Enjoy using! 🍀**
