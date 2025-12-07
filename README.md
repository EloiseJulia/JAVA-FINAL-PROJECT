# Restaurant Reservation API

## Author

- **Name:** Jim
- **Student ID:** 2023901704

## Project Description

A RESTful API for managing restaurant reservations built with Spring Boot 3.x. This system allows restaurants to manage tables, customers to make reservations, and ensures business rules like no double-booking are enforced. The API includes JWT authentication, review system, and comprehensive Swagger documentation.

## How to Run

1. Clone the repository
2. Navigate to project folder: `cd reservation-api`
3. Run: `mvn spring-boot:run`
4. API available at: http://localhost:8080
5. Swagger UI: http://localhost:8080/swagger-ui.html
6. H2 Console: http://localhost:8080/h2-console

## API Endpoints

### Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | /api/auth/register | Register a new user | No |
| POST | /api/auth/login | Login and get JWT token | No |

### Restaurants

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/restaurants | Get all restaurants | No |
| GET | /api/restaurants/{id} | Get restaurant by ID | No |
| POST | /api/restaurants | Create a restaurant | No |
| PUT | /api/restaurants/{id} | Update a restaurant | No |
| DELETE | /api/restaurants/{id} | Delete a restaurant | No |
| GET | /api/restaurants/{id}/tables | Get tables of a restaurant | No |
| GET | /api/restaurants/{id}/availability | Check availability | No |

### Tables

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/tables/{id} | Get table by ID | No |
| POST | /api/restaurants/{restaurantId}/tables | Create a table for a restaurant | No |
| PUT | /api/tables/{id} | Update a table | No |
| DELETE | /api/tables/{id} | Delete a table | No |

**Note:** To get all tables for a restaurant, use `GET /api/restaurants/{id}/tables` (listed under Restaurants section).

### Reservations

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/reservations | Get all reservations | Yes |
| GET | /api/reservations/{id} | Get reservation by ID | Yes |
| POST | /api/reservations | Create a reservation | Yes |
| PUT | /api/reservations/{id} | Update a reservation | Yes |
| PUT | /api/reservations/{id}/cancel | Cancel a reservation | Yes |
| PUT | /api/reservations/{id}/confirm | Confirm a reservation | Yes |
| PUT | /api/reservations/{id}/complete | Complete a reservation | Yes |

### Customers

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/customers | Get all customers | No |
| GET | /api/customers/{id} | Get customer by ID | No |
| POST | /api/customers | Register a customer | No |
| PUT | /api/customers/{id} | Update customer info | No |
| DELETE | /api/customers/{id} | Delete a customer | No |
| GET | /api/customers/{id}/reservations | Get customer's reservations | No |

### Reviews

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/reviews | Get all reviews | Yes |
| GET | /api/reviews/{id} | Get review by ID | Yes |
| POST | /api/reviews | Create a review | Yes |
| GET | /api/reviews/restaurants/{restaurantId} | Get reviews by restaurant | Yes |
| GET | /api/reviews/customers/{customerId} | Get reviews by customer | Yes |
| GET | /api/reviews/restaurants/{restaurantId}/average-rating | Get average rating | Yes |

## Authentication

The API uses JWT (JSON Web Token) for authentication. To access protected endpoints:

1. Register a new user via `POST /api/auth/register`
2. Login via `POST /api/auth/login` to receive a JWT token
3. Include the token in the `Authorization` header: `Bearer <token>`

Protected endpoints require a valid JWT token in the request header. All `/api/reservations/**` and `/api/reviews/**` endpoints require authentication.

## Design Decisions

### Entity Relationships

```
Restaurant (1) ──── (N) Table (1) ──── (N) Reservation (N) ──── (1) Customer
                                                                    │
                                                                    │
                                                              (1) ──── (1) User
                                                                    │
                                                                    │
                                                              (1) ──── (1) Review
```

**Why this structure?**

- **Restaurant → Table (One-to-Many):** A restaurant has multiple tables with different capacities, allowing flexible table management per restaurant.

- **Table → Reservation (One-to-Many):** A table can have multiple reservations over time, but only one active reservation per time slot (enforced by business logic).

- **Reservation → Customer (Many-to-One):** A customer can make multiple reservations, enabling reservation history tracking.

- **Customer → User (One-to-One):** Each customer has one user account for authentication. This separation allows customer data management independent of authentication.

- **Reservation → Review (One-to-One):** Each completed reservation can have exactly one review, ensuring data integrity and preventing duplicate reviews.

### Availability Checking

**How it works:**

The `/api/restaurants/{id}/availability` endpoint currently returns all tables for a restaurant on a given date. When creating or updating a reservation, the system checks for conflicts using:

