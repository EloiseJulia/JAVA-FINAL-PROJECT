# Restaurant Reservation API

## Author

- Name: Kane 许杰翔
- Student ID: 2023901702

---

## Project Description

This is a **Restaurant Reservation System** built with Spring Boot 3.x and Java 21. The API allows customers to browse restaurants, check table availability, and make reservations online. Restaurant owners can manage their tables and track bookings.

The system enforces critical business rules including:
- No double-booking of tables
- Capacity validation
- Operating hours enforcement
- No past reservations
- Proper reservation status transitions

This API powers a restaurant booking platform similar to OpenTable or TheFork.

---

## How to Run

### Prerequisites

- Java 21
- Maven 3.x
- PostgreSQL 14+ (local) or a PostgreSQL-compatible service

### Steps

1. **Clone the repository** (if not already done)
   ```bash
   git clone <repository-url>
   cd java-final-project
   ```

2. **Navigate to the project folder**
   ```bash
   cd reservation-api
   ```

3. **Set Java 21** (if needed)
   ```bash
   export JAVA_HOME=$(/usr/libexec/java_home -v 21)  # macOS
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the API**
   - Base URL: `http://localhost:8080/api`
   - OpenAPI UI: `http://localhost:8080/swagger-ui.html`

### Database (PostgreSQL)

The app now uses PostgreSQL with Flyway migrations.

Set environment variables (or edit `application.properties`):
```bash
export DB_URL=jdbc:postgresql://localhost:5432/restaurantdb
export DB_USER=postgres
export DB_PASSWORD=postgres
```

Run PostgreSQL locally (example via Docker):
```bash
docker run -d --name restaurant-postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_DB=restaurantdb \
  -p 5432:5432 postgres:16
```

Flyway migrations live in `src/main/resources/db/migration` and run automatically at startup. JPA is set to `validate` to keep the schema managed by Flyway.

### Test Data

The application automatically initializes test data on startup:
- 2 restaurants (The Golden Fork, Bella Italia)
- 5 tables with different capacities

---

## API Endpoints

### Restaurants

| Method | Endpoint                              | Description                          |
|--------|---------------------------------------|--------------------------------------|
| GET    | `/api/restaurants`                    | Get all restaurants (optional `city` filter) |
| GET    | `/api/restaurants/{id}`               | Get restaurant details with tables   |
| GET    | `/api/restaurants/{id}/availability`  | Check available tables for a time slot<br/>Query params: `reservationTime`, `numGuests` |

### Customers

| Method | Endpoint                        | Description                    |
|--------|---------------------------------|--------------------------------|
| POST   | `/api/customers`                | Register a new customer        |
| GET    | `/api/customers/{id}`           | Get customer profile           |
| GET    | `/api/customers/{id}/reservations` | Get customer's reservation history |

### Reviews

| Method | Endpoint                        | Description                    |
|--------|---------------------------------|--------------------------------|
| POST   | `/api/reviews`                  | Create a review for completed reservation |
| GET    | `/api/reviews/restaurant/{id}`  | Get all reviews for a restaurant |
| GET    | `/api/reviews/restaurant/{id}/average-rating` | Get average rating for a restaurant |

### Reservations

| Method | Endpoint                        | Description                    |
|--------|---------------------------------|--------------------------------|
| POST   | `/api/reservations`             | Create a new reservation      |
| GET    | `/api/reservations/{id}`         | Get reservation details        |
| PATCH  | `/api/reservations/{id}/cancel`  | Cancel a reservation           |
| PATCH  | `/api/reservations/{id}/confirm` | Confirm a reservation (PENDING → CONFIRMED) |
| PATCH  | `/api/reservations/{id}/complete`| Mark reservation as completed (CONFIRMED → COMPLETED) |
| PATCH  | `/api/reservations/{id}/no-show` | Mark reservation as no-show (CONFIRMED → NO_SHOW) |

### Example Requests

**Register a customer:**
```bash
POST http://localhost:8080/api/customers
Content-Type: application/json

{
  "email": "customer@example.com",
  "name": "John Doe",
  "phone": "+1-555-1234"
}
```

