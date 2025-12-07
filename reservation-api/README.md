# Restaurant Reservation API

A Spring Boot RESTful API for managing restaurant reservations, built as the final project for **Java Programming (OOP) - Spring Boot**.

## Author
- Name: Edison
- Chinese name: 刘家敖
- Student ID: 2023902047

## Project Description

This system allows customers to browse restaurants, check table availability, and make/cancel reservations. Restaurant owners can manage tables and monitor bookings.

The API enforces real-world business rules:
- No double-booking of tables
- Reservations only during opening hours
- Party size must not exceed table capacity
- Cannot book in the past
- Only PENDING/CONFIRMED reservations can be cancelled

Bonus features implemented:
- **Unit Tests**: 5+ meaningful JUnit 5 tests with Mockito (Bonus 1)
- **Swagger/OpenAPI**: Auto-generated interactive API documentation (Bonus 4)

## How to Run

1. Clone the repository  
2. Navigate to the project folder  
3. Build and run with Maven:
   ```bash
   mvn spring-boot:run
   ```
4. The API is available at: `http://localhost:8080`

> Requires **Java 21** and **Maven**.

## API Endpoints

### Restaurants
| Method | Endpoint                     | Description                          |
|--------|------------------------------|--------------------------------------|
| GET    | `/api/restaurants`           | Get all restaurants                  |
| GET    | `/api/restaurants/{id}`      | Get restaurant details               |
| GET    | `/api/restaurants/{id}/tables` | Get all tables for a restaurant    |

### Tables
| Method | Endpoint             | Description            |
|--------|----------------------|------------------------|
| POST   | `/api/tables`        | Create a new table     |

### Reservations
| Method | Endpoint                                   | Description                          |
|--------|--------------------------------------------|--------------------------------------|
| POST   | `/api/reservations`                        | Create a new reservation             |
| GET    | `/api/reservations/{id}`                   | Get reservation details              |
| DELETE | `/api/reservations/{id}`                   | Cancel a reservation                 |
| GET    | `/api/customers/{customerId}/reservations` | Get customer's reservation history   |

### Customers
| Method | Endpoint                | Description             |
|--------|-------------------------|-------------------------|
| POST   | `/api/customers`        | Register a new customer |
| GET    | `/api/customers/{id}`   | Get customer profile    |

> Full interactive documentation available at:  
> `http://localhost:8080/swagger-ui/index.html`

## Design Decisions

### Entity Relationships
- **Restaurant** `1 —— *` **Table**: Each restaurant has many tables.
- **Table** `1 —— *` **Reservation**: A table can have multiple reservations over time.
- **Customer** `1 —— *` **Reservation**: A customer can make many reservations.
- **Reservation** belongs to one **Table** and one **Customer**.

### Availability & Conflict Checking
- Time conflicts are checked by querying existing reservations on the same table with overlapping time slots.
- Cancelled (`CANCELLED`) and completed (`COMPLETED`) reservations are excluded from conflict checks.
- Opening hours are read dynamically from the associated restaurant.

### Status Flow
Reservations follow this state machine:
```
PENDING → CONFIRMED → COMPLETED
   ↓
CANCELLED
```
Only `PENDING` or `CONFIRMED` reservations can be cancelled.

### Layered Architecture
- **Controller**: Handles HTTP requests/responses (DTOs only).
- **Service**: Contains all business logic and validation.
- **Repository**: Data access via Spring Data JPA.
- **DTOs**: Used for all input/output to avoid exposing entities.

### Exception Handling
- Custom exceptions (`ResourceNotFoundException`, `BusinessException`)
- Global `@RestControllerAdvice` returns consistent error responses with proper HTTP status codes (400, 404, 409).

## Challenges & Solutions

1. **Preventing Double-Booking**  
   Implemented a custom JPA query to find conflicting reservations by table, date, and time range.

2. **Dynamic Business Hours Validation**  
   Fetched restaurant via `table.getRestaurant()` to access opening/closing times at runtime.

3. **Accurate Time Slot Overlap Detection**  
   Compared `reservationTime` against a 2-hour window (e.g., 19:00–21:00) using `LocalDateTime`.

4. **Clean Test Setup**  
   Used Mockito to mock repositories and simulate success/error scenarios without a real database.

5. **Professional API Documentation**  
   Integrated Swagger UI with zero configuration overhead using `springdoc-openapi`.