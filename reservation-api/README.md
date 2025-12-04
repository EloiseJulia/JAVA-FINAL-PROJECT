# Restaurant Reservation API

## Author

- Name: Horace
- Student ID: 2023903991

## Project Description

A Spring Boot 3 REST API for managing restaurants, tables, customers, and reservations. It enforces core business rules: no double-booking, capacity limits, opening hours, and no past reservations. The system also includes JWT authentication and a review system for completed reservations.

## Technology Stack

- **Java 21** - Programming language
- **Spring Boot 3.x** - Application framework
- **Spring Data JPA** - Data persistence
- **Spring Security** - Authentication and authorization
- **H2 Database** - In-memory database for development
- **JWT (JSON Web Tokens)** - Stateless authentication
- **Bean Validation** - Input validation
- **Maven** - Build and dependency management

## How to Run

1. Install Java 21 and Maven.
2. From the `reservation-api` folder run:

```bash
mvn spring-boot:run
```

3. The API will be available at `http://localhost:8080`.
4. H2 Console available at `http://localhost:8080/h2-console`.
5. You can use `api-tests.http` to exercise the endpoints.

## Project Structure

```
reservation-api/
├── src/main/java/com/restaurant/reservation_api/
│   ├── config/           # Security and JWT configuration
│   ├── controller/       # REST API controllers
│   ├── dto/
│   │   ├── request/      # Request DTOs
│   │   └── response/     # Response DTOs
│   ├── exception/        # Custom exceptions and handler
│   ├── model/            # JPA entities
│   ├── repository/       # Data access layer
│   └── service/          # Business logic layer
├── src/test/java/        # Unit tests
├── api-tests.http        # HTTP test file
└── pom.xml               # Maven configuration
```

## API Endpoints

### Restaurants

| Method | Endpoint                                      | Description                          |
|--------|-----------------------------------------------|--------------------------------------|
| POST   | `/api/restaurants`                            | Create a restaurant                  |
| GET    | `/api/restaurants`                            | Get all restaurants (summary)        |
| GET    | `/api/restaurants/{id}`                       | Get restaurant details (with tables) |
| GET    | `/api/restaurants/{id}/availability?date=...` | Get availability for a given date    |

### Tables

| Method | Endpoint                                 | Description                   |
|--------|------------------------------------------|-------------------------------|
| POST   | `/api/restaurants/{restaurantId}/tables` | Create table under restaurant |
| GET    | `/api/restaurants/{restaurantId}/tables` | List tables of a restaurant   |
| GET    | `/api/tables/{id}`                       | Get single table              |

### Customers

| Method | Endpoint                           | Description                     |
|--------|------------------------------------|---------------------------------|
| POST   | `/api/customers`                   | Register a customer             |
| GET    | `/api/customers/{id}`              | Get customer profile            |
| GET    | `/api/customers/{id}/reservations` | Get customer's reservation list |

### Reservations

| Method | Endpoint                          | Description             |
|--------|-----------------------------------|-------------------------|
| POST   | `/api/reservations`               | Create a reservation    |
| GET    | `/api/reservations/{id}`          | Get reservation details |
| POST   | `/api/reservations/{id}/cancel`   | Cancel a reservation    |
| POST   | `/api/reservations/{id}/confirm`  | Confirm a reservation   |
| POST   | `/api/reservations/{id}/complete` | Complete a reservation  |

### Authentication (JWT)

| Method | Endpoint             | Description             |
|--------|----------------------|-------------------------|
| POST   | `/api/auth/register` | Register a new user     |
| POST   | `/api/auth/login`    | Login and get JWT token |

### Reviews

| Method | Endpoint                         | Description                       |
|--------|----------------------------------|-----------------------------------|
| POST   | `/api/reservations/{id}/reviews` | Create a review for a reservation |
| GET    | `/api/restaurants/{id}/reviews`  | Get all reviews for a restaurant  |
| GET    | `/api/reviews/{id}`              | Get review by ID                  |

## Design Decisions

- **Entities**: `Restaurant`, `Table`, `Customer`, `Reservation`, `ReservationStatus` enum, `UserAccount`, `Role`, `Review`.
- **Relationships**:
  - A restaurant has many tables; a table belongs to one restaurant.
  - A reservation is for one table and one customer.
  - A customer can have many reservations.
  - A review belongs to one reservation and one restaurant.
- **Business Rules Enforcement**:
  - Capacity check: reservation guest count must not exceed table capacity.
  - No past reservations: service validates reservation time is in the future.
  - Opening hours: reservation time must fall within restaurant opening hours and leave room for a 2-hour slot.
  - No double-booking: overlapping reservations on the same table and slot are rejected.
  - Cancellation: only non-cancelled and non-completed reservations can be cancelled.
  - Reviews: only customers with COMPLETED reservations can leave reviews.
- **Security**:
  - JWT-based authentication for protected endpoints.
  - Role-based access control (USER vs ADMIN).

## Reservation Status Flow

```
        ┌─────────────┐
        │   PENDING   │
        └──────┬──────┘
               │
       ┌───────┴───────┐
       ▼               ▼
┌─────────────┐  ┌─────────────┐
│  CONFIRMED  │  │  CANCELLED  │
└──────┬──────┘  └─────────────┘
       │
       ▼
┌─────────────┐
│  COMPLETED  │
└─────────────┘
```

## Challenges & Solutions

- **Time slot conflicts**: solved by using 2-hour slots and querying overlapping reservations for the same table.
- **Consistent error handling**: implemented `BusinessException` hierarchy and `GlobalExceptionHandler` with clear JSON error responses.
- **Clean code**: applied short methods, meaningful names, and DTO pattern so controllers stay thin and services hold business logic.
- **JWT Authentication**: implemented stateless authentication using JWT tokens with Spring Security.

## Bonus Features Implemented

1. **Unit Tests (JUnit 5)** - Service layer tests with Mockito for ReservationService.
2. **JWT Authentication** - User registration, login, and protected endpoints.
3. **Review System** - Customers can leave reviews (1-5 stars + comment) for completed reservations.
