# 🍽️ Restaurant Reservation System API

**A production-ready RESTful API for managing restaurant table reservations**

---

## 📋 Student Information

| Field               | Value                                |
| ------------------- | ------------------------------------ |
| **Name**            | Marco                                |
| **Student ID**      | 2023903114                           |
| **Course**          | Java Programming (OOP) - Spring Boot |
| **Instructor**      | Prof. Baptiste Dupuis                |
| **Submission Date** | December 7, 2025                     |

---

## 🎯 Project Overview

This is a **real-world restaurant reservation API** similar to OpenTable, TheFork, or Resy. The system handles:

- 🏪 **Restaurant Management** - Multiple restaurants with operating hours
- 🪑 **Table Management** - Dynamic table configurations with capacity limits
- 👥 **Customer Management** - Customer registration and profile management
- 📅 **Reservation System** - Complete booking lifecycle with status tracking
- ⚡ **Smart Availability** - Real-time table availability checking
- 🛡️ **Business Rule Enforcement** - Comprehensive validation logic

### Key Problem Solved

Customers can browse restaurants, check availability, and make reservations without double-booking or violating business constraints. Restaurant owners can manage tables and track bookings efficiently.

---

## ✨ Core Features

### 1. Restaurant Management
- Create and manage multiple restaurants
- Set operating hours (opening/closing times)
- Add detailed descriptions and contact information
- View all restaurants with their table configurations

### 2. Table Management
- Add tables with specific capacities
- Organize tables by restaurant
- Track table status and availability
- Support different table sizes for flexible seating

### 3. Customer Management
- User registration with email validation
- Customer profile management
- Reservation history tracking
- Contact information storage

### 4. Reservation System
- Create reservations with conflict detection
- Confirm, complete, or cancel reservations
- Track reservation status throughout lifecycle
- Support special requests or notes

### 5. Advanced Availability
- Check real-time table availability
- Filter by date, time, and party size
- Prevent overlapping bookings
- Respect restaurant operating hours

---

## 🛡️ Business Rules (Strictly Enforced)

| Rule                     | Status | Details                                                           |
| ------------------------ | ------ | ----------------------------------------------------------------- |
| **No Double-booking**    | ✅      | Same table cannot be reserved twice for overlapping time slots    |
| **Capacity Validation**  | ✅      | Number of guests must not exceed table capacity                   |
| **Opening Hours**        | ✅      | Reservations only during restaurant operating hours (12:00-22:00) |
| **No Past Reservations** | ✅      | Cannot create reservations for past dates/times                   |
| **Status Transitions**   | ✅      | PENDING → CONFIRMED → COMPLETED (or CANCELLED at any time)        |
| **Advance Booking**      | ✅      | Minimum 1 hour advance, maximum 30 days in advance                |

---

## 🛠️ Technology Stack

| Technology            | Version | Purpose                                |
| --------------------- | ------- | -------------------------------------- |
| **Spring Boot**       | 3.2.0   | Web framework & application foundation |
| **Java**              | 21      | Programming language                   |
| **Spring Data JPA**   | 3.2.0   | ORM & database access layer            |
| **H2 Database**       | 2.2.x   | In-memory SQL database                 |
| **Spring Validation** | 3.2.0   | Input validation framework             |
| **Maven**             | 3.8+    | Build automation                       |
| **Lombok** (Optional) | 1.18.x  | Code generation for boilerplate        |

---

## 📡 API Endpoints

## API Endpoints

### Restaurants
- `GET /api/restaurants` - Get all restaurants
- `GET /api/restaurants/{id}` - Get restaurant details
- `POST /api/restaurants` - Create new restaurant
- `GET /api/restaurants/{id}/tables` - Get restaurant's tables
- `POST /api/restaurants/{id}/tables` - Add table to restaurant

### Customers
- `GET /api/customers` - Get all customers
- `GET /api/customers/{id}` - Get customer details
- `POST /api/customers` - Register new customer
- `PUT /api/customers/{id}` - Update customer information

### Reservations
- `POST /api/reservations` - Create new reservation
- `GET /api/reservations/{id}` - Get reservation details
- `GET /api/reservations/customer/{customerId}` - Get customer's reservations
- `PUT /api/reservations/{id}/cancel` - Cancel reservation
- `PUT /api/reservations/{id}/confirm` - Confirm reservation
- `GET /api/reservations/availability` - Check table availability

### Availability Checking
GET /api/reservations/availability?restaurantId=1&date=2024-12-25&partySize=4

markdown
## 🚀 How to Run

### Prerequisites
- **Java 21** or later
- **Maven 3.8+** (or use included wrapper)

### Steps