**Create a reservation:**
```bash
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "customerId": 1,
  "tableId": 1,
  "reservationTime": "2025-12-10T19:00:00",
  "numGuests": 2
}
```

**Check availability:**
```bash
GET http://localhost:8080/api/restaurants/1/availability?reservationTime=2025-12-10T19:00:00&numGuests=2
```

---

## Design Decisions

### 1. Entity Relationships

- **Restaurant** → **RestaurantTable** (One-to-Many)
  - A restaurant has multiple tables
  - Cascade delete: deleting a restaurant removes its tables
  
- **RestaurantTable** → **Reservation** (One-to-Many)
  - A table can have multiple reservations (at different times)
  
- **Customer** → **Reservation** (One-to-Many)
  - A customer can make multiple reservations
  
- **Reservation** belongs to both **RestaurantTable** and **Customer** (Many-to-One)

### 2. Time Slot Management

- Each reservation has a fixed duration (configurable, default 2 hours)
- Reservations store both `reservationTime` (start) and `endTime` (calculated)
- Conflict detection uses time range overlap logic in JPQL
- No vendor-specific SQL functions for portability

### 3. Reservation Status Flow

```
PENDING → CONFIRMED → COMPLETED
   ↓
CANCELLED
```

- New reservations start as `PENDING`
- Only `PENDING` or `CONFIRMED` reservations can be cancelled
- Status transitions are enforced in the service layer

### 4. Availability Checking

- Checks all tables in a restaurant
- Filters by capacity (guests ≤ table capacity)
- Excludes tables with conflicting reservations (overlapping time slots)
- Only considers non-cancelled reservations

### 5. Architecture Layers

- **Controller Layer**: Handles HTTP requests/responses, DTO mapping only
- **Service Layer**: Contains all business logic and validation
- **Repository Layer**: Data access using Spring Data JPA
- **DTO Pattern**: Entities never exposed directly to API

### 6. Exception Handling

- Custom exceptions: `BusinessException`, `ResourceNotFoundException`, `DuplicateResourceException`
- Global exception handler (`@RestControllerAdvice`) maps exceptions to HTTP status codes:
  - `400 Bad Request`: Validation errors
  - `404 Not Found`: Resource not found
  - `409 Conflict`: Business rule violations (double-booking, capacity exceeded, etc.)
  - `500 Internal Server Error`: Unexpected errors

### 7. Configuration

- Slot duration externalized to `reservation.slot-duration-minutes` (no magic numbers)
- H2 in-memory database for development
- Automatic test data initialization on startup

---

## Challenges & Solutions

### Challenge 1: Preventing Double-Booking

**Problem**: How to efficiently check if a table is already booked for a given time slot?

**Solution**: 
- Implemented `existsConflictingReservation()` method in `ReservationRepository`
- Uses JPQL to check for time range overlaps: `(start1 < end2) AND (end1 > start2)`
- Only considers non-cancelled reservations
- This approach is database-agnostic and efficient

### Challenge 2: Time Slot Duration

**Problem**: How to handle reservation duration without hardcoding?

**Solution**:
- Created `ReservationProperties` configuration class
- Duration configurable via `application.properties`
- Default 2 hours, but can be changed without recompilation
- Follows Clean Code principle: no magic numbers

### Challenge 3: Status Transition Validation