- Custom JPA query `existsConflictingActiveReservation()` that checks for same table, date, and time
- Only PENDING and CONFIRMED reservations are considered "active" - COMPLETED and CANCELLED reservations don't block new bookings
- Conflict detection happens at both creation and update time

**Implementation approach:**
- Database-level query for efficient conflict detection
- Excludes current reservation when updating (using `excludeId` parameter)
- Returns boolean for fast conflict checking

**Note:** The availability endpoint currently returns all tables. The repository includes `findAvailableTables()` method that can filter tables based on capacity and exclude tables with active reservations, which can be extended for real-time availability checking in the future.

### Status Flow

**Valid transitions:**
- `PENDING` → `CONFIRMED` (via confirm endpoint)
- `CONFIRMED` → `COMPLETED` (via complete endpoint)
- `PENDING` or `CONFIRMED` → `CANCELLED` (via cancel endpoint)

**Why this flow?**
- **PENDING:** Initial state when reservation is created
- **CONFIRMED:** Restaurant has confirmed the reservation
- **COMPLETED:** Reservation has been fulfilled (can be reviewed)
- **CANCELLED:** Reservation was cancelled (can happen from PENDING or CONFIRMED)

Invalid transitions throw `ConflictException` with clear error messages. The state machine is implemented explicitly in `applyStatusTransition()` method for maintainability.

### Architecture

**Three-Layer Architecture:**

1. **Controller Layer:** HTTP request handling, input validation, Swagger documentation
2. **Service Layer:** Business logic implementation, transaction management, business rule validation
3. **Repository Layer:** Data access using Spring Data JPA, custom queries for complex operations

**Key Design Patterns:**
- **DTO Pattern:** Request/Response DTOs separate API contract from internal entities
- **Exception Handling:** Custom exceptions with `GlobalExceptionHandler` for proper HTTP status codes
- **Constants:** Magic numbers replaced with named constants (e.g., `MIN_TABLE_CAPACITY`, `DEFAULT_RATING`)

## Challenges & Solutions

### Challenge 1: Preventing Double-Booking

**Problem:** How to efficiently check if a table is already booked at a specific time?

**Solution:**
- Created custom JPA query `existsConflictingActiveReservation()` that checks for conflicts in a single database query
- Only considers PENDING and CONFIRMED reservations as "active"
- Excludes the current reservation when updating (using `excludeId` parameter)
- **Key Insight:** Using a database-level query is more efficient than fetching all reservations and checking in Java.

### Challenge 2: Status Transition Validation

**Problem:** Ensuring only valid status transitions are allowed (e.g., PENDING → CONFIRMED, not PENDING → COMPLETED).

**Solution:**
- Implemented `applyStatusTransition()` method with explicit state machine logic
- Each valid transition is explicitly checked
- Throws `ConflictException` for invalid transitions
- **Key Insight:** Explicit state machine is more maintainable than complex conditional logic.

### Challenge 3: Method Length and Code Quality

**Problem:** Initial `updateReservation()` method was too long and violated Clean Code principles.

**Solution:**
- Extracted `UpdateContext` record to hold update parameters
- Created separate methods: `extractUpdateContext()`, `validateUpdateRequest()`, `applyUpdates()`
- Result: All methods now ≤25 lines, following Clean Code principles
- **Key Insight:** Using Java records for data transfer objects simplifies code and improves readability.

### Challenge 4: Magic Numbers

**Problem:** Hard-coded values scattered throughout code.

**Solution:**
- Created constants: `MIN_TABLE_CAPACITY = 1`, `DEFAULT_RATING = 0.0`
- All magic numbers replaced with named constants
- Improves maintainability and makes code self-documenting

### Challenge 5: JWT Authentication Integration

**Problem:** Integrating JWT authentication with Spring Security while keeping some endpoints public.

**Solution:**
- Configured `SecurityConfig` with public endpoints (`/api/auth/**`, Swagger, H2 console) and protected endpoints (`/api/reservations/**`, `/api/reviews/**`)
- Created `JwtAuthenticationFilter` to extract and validate JWT tokens
- **Key Insight:** Flexible security configuration allows public browsing while protecting sensitive operations.

### Challenge 6: Review System Business Rules

**Problem:** Ensuring reviews can only be created for COMPLETED reservations and only one review per reservation.

**Solution:**
- Added `validateReservationStatus()` to check reservation is COMPLETED
- Added `validateReviewNotExists()` to check no review already exists
- Both validations happen before creating review with clear error messages

---

*This project is developed as a final exam for Java course.*
