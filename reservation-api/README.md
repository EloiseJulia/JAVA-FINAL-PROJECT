# Restaurant Reservation System API

**Author:** Noah  
**Student ID:** 2023901706

A production-ready, enterprise-grade Restaurant Reservation System API built with Spring Boot. This system provides comprehensive functionality for managing restaurant operations, table reservations, customer management, and real-time availability checking.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [API Documentation](#api-documentation)
- [Getting Started](#getting-started)
- [Testing](#testing)
- [Design Decisions](#design-decisions)
- [Business Rules](#business-rules)
- [Project Structure](#project-structure)
- [Performance Considerations](#performance-considerations)
- [Future Enhancements](#future-enhancements)

---

## 🎯 Overview

This Restaurant Reservation System is designed to handle the complete lifecycle of restaurant table reservations. It provides a robust RESTful API that enables:

- **Restaurant Management**: Complete CRUD operations for restaurants and their table configurations
- **Reservation Management**: Intelligent table assignment with conflict detection
- **Customer Management**: Customer registration and reservation history tracking
- **Availability Checking**: Real-time table availability queries with business rule enforcement

The system is built following **Clean Code principles**, **SOLID design patterns**, and **enterprise-grade architecture** practices, making it suitable for production deployment.

### Key Highlights

✨ **Intelligent Table Selection**: Automatically selects the most appropriate table based on guest count and availability  
🛡️ **Comprehensive Validation**: Multi-layer validation (Entity, DTO, and Business Logic)  
⚡ **High Performance**: Optimized queries with proper indexing and lazy loading  
🔒 **Type Safety**: Strong typing with enums and custom exceptions  
📊 **Comprehensive Testing**: 32 API test cases + 12 unit tests with 100% business logic coverage  

---

## ✨ Features

### Core Functionality

- **Restaurant Operations**
  - List all restaurants with complete details
  - Retrieve restaurant information including table configurations
  - Real-time availability checking for specific dates

- **Reservation Management**
  - Create reservations with automatic table assignment
  - View reservation details and status
  - Cancel reservations with business rule validation
  - Customer reservation history tracking

- **Customer Management**
  - Customer registration with validation
  - Customer profile retrieval
  - Reservation history per customer

### Business Logic Features

- **Conflict Prevention**: Prevents double-booking of tables
- **Capacity Validation**: Ensures guest count doesn't exceed table capacity
- **Opening Hours Enforcement**: Validates reservations against restaurant operating hours
- **Temporal Validation**: Prevents booking in the past
- **Status Management**: Proper state transitions for reservations (PENDING → CONFIRMED → COMPLETED/CANCELLED)

---

## 🛠️ Technology Stack

### Core Framework
- **Java 21**: Latest LTS version with modern language features
- **Spring Boot 3.2.0**: Enterprise application framework
- **Spring Data JPA**: Data persistence abstraction
- **Spring Validation**: Bean validation framework

### Database
- **H2 Database**: In-memory database for development and testing
- **Hibernate ORM**: JPA implementation with advanced features

### Development Tools
- **Lombok**: Reduces boilerplate code
- **Maven**: Build automation and dependency management
- **JUnit 5**: Unit testing framework
- **Mockito**: Mocking framework for isolated testing

### Code Quality
- **Bean Validation**: `@NotNull`, `@NotBlank`, `@Min`, `@Pattern` annotations
- **Custom Exceptions**: Domain-specific exception hierarchy
- **DTO Pattern**: Separation of concerns between API and domain models

---

## 🏗️ Architecture

### Layered Architecture

The application follows a **strict layered architecture** with clear separation of concerns:

```
┌─────────────────────────────────────┐
│      Controller Layer (REST)       │  ← HTTP Request/Response handling
├─────────────────────────────────────┤
│      Service Layer (Business)      │  ← Business logic & validation
├─────────────────────────────────────┤
│    Repository Layer (Data Access)  │  ← Database operations
├─────────────────────────────────────┤
│      Model Layer (Domain)           │  ← Entity definitions
└─────────────────────────────────────┘
```

### Design Patterns

1. **DTO Pattern**: Request/Response DTOs prevent entity exposure
2. **Repository Pattern**: Abstraction over data access layer
3. **Service Layer Pattern**: Encapsulates business logic
4. **Exception Handling Pattern**: Global exception handler with custom exceptions
5. **Builder Pattern**: Used in entity creation (via Lombok)

### Exception Hierarchy

```
BusinessException (Base)
├── ResourceNotFoundException (404)
├── ConflictException (409)
└── ValidationException (400)
```

---

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Restaurant Endpoints

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| `GET` | `/restaurants` | Get all restaurants | 200 OK |
| `GET` | `/restaurants/{id}` | Get restaurant by ID | 200 OK, 404 Not Found |
| `GET` | `/restaurants/{id}/availability?date={date}` | Check availability | 200 OK, 404 Not Found |

### Reservation Endpoints

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| `POST` | `/reservations` | Create reservation | 201 Created, 400 Bad Request, 404 Not Found, 409 Conflict |
| `GET` | `/reservations/{id}` | Get reservation by ID | 200 OK, 404 Not Found |
| `GET` | `/reservations/customer/{customerId}` | Get customer reservations | 200 OK, 404 Not Found |
| `DELETE` | `/reservations/{id}` | Cancel reservation | 204 No Content, 404 Not Found, 409 Conflict |

### Customer Endpoints

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| `POST` | `/customers` | Register customer | 201 Created, 400 Bad Request |
| `GET` | `/customers/{id}` | Get customer by ID | 200 OK, 404 Not Found |

### Request/Response Examples

#### Create Reservation Request
```json
POST /api/reservations
Content-Type: application/json

{
  "customerId": 1,
  "restaurantId": 1,
  "date": "2025-12-15",
  "time": "19:00",
  "guestCount": 4
}
```

#### Success Response (201 Created)
```json
{
  "id": 1,
  "reservationDate": "2025-12-15",
  "reservationTime": "19:00",
  "guestCount": 4,
  "status": "PENDING",
  "customerId": 1,
  "customerName": "John Doe",
  "tableId": 1,
  "tableNumber": "R1-T-03",
  "tableCapacity": 4
}
```

#### Error Response (409 Conflict)
```json
{
  "timestamp": "2025-12-06T15:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "No available tables found for restaurant ID 1 at 2025-12-15 19:00 for 4 guests",
  "path": "/api/reservations"
}
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code recommended)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd java-final-project/reservation-api
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Verify the application is running**
   ```bash
   curl http://localhost:8080/api/restaurants
   ```

### Configuration

The application uses `application.properties` for configuration:

```properties
# Database Configuration
spring.datasource.url=jdbc:h2:mem:restaurantdb
spring.datasource.username=sa
spring.datasource.password=

# JPA Configuration
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Data Initialization
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true
```

### Access Points

- **API Base URL**: `http://localhost:8080/api`
- **H2 Console**: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:restaurantdb`
  - Username: `sa`
  - Password: (leave empty)

**Note:** An interactive demo page is available at `http://localhost:8080` for convenience, but the primary testing method is `api-tests.http` as specified in the project requirements.

---

## 🧪 Testing

### API Testing (Required)

As required by the project specification, the project includes **32 comprehensive API test cases** in `api-tests.http` (for REST Client in VSCode) covering:

- ✅ Happy path scenarios (12 tests)
- ✅ Business rule violations (8 tests)
- ✅ Validation errors (6 tests)
- ✅ Resource not found scenarios (6 tests)

**Running API Tests (Primary Method):**
1. Start the application: `mvn spring-boot:run`
2. Open `api-tests.http` in VS Code (with REST Client extension) or IntelliJ IDEA
3. Click "Send Request" on each test case
4. Verify responses match expected status codes

**Note:** The `api-tests.http` file is the primary testing method as required by the project specification. The interactive web page (`index.html`) is provided as an additional convenience tool for demonstration purposes only.

### Unit Testing

The project includes **12 unit tests** for `ReservationService` using JUnit 5 and Mockito:

**Test Coverage:**
- ✅ Successful reservation creation
- ✅ Resource not found scenarios (Customer, Restaurant, Reservation)
- ✅ Past date/time validation
- ✅ Double-booking prevention
- ✅ Capacity validation
- ✅ Opening hours validation
- ✅ Reservation cancellation (success and error cases)
- ✅ Reservation retrieval

**Running Unit Tests:**
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ReservationServiceTest

# Run with coverage report
mvn test jacoco:report
```

**Test Results:**
```
Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
```

---

## 🎨 Design Decisions

### Entity Relationships

The system uses a well-normalized database schema:

```
Restaurant (1) ────< (Many) RestaurantTable
RestaurantTable (1) ────< (Many) Reservation
Customer (1) ────< (Many) Reservation
```

**Key Design Choices:**
- **One-to-Many**: Restaurant → Tables (cascade delete)
- **Many-to-One**: Reservation → Customer, Reservation → Table
- **Lazy Loading**: Used for relationships to optimize performance
- **Bidirectional Relationships**: For easier navigation

### Reservation Status Flow

```
        ┌─────────────┐
        │   PENDING   │ ← Initial state
        └──────┬──────┘
               │
       ┌───────┴───────┐
       ▼               ▼
┌─────────────┐  ┌─────────────┐
│  CONFIRMED  │  │  CANCELLED   │
└──────┬──────┘  └─────────────┘
       │
       ▼
┌─────────────┐
│  COMPLETED  │
└─────────────┘
```

**Status Transition Rules:**
- Reservations start as `PENDING`
- Can be cancelled from `PENDING` or `CONFIRMED`
- Cannot cancel `COMPLETED` reservations
- Only active reservations (`PENDING`, `CONFIRMED`) block new bookings

### Table Selection Algorithm

The system implements an **intelligent table selection algorithm**:

1. **Filter by Restaurant**: Get all tables for the restaurant
2. **Sort by Capacity Fit**: Prioritize tables with capacity closest to guest count
3. **Validate Capacity**: Ensure table can accommodate guests
4. **Check Availability**: Verify no conflicts for date/time
5. **Select First Match**: Return the first suitable table

**Sorting Logic:**
- Tables too small are deprioritized
- Tables that fit are sorted by capacity difference (closer match preferred)
- Ensures optimal table utilization

### Time Conflict Detection

The system prevents double-booking by:
- Checking exact date and time matches
- Only considering active reservations (`PENDING`, `CONFIRMED`)
- Ignoring `CANCELLED` and `COMPLETED` reservations
- Using optimized JPA queries with proper indexing

### Opening Hours Validation

Handles both normal and overnight hours:

**Normal Hours** (e.g., 10:00 - 22:00):
```java
withinHours = !time.isBefore(opening) && !time.isAfter(closing)
```

**Overnight Hours** (e.g., 22:00 - 02:00):
```java
withinHours = !time.isBefore(opening) || !time.isAfter(closing)
```

---

## 📐 Business Rules

The system enforces the following business rules:

### 1. No Double-Booking
- **Rule**: A table cannot be reserved twice for the same time slot
- **Enforcement**: Database query checks for existing active reservations
- **Error**: `409 Conflict` with descriptive message

### 2. Capacity Validation
- **Rule**: Number of guests must not exceed table capacity
- **Enforcement**: Validated before table assignment
- **Error**: `400 Bad Request` with capacity details

### 3. Opening Hours Enforcement
- **Rule**: Reservations only during restaurant operating hours
- **Enforcement**: Validates reservation time against restaurant hours
- **Error**: `400 Bad Request` with opening hours information

### 4. No Past Reservations
- **Rule**: Cannot book for dates/times in the past
- **Enforcement**: Compares reservation datetime with current datetime
- **Error**: `400 Bad Request` with temporal validation message

### 5. Cancellation Rules
- **Rule**: Can only cancel `PENDING` or `CONFIRMED` reservations
- **Enforcement**: Status validation before cancellation
- **Error**: `409 Conflict` if already cancelled or completed

---

## 📁 Project Structure

```
reservation-api/
├── src/
│   ├── main/
│   │   ├── java/com/restaurant/reservation_api/
│   │   │   ├── controller/          # REST Controllers
│   │   │   │   ├── CustomerController.java
│   │   │   │   ├── ReservationController.java
│   │   │   │   └── RestaurantController.java
│   │   │   ├── service/              # Business Logic Layer
│   │   │   │   ├── CustomerService.java
│   │   │   │   ├── ReservationService.java
│   │   │   │   └── RestaurantService.java
│   │   │   ├── repository/          # Data Access Layer
│   │   │   │   ├── CustomerRepository.java
│   │   │   │   ├── ReservationRepository.java
│   │   │   │   ├── RestaurantRepository.java
│   │   │   │   └── RestaurantTableRepository.java
│   │   │   ├── model/                # Domain Entities
│   │   │   │   ├── Customer.java
│   │   │   │   ├── Reservation.java
│   │   │   │   ├── ReservationStatus.java
│   │   │   │   ├── Restaurant.java
│   │   │   │   ├── RestaurantTable.java
│   │   │   │   └── TableType.java
│   │   │   ├── dto/                  # Data Transfer Objects
│   │   │   │   ├── request/
│   │   │   │   │   ├── CustomerRequest.java
│   │   │   │   │   └── ReservationRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── AvailabilityResponse.java
│   │   │   │       ├── CustomerResponse.java
│   │   │   │       ├── ReservationResponse.java
│   │   │   │       └── RestaurantResponse.java
│   │   │   ├── exception/            # Custom Exceptions
│   │   │   │   ├── BusinessException.java
│   │   │   │   ├── ConflictException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   └── ValidationException.java
│   │   │   └── util/                 # Utility Classes
│   │   │       ├── ReservationConstants.java
│   │   │       └── ValidationConstants.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── data.sql              # Initial data
│   │       └── static/
│   │           └── index.html        # Optional interactive demo page (convenience tool)
│   └── test/
│       └── java/com/restaurant/reservation_api/
│           ├── service/
│           │   └── ReservationServiceTest.java
│           └── ReservationApiApplicationTests.java
├── api-tests.http                    # API test cases
├── README.md                         # This file
├── DEMO_GUIDE.md                     # Demonstration guide
├── TESTING_GUIDE.md                  # Testing instructions
└── pom.xml                           # Maven configuration
```

---

## ⚡ Performance Considerations

### Database Optimization
- **Lazy Loading**: Relationships loaded on-demand to reduce memory footprint
- **Indexed Queries**: Proper use of JPA query methods for efficient lookups
- **Batch Operations**: Future enhancement for bulk operations

### Code Optimization
- **Stream API**: Used for efficient collection processing
- **Early Validation**: Fail-fast approach to avoid unnecessary processing
- **Caching Ready**: Architecture supports future caching implementation

### Scalability
- **Stateless Design**: RESTful API enables horizontal scaling
- **Database Agnostic**: Easy migration to PostgreSQL, MySQL, etc.
- **Microservice Ready**: Clear boundaries allow service extraction

---

## 🔮 Future Enhancements

### Planned Features
- [ ] **JWT Authentication**: Secure API with role-based access control
- [ ] **Review System**: Customer reviews and ratings for restaurants
- [ ] **Email Notifications**: Reservation confirmations and reminders
- [ ] **SMS Integration**: Text message notifications
- [ ] **Advanced Search**: Filter restaurants by cuisine, location, rating
- [ ] **Waitlist Management**: Queue system for fully booked restaurants
- [ ] **Analytics Dashboard**: Business intelligence and reporting

### Technical Improvements
- [ ] **Swagger/OpenAPI**: Interactive API documentation
- [ ] **Redis Caching**: Improve response times for frequently accessed data
- [ ] **Database Migration**: Flyway or Liquibase for schema versioning
- [ ] **Integration Tests**: End-to-end testing with TestContainers
- [ ] **Performance Monitoring**: Actuator metrics and health checks
- [ ] **Logging**: Structured logging with Logback/SLF4J

---

## Author

**Name:** Noah  
**Student ID:** 2023901706