**Problem**: Ensuring only valid status transitions (e.g., can't cancel a completed reservation)

**Solution**:
- Validation logic in `ReservationService.cancelReservation()`
- Checks current status before allowing cancellation
- Throws `BusinessException` with clear message if invalid

### Challenge 4: Operating Hours Validation

**Problem**: Ensuring reservations only during restaurant operating hours

**Solution**:
- `validateOperatingHours()` method checks:
  - Reservation start time ≥ restaurant open time
  - Reservation end time ≤ restaurant close time
- Accounts for reservation duration (2 hours by default)
- Clear error message if outside hours

### Challenge 5: DTO Mapping

**Problem**: Keeping entities private while providing clean API responses

**Solution**:
- Used Java records for DTOs (immutable, concise)
- Separate request and response DTOs
- Mapping methods in service layer (`toResponse()`)
- Entities never exposed to controllers

---

## Testing

The project includes `api-tests.http` with comprehensive test scenarios:

- ✅ Happy path: Create reservations, check availability, cancel reservations
- ✅ Error scenarios: Double-booking, past dates, capacity exceeded, outside hours
- ✅ Validation: Invalid inputs, missing fields
- ✅ Edge cases: Not found resources, status transitions

Run tests using REST Client extension in VS Code or IntelliJ IDEA.

---

## Technology Stack

- **Framework**: Spring Boot 3.3.4
- **Language**: Java 21
- **Persistence**: Spring Data JPA
- **Database**: H2 (in-memory)
- **Validation**: Bean Validation (Jakarta)
- **Build Tool**: Maven

---

## Project Structure

```
reservation-api/
├── src/main/java/com/restaurant/reservationapi/
│   ├── controller/          # REST controllers
│   ├── service/             # Business logic
│   ├── repository/          # Data access
│   ├── model/               # JPA entities
│   ├── dto/                 # Data Transfer Objects
│   │   ├── request/        # Request DTOs
│   │   └── response/       # Response DTOs
│   ├── exception/           # Custom exceptions
│   └── config/             # Configuration classes
└── src/main/resources/
    └── application.properties
```

---

## Business Rules Implemented

1. ✅ **No double-booking**: Same table cannot be reserved for overlapping time slots
2. ✅ **Capacity check**: Number of guests must not exceed table capacity
3. ✅ **Opening hours**: Reservations only during restaurant operating hours
4. ✅ **No past reservations**: Cannot book for dates/times in the past
5. ✅ **Cancellation rules**: Can only cancel PENDING or CONFIRMED reservations

---

## API Documentation (Swagger/OpenAPI)

The API is fully documented using Swagger/OpenAPI 3.0.

**Access Swagger UI:**
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs (JSON): `http://localhost:8080/api-docs`

The Swagger documentation includes:
- All API endpoints with descriptions
- Request/response schemas
- Parameter descriptions and examples
- HTTP status codes and error responses
- Business rules documentation

---

## Unit Tests (JUnit 5)

The project includes comprehensive unit tests for the Service layer using JUnit 5 and Mockito.

**Test Coverage:**
- ✅ Successful reservation creation
- ✅ Business rule validations (double-booking, capacity, past time, operating hours)
- ✅ Resource not found scenarios
- ✅ Cancellation functionality
- ✅ Status transition validations

**Test Statistics:**
- Total tests: 9
- Test class: `ReservationServiceTest`
- Framework: JUnit 5 + Mockito
- All tests passing ✅

Run tests with:
```bash
mvn test
```

---

## Review System (Bonus Feature)

The API includes a complete review system that allows customers to rate and review restaurants.

### Features

- ✅ **Create Reviews**: Customers can create reviews for completed reservations
- ✅ **Business Rule**: Only reservations with `COMPLETED` status can be reviewed
- ✅ **Average Rating**: Automatic calculation of average rating per restaurant
- ✅ **Review Listing**: Get all reviews for a restaurant

### Review Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reviews` | Create a review for a completed reservation |
| GET | `/api/reviews/restaurant/{id}` | Get all reviews for a restaurant |
| GET | `/api/reviews/restaurant/{id}/average-rating` | Get average rating for a restaurant |

### Business Rules

1. **Only Completed Reservations**: Reviews can only be created for reservations with `COMPLETED` status
2. **One Review Per Reservation**: Each reservation can only have one review
3. **Rating Range**: Ratings must be between 1 and 5 stars
4. **Average Calculation**: Average rating is automatically calculated and included in restaurant responses

### Example

**Create a review:**
```bash
POST http://localhost:8080/api/reviews
Content-Type: application/json

{
  "reservationId": 1,
  "rating": 5,
  "comment": "Excellent food and service!"
}
```

**Get average rating:**
```bash
GET http://localhost:8080/api/reviews/restaurant/1/average-rating
```

---

## Future Enhancements (Bonus Features)

Potential improvements for future versions:

- JWT authentication and authorization
- Smart time slot suggestions
- Automatic table assignment based on party size

---

**Last Updated**: December 2025
