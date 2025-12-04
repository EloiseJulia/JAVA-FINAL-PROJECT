# Restaurant Reservation System 🍽️

A comprehensive Restaurant Reservation API built with Spring Boot 3.x and Java 21, following Clean Code principles and best practices..

## Author

- Name：[Verena]
- ID：[2023905495]

## 📋 Table of Contents

- [Project Overview](#project-overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Business Rules](#business-rules)
- [Testing](#testing)
- [Design Decisions](#design-decisions)

## 🎯 Project Overview

This is a production-grade Restaurant Reservation System that allows customers to browse restaurants, check availability, and make reservations online. Restaurant owners can manage their tables and track bookings.

The system enforces strict business rules to prevent double-booking, validate capacity, and ensure reservations are made within opening hours.

## ✨ Features

### Core Features

1. **Restaurant Management**
   - View all restaurants
   - View restaurant details (including tables)
   - Check restaurant availability for a specific date

2. **Reservation Management**
   - Create a new reservation
   - View reservation details
   - Cancel a reservation
   - View customer's reservation history

3. **Customer Management**
   - Register a new customer
   - View customer profile

### Business Rules Enforced

1. ✅ **No double-booking:** A table cannot be reserved twice for the same time slot
2. ✅ **Capacity check:** Number of guests must not exceed table capacity
3. ✅ **Opening hours:** Reservations only during restaurant opening hours
4. ✅ **No past reservations:** Cannot book for dates/times in the past
5. ✅ **Cancellation rules:** Can only cancel PENDING or CONFIRMED reservations

## 🛠️ Technology Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Data JPA** - For persistence
- **H2 Database** - In-memory database for development
- **Spring Validation** - For input validation
- **Maven** - Build tool

## 📁 Project Structure

```
reservation-api/
├── src/
│   ├── main/
│   │   ├── java/com/restaurant/reservation_api
│   │   │   ├── model/           # JPA entities
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── request/     # Request DTOs
│   │   │   │   └── response/    # Response DTOs
│   │   │   ├── repository/      # Data access layer
│   │   │   ├── service/         # Business logic layer
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── exception/       # Custom exceptions
│   │   │   ├── constants/       # Constants
│   │   │   └── ReservationApiApplication.java
│   │   └── resources/
│   │       └── application.properties
├── pom.xml
├── api-tests.http              # API test scenarios
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- Java 21 or higher
- Maven 3.6 or higher

### Running the Application

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd restaurant-reservation-system
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - API Base URL: `http://localhost:8080/api`

     - JDBC URL: `jdbc:h2:mem:reservationdb`
     - Username: `sa`
     - Password: (empty)

## 📡 API Endpoints

### Customer Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Create a new customer |
| GET | `/api/customers/{id}` | Get customer by ID |

### Restaurant Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/restaurants` | Create a new restaurant |
| GET | `/api/restaurants` | Get all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant by ID |
| GET | `/api/restaurants/{id}/availability` | Check availability for a date |

### Reservation Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reservations` | Create a new reservation |
| GET | `/api/reservations/{id}` | Get reservation by ID |
| PUT | `/api/reservations/{id}/cancel?customerId={customerId}` | Cancel a reservation |
| GET | `/api/reservations/customers/{customerId}` | Get customer's reservations |

### Example Requests

#### Create Customer
```json
POST /api/customers
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phoneNumber": "1234567890"
}
```

#### Create Restaurant
```json
POST /api/restaurants
{
  "name": "Fine Dining Restaurant",
  "address": "123 Main Street",
  "phoneNumber": "555-0100",
  "openingTime": "10:00:00",
  "closingTime": "22:00:00"
}
```

#### Create Reservation
```json
POST /api/reservations
{
  "customerId": 1,
  "tableId": 1,
  "reservationDateTime": "2024-12-15T14:00:00",
  "numberOfGuests": 2,
  "specialRequests": "Window seat please"
}
```

## 🎨 Design Decisions

### Entity Design

1. **Restaurant** - Represents a restaurant with opening hours
2. **Table** - Represents a table within a restaurant with capacity
3. **Customer** - Represents a customer who can make reservations
4. **Reservation** - Represents a booking with status tracking

### Relationships

- `Restaurant` 1:N `Table` (One restaurant has many tables)
- `Table` 1:N `Reservation` (One table can have many reservations)
- `Customer` 1:N `Reservation` (One customer can have many reservations)

### Reservation Status Flow

- **PENDING** → Initial status when reservation is created
- **CONFIRMED** → Reservation is confirmed
- **CANCELLED** → Reservation is cancelled
- **COMPLETED** → Reservation is completed (future enhancement)

### Time Slot Management

- Reservations are for 2-hour blocks
- System checks for conflicts within the 2-hour window
- Availability is calculated based on existing reservations

### DTO Pattern

- All entities are never exposed directly
- Request DTOs for input validation
- Response DTOs for output formatting
- Clear separation between internal entities and API contracts

### Exception Handling

- Custom exceptions for different error types:
  - `ResourceNotFoundException` - 404 Not Found
  - `BusinessRuleException` - 409 Conflict
  - `DuplicateResourceException` - 409 Conflict
- Global exception handler with proper HTTP status codes
- Meaningful error messages

## 🧪 Testing

### API Testing

Use the `api-tests.http` file with REST Client extension in VS Code to test all endpoints.

## 📏 Clean Code Principles

### Naming Conventions

- Classes: `PascalCase` (e.g., `ReservationService`)
- Methods/Variables: `camelCase` (e.g., `findByRestaurantId`)
- Constants: `UPPER_SNAKE_CASE` (e.g., `RESERVATION_DURATION_HOURS`)
- Packages: `lowercase` (e.g., `com.restaurant.service`)

### Code Quality

- ✅ Methods under 25 lines (with exceptions up to 35 lines for complex logic)
- ✅ No magic numbers (all constants defined)
- ✅ DRY principle (no code duplication)
- ✅ Meaningful names
- ✅ Single Responsibility Principle
- ✅ Proper encapsulation (all fields private)
- ✅ Immutable DTOs where possible

## 🔒 Validation

All inputs are validated using Bean Validation:

- `@NotNull` - Required fields
- `@NotBlank` - Non-empty strings
- `@Email` - Valid email format
- `@Min` - Minimum values
- `@Future` - Future dates/times

## 📝 Notes

- The system uses an in-memory H2 database for development
- All reservations are for 2-hour time slots
- The system automatically prevents double-booking
- Cancellation is only allowed for PENDING or CONFIRMED reservations



