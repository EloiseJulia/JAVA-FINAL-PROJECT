# Restaurant Reservation System API

## Student Information
- **Name**: Marco
- **Student ID**: 2023903114
- **Course**: Java Programming (OOP) - Spring Boot
- **Instructor**: Prof. Baptiste Dupuis

## Project Overview
A complete RESTful API for restaurant table reservation management system. This system allows customers to browse restaurants, check table availability, make reservations, and manage their bookings.

## Features
- **Restaurant Management**: Create and view restaurants with opening hours
- **Table Management**: Add tables to restaurants with capacity information
- **Customer Management**: Register and manage customer profiles
- **Reservation System**: Make, confirm, cancel, and view reservations
- **Availability Checking**: Real-time table availability based on date and party size
- **Business Rules Enforcement**: Prevents double-booking, validates capacity, respects opening hours

## Business Rules Implemented
1. ✅ **No Double-booking**: Same table cannot be reserved twice for the same time slot
2. ✅ **Capacity Validation**: Number of guests must not exceed table capacity
3. ✅ **Opening Hours**: Reservations only allowed during restaurant operating hours
4. ✅ **No Past Reservations**: Cannot book for dates/times in the past
5. ✅ **Status Transitions**: Valid state flow (PENDING → CONFIRMED → COMPLETED/CANCELLED)
6. ✅ **Advance Booking**: Reservations must be made at least 1 hour in advance, max 30 days

## Technologies Used
- **Spring Boot 3.2.0** - Framework
- **Java 21** - Programming language
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database for development
- **Spring Validation** - Input validation
- **Maven** - Build tool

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

text

## How to Run

### Prerequisites
- Java 21 or later
- Maven 3.8+ (or use included wrapper)

### Steps
1. Clone the repository:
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

Testing the API
Using api-tests.http
The project includes a comprehensive test file with 32 test scenarios:

Happy Path Tests (1-18): Successful operations

Error Scenarios (19-28): Business rule violations

Additional Tests (29-32): Edge cases and additional functionality

Run tests using REST Client in VS Code or any HTTP client.

Example Test Scenarios
Create restaurant and tables

Register customers

Make reservations

Test double-booking prevention

Test capacity validation

Test past date validation

Test opening hours validation

Project Structure
text
src/main/java/com/restaurant/
├── controller/           # REST controllers
│   ├── RestaurantController.java
│   ├── ReservationController.java
│   └── CustomerController.java
├── service/             # Business logic
│   ├── RestaurantService.java
│   ├── ReservationService.java
│   └── CustomerService.java
├── repository/          # Data access
│   ├── RestaurantRepository.java
│   ├── ReservationRepository.java
│   ├── RestaurantTableRepository.java
│   └── CustomerRepository.java
├── model/              # Entity classes
│   ├── Restaurant.java
│   ├── RestaurantTable.java
│   ├── Customer.java
│   ├── Reservation.java
│   └── ReservationStatus.java
├── dto/                # Data Transfer Objects
│   ├── request/        # Request DTOs
│   └── response/       # Response DTOs
├── exception/          # Custom exceptions
│   ├── BusinessException.java
│   ├── ResourceNotFoundException.java
│   ├── ConflictException.java
│   ├── ValidationException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
├── config/             # Configuration
│   └── DataInitializer.java
└── ReservationApiApplication.java
Database Schema
sql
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
Key Design Decisions
1. Time Slot Approach
Used discrete reservation times instead of duration-based slots

Simplified conflict detection with exact time matching

Assumed 2-hour dining slots (can be configured)

2. Entity Relationships
Restaurant (1) → (Many) RestaurantTable

RestaurantTable (1) → (Many) Reservation

Customer (1) → (Many) Reservation

Clear ownership with proper cascade types

3. Validation Strategy
Bean Validation annotations for simple rules

Custom business logic in Service layer

Comprehensive exception hierarchy

Global exception handler for consistent error responses

4. Clean Code Principles
All methods ≤ 25 lines

Meaningful method and variable names

No magic numbers (all constants defined)

Single Responsibility Principle followed

Proper encapsulation with private fields

Development Timeline
Day 1: Project setup and entity design (2 commits)

Day 2: Repository layer and data initialization (2 commits)

Day 3: DTOs and Service layer implementation (2 commits)

Day 4: Controller layer and exception handling (2 commits)

Day 5: Input validation and API tests (2 commits)

Day 6: Compilation fixes and code refactoring (2 commits)

Day 7: Documentation and final testing (2 commits)

Total: 14 meaningful commits showing logical progression.

Testing
Comprehensive test coverage including:

✅ All happy path scenarios

✅ All business rule violations

✅ Validation errors

✅ Edge cases

✅ Error handling

See api-tests.http for 32 detailed test cases.

Notes
All API responses are in JSON format

Proper HTTP status codes are used (200, 201, 400, 404, 409, 500)

Meaningful error messages for all scenarios

Follows RESTful conventions strictly

No sensitive data exposed in responses