# Restaurant Reservation API 🍽️

**Student ID:** 2023903690

A robust Spring Boot REST API for managing restaurant reservations, tables, and customers. Designed with Clean Code principles and comprehensive error handling.

---

## 🚀 Getting Started

### Prerequisites

- Java 21
- Maven

### Running the Application

1. **Clone the repository**
   ```bash
   git clone <repository_url>
   ```

2. **Run with Maven**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the API**
   - Base URL: `http://localhost:8081`
   - Swagger UI: `http://localhost:8081/swagger-ui/index.html`
   - H2 Console: `http://localhost:8081/h2-console` (JDBC URL: `jdbc:h2:mem:restaurantdb`, User: `SA`, Password: <empty>)

---

## 🏗️ Architecture & Design

### Entity Relationship Model

- **Restaurant** `1:N` **RestaurantTable**
  - A restaurant has multiple tables.
- **Customer** `1:N` **Reservation**
  - A customer can make multiple reservations.
- **RestaurantTable** `1:N` **Reservation**
  - A table can have multiple reservations (at different times).
- **Reservation** `1:1` **Review**
  - A completed reservation can have one review.

### Design Decisions

1. **Layered Architecture**:
   - **Controller**: Handles HTTP requests, validation, and maps DTOs.
   - **Service**: Contains all business logic (validations, calculations).
   - **Repository**: Handles data persistence using Spring Data JPA.

2. **Clean Code & SOLID**:
   - **DTO Pattern**: Entities are never exposed directly to the API. Request and Response DTOs decouple the internal model from the external interface.
   - **Single Responsibility**: Services are focused on specific domains (Reservation, Customer, Restaurant).
   - **Custom Exceptions**: `ResourceNotFoundException`, `ConflictException`, `ValidationException` provide clear, semantic error handling.

3. **Availability Logic (The "Hard Part")**:
   - To prevent double-booking, the system checks for time overlaps.
   - **Formula**: A conflict exists if `(NewStart < ExistingEnd) AND (NewEnd > ExistingStart)`.
   - **Optimized Query**: The check is performed efficiently in the database layer using JPQL.

---

## ✨ Features

### Core Features
- [x] **Restaurant Management**: Create restaurants, add tables.
- [x] **Customer Management**: Register customers with duplicate email check.
- [x] **Reservation System**:
  - Book tables with capacity validation.
  - **Double-booking prevention**.
  - Opening hours enforcement.
  - Cancellation logic (only PENDING/CONFIRMED).

### Bonus Features Implemented 🌟
- [x] **Unit Tests**: Comprehensive JUnit 5 / Mockito tests for `ReservationService`.
- [x] **Swagger Documentation**: Interactive API docs via SpringDoc OpenAPI.
- [x] **Review System**: Customers can rate and review restaurants after confirmed reservations.

---

## 🧪 Testing

### API Tests
A comprehensive `api-tests.http` file is included for testing with REST Client (VSCode/IntelliJ). It covers:
- Happy Paths (Create Restaurant, Table, Customer, Reservation).
- Edge Cases (Double booking, Past date, Capacity exceeded).

### Unit Tests
Run unit tests with:
```bash
mvn test
```

---

## 📝 Development Log

### Task Breakdown
The project was broken down into small, manageable tasks:

1. **Project Setup**: Initialized Spring Boot 3.3.0, configured H2 database.
2. **Entities**: Created `Restaurant`, `Table`, `Customer`, `Reservation` with JPA relationships.
3. **Repositories**: Implemented `JpaRepository` interfaces.
4. **DTOs**: Designed Request/Response objects for type safety.
5. **Services**:
   - Implemented core CRUD logic.
   - **Challenge**: Implementing the time overlap logic for reservations. Solved using custom JPQL.
6. **Controllers**: Exposed REST endpoints.
7. **Error Handling**: Added `@RestControllerAdvice` for consistent JSON error responses.
8. **Refactoring & Bug Fixes**:
   - Fixed Hibernate Lazy Loading issues with `@Transactional(readOnly = true)`.
   - Fixed JPQL `DATEADD` compatibility issue with H2/Hibernate 6.
9. **Bonus Implementation**: Added Tests, Swagger, and Reviews.

---

## 📊 API Endpoints

### Restaurants
- `POST /api/restaurants` - Create restaurant
- `POST /api/restaurants/{id}/tables` - Add table
- `GET /api/restaurants/{id}` - Get details

### Customers
- `POST /api/customers` - Register customer
- `GET /api/customers/{id}/reservations` - Get history

### Reservations
- `POST /api/reservations` - Create reservation
- `GET /api/reservations/{id}` - Get details
- `DELETE /api/reservations/{id}` - Cancel reservation

### Reviews
- `POST /api/reviews` - Create review
- `GET /api/reviews/restaurant/{id}` - Get restaurant reviews

---

**Enjoy the food! 🍝**
