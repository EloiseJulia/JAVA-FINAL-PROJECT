# Restaurant Reservation API

## Author

- Name: [Your Name]
- Student ID: [Your ID]

## Project Description

This API implements a complete restaurant reservation system that allows customers to register, browse restaurants and their available tables, and create/cancel reservations—all while enforcing critical business rules such as capacity limits, operating hours, and prevention of double bookings. The system is built as a stateless RESTful service using Spring Boot and an in-memory H2 database for rapid development and testing.

## How to Run

1. Clone the repository
2. Navigate to the project folder
3. Run: `./mvnw spring-boot:run` (or `mvn spring-boot:run` if Maven is installed)
4. The API will be available at: [http://localhost:8080](http://localhost:8080)

> 💡 Access the H2 console at [http://localhost:8080/h2-console](http://localhost:8080/h2-console) with JDBC URL `jdbc:h2:mem:testdb`, username `sa`, and empty password.

## API Endpoints

### Restaurants

| Method | Endpoint                              | Description                          |
| ------ | ------------------------------------- | ------------------------------------ |
| GET    | `/api/restaurants`                    | Get all restaurants                  |
| GET    | `/api/restaurants/{id}`               | Get restaurant details with tables   |
| GET    | `/api/restaurants/{id}/availability`  | Check table availability at a specific time (`?timeSlot=2025-12-10T19:00:00`) |

### Tables

| Method | Endpoint            | Description             |
| ------ | ------------------- | ----------------------- |
| GET    | `/api/tables/{id}`  | Get detailed table info |

### Customers

| Method | Endpoint             | Description         |
| ------ | -------------------- | ------------------- |
| POST   | `/api/customers`     | Register new customer |
| GET    | `/api/customers/{id}`| View customer profile |

### Reservations

| Method | Endpoint                                | Description                     |
| ------ | --------------------------------------- | ------------------------------- |
| POST   | `/api/reservations`                     | Create a new reservation        |
| GET    | `/api/reservations/{id}`                | Get reservation details         |
| PATCH  | `/api/reservations/{id}/cancel`         | Cancel a reservation            |
| GET    | `/api/reservations/customer/{customerId}`| Get customer’s reservation history |

## Design Decisions

### Entity Structure
- **Aggregate Roots**: `Restaurant`, `Customer`, and `Reservation` are treated as aggregate roots. `Table` is owned by `Restaurant` but exposed independently for flexibility.
- **Immutability**: Reservation time and table cannot be changed after creation—only cancellation is allowed, ensuring data integrity.
- **Status Flow**: Reservations follow a simple lifecycle: `PENDING` → `CONFIRMED` (auto-confirmed on creation) → `CANCELLED`. This avoids complex state transitions while meeting requirements.

### Availability Checking
- Implemented via a service method that:
    1. Validates the requested time is in the future and within restaurant opening hours.
    2. Queries existing reservations for the same table at the same time slot.
    3. Returns availability based on absence of conflicts and guest count ≤ table capacity.
- The `/availability` endpoint returns a list of available tables (or boolean per table), enabling frontend selection.

### Business Rule Enforcement
- All rules are enforced in the **service layer**, not the controller, to ensure consistency.
- Custom `BusinessException` is thrown for rule violations (e.g., over capacity, past time) and mapped to HTTP 409 (Conflict) or 400 (Bad Request) via `GlobalExceptionHandler`.

## Challenges & Solutions

### Challenge 1: Preventing Double Bookings in Concurrent Requests
**Problem**: Two requests could simultaneously check availability and both succeed, causing a double booking.  
**Solution**: Used database-level uniqueness constraint on `(table_id, reservation_time)` and optimistic locking. Combined with transaction isolation (`@Transactional`), this ensures atomicity.

### Challenge 2: Time Zone Handling
**Problem**: Should the system use local time or UTC?  
**Solution**: Accepted ISO 8601 timestamps in request bodies (assumed to be in the restaurant’s local time zone). Since the current scope doesn’t involve multiple time zones, we store and compare times as-is without conversion.

### Challenge 3: Clear Error Communication
**Problem**: Clients need actionable error messages (e.g., “Table full” vs “Outside opening hours”).  
**Solution**: Created distinct exception types (e.g., `CapacityExceededException`, `OutsideOperatingHoursException`) and mapped them to user-friendly messages in the global handler.

### Challenge 4: Testing Complex Scenarios
**Problem**: Validating business rules requires precise test data and time control.  
**Solution**: Used `api-test.http` with dynamic variables (`{{customerId}}`) and fixed future dates. For unit tests, mocked `Clock` to simulate past/future times reliably.