1. **Clone the repository:**
   ```bash
   git clone git@gitee.com:professor_baptiste/java-final-project.git
   cd java-final-project
   git checkout 2023903114
Build and run:

bash
mvn clean spring-boot:run
Or using Maven wrapper:

bash
./mvnw clean spring-boot:run
Access the API:

API Base URL: http://localhost:8080/api

H2 Database Console: http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:restaurantdb

Username: sa

Password: (empty)

🧪 Testing the API
Using api-tests.http

The project includes a comprehensive test file with 32 test scenarios:

Happy Path Tests (1-18): Successful operations
Create restaurant and tables

Register customers

Make reservations

Check availability

Update and cancel reservations

Error Scenarios (19-28): Business rule violations
Double-booking attempts

Capacity exceedance

Past date reservations

Outside opening hours

Invalid status transitions

Additional Tests (29-32): Edge cases and additional functionality
Invalid input formats

Missing required fields

Non-existent resources

Boundary conditions

Run tests using:
REST Client in VS Code

Postman

curl command line

Any HTTP client

Example Test Scenarios:
Create restaurant and tables

Register customers

Make reservations

Test double-booking prevention

Test capacity validation

Test past date validation

Test opening hours validation

📁 Project Structure
text
src/main/java/com/restaurant/
├── controller/              # REST controllers
│   ├── RestaurantController.java
│   ├── ReservationController.java
│   └── CustomerController.java
│
├── service/                 # Business logic
│   ├── RestaurantService.java
│   ├── ReservationService.java
│   └── CustomerService.java
│
├── repository/              # Data access
│   ├── RestaurantRepository.java
│   ├── ReservationRepository.java
│   ├── RestaurantTableRepository.java
│   └── CustomerRepository.java
│
├── model/                   # Entity classes
│   ├── Restaurant.java
│   ├── RestaurantTable.java
│   ├── Customer.java
│   ├── Reservation.java
│   └── ReservationStatus.java
│
├── dto/                     # Data Transfer Objects
│   ├── request/            # Request DTOs
│   └── response/           # Response DTOs
│
├── exception/               # Custom exceptions
│   ├── BusinessException.java
│   ├── ResourceNotFoundException.java
│   ├── ConflictException.java
│   ├── ValidationException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
│
├── config/                  # Configuration
│   └── DataInitializer.java
│
└── ReservationApiApplication.java
``` 

## Database Schema

```sql
-- Restaurants
CREATE TABLE restaurants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(50),
    opening_time TIME NOT NULL,
    closing_time TIME NOT NULL,
    description TEXT
);

-- Restaurant Tables
CREATE TABLE restaurant_tables (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    table_number VARCHAR(50) NOT NULL,
    capacity INT NOT NULL,
    description TEXT,
    restaurant_id BIGINT NOT NULL,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id)
);

-- Customers
CREATE TABLE customers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(50) NOT NULL
);

-- Reservations
CREATE TABLE reservations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    restaurant_id BIGINT NOT NULL,
    table_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    reservation_date DATE NOT NULL,
    reservation_time TIME NOT NULL,
    number_of_guests INT NOT NULL,
    status VARCHAR(50) NOT NULL,
    special_requests TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);
``` 
## Key Design Decisions

### 1. Time Slot Approach
- Used discrete reservation times instead of duration-based slots
- Simplified conflict detection with exact time matching
- Assumed 2-hour dining slots (can be configured)

### 2. Entity Relationships
- Restaurant (1) → (Many) RestaurantTable
- RestaurantTable (1) → (Many) Reservation
- Customer (1) → (Many) Reservation
- Clear ownership with proper cascade types

### 3. Validation Strategy
- Bean Validation annotations for simple rules
- Custom business logic in Service layer
- Comprehensive exception hierarchy
- Global exception handler for consistent error responses

### 4. Clean Code Principles
- All methods ≤ 25 lines
- Meaningful method and variable names
- No magic numbers (all constants defined)
- Single Responsibility Principle followed
- Proper encapsulation with private fields

## Development Timeline

| Day | Focus Area | Commits | Key Achievements |
|-----|------------|---------|------------------|
| 1 | Project Setup & Entity Design | 2 | Spring Boot initialization, JPA entity modeling |
| 2 | Repository Layer & Data Initialization | 2 | Repository interfaces, test data population |
| 3 | Service Layer & DTOs | 2 | Business logic implementation, DTO creation |
| 4 | Controller Layer & Exception Handling | 2 | REST endpoints, custom exceptions, global handler |
| 5 | Validation & API Testing | 2 | Input validation, 32 comprehensive test scenarios |
| 6 | Code Quality & Refactoring | 2 | Compilation fixes, method refactoring (≤25 lines) |
| 7 | Documentation & Final Polish | 3 | README documentation, final testing, cleanup |
| **Total** | **Complete System Development** | **15** | **All requirements satisfied** |

## Testing

### Comprehensive Test Coverage
✅ **All happy path scenarios** - Successful operations end-to-end  
✅ **All business rule violations** - Proper error handling for conflicts  
✅ **Validation errors** - Clear feedback for invalid inputs  
✅ **Edge cases** - Boundary conditions and unusual scenarios  
✅ **Error handling** - Consistent error responses with proper HTTP status codes  

**See `api-tests.http` for 32 detailed test cases.**

## Notes

- All API responses are in JSON format
- Proper HTTP status codes are used (200, 201, 400, 404, 409, 500)
- Meaningful error messages for all scenarios
- Follows RESTful conventions strictly
- No sensitive data exposed in responses