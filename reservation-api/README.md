# Restaurant Reservation API

A production-ready Restaurant Reservation System built with Spring Boot 3.5.8 and Java 21.

**Course:** Java Programming (OOP) - Spring Boot  
**Project Type:** Final Exam Project

## Author

- Name: 张沈宁 (Eloise)
- Student ID: 2023900907

## Project Overview

This API enables customers to browse restaurants, check table availability, and make reservations. Restaurant owners can manage their tables and track bookings.

This is a real-world scenario system similar to what exists in production at companies like OpenTable, TheFork, or Resy. The API powers mobile apps and websites for restaurant reservation management.

## Technology Stack

- **Spring Boot**: 3.5.8
- **Java**: 21
- **Database**: H2 (in-memory)
- **ORM**: Spring Data JPA
- **Security**: Spring Security with JWT
- **Documentation**: SpringDoc OpenAPI 2.8.0 (Swagger)
- **Testing**: JUnit 5, Mockito

## Project Structure

```
com.restaurant.reservation_api/
├── controller/          # REST Controllers (HTTP handling only)
├── service/            # Business Logic Layer
├── repository/         # Data Access Layer (Spring Data JPA)
├── model/
│   ├── entity/        # JPA Entities (Customer, Restaurant, Table, Reservation, Review, User)
│   └── enums/         # Enums (ReservationStatus, Role)
├── dto/
│   ├── request/       # Request DTOs (input validation)
│   └── response/      # Response DTOs (output formatting)
├── exception/         # Custom Exceptions & GlobalExceptionHandler
└── config/            # Configuration Classes (Security, JWT, OpenAPI, Constants)
```

### Entity Relationships

The data model follows these relationships:

- **Restaurant** (1) ──< (N) **Table**: One restaurant has many tables
- **Table** (1) ──< (N) **Reservation**: One table can have many reservations (at different times)
- **Customer** (1) ──< (N) **Reservation**: One customer can make many reservations
- **Reservation** (1) ──< (1) **Review**: One reservation can have one review (optional)
- **Restaurant** (1) ──< (N) **Review**: One restaurant can have many reviews
- **Customer** (1) ──< (N) **Review**: One customer can write many reviews
- **User**: Separate entity for authentication (JWT), not directly linked to Customer

## Features

### Core Features
- Restaurant management (view all, view details, check availability)
- Reservation management (create, view, cancel, view history)
- Customer management (register, view profile)
- Business rules enforcement (no double-booking, capacity checks, opening hours)

### Bonus Features
- JWT Authentication with role-based access control
- Review System (customers can review restaurants after completed reservations)
- Unit Tests with JUnit 5 and Mockito
- Swagger/OpenAPI documentation

## Running the Application

1. Prerequisites:
   - Java 21
   - Maven 3.6+

2. Navigate to the project directory:
   ```bash
   cd reservation-api
   ```

3. Build the project:
   ```bash
   mvn clean install
   ```

4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

5. Access points:
   - API Base URL: `http://localhost:8080/api`
   - Swagger UI: `http://localhost:8080/swagger-ui/index.html` or `http://localhost:8080/swagger-ui.html`
   - OpenAPI Spec: `http://localhost:8080/v3/api-docs`
   - H2 Console: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:restaurantdb`
     - Username: `sa`
     - Password: (leave empty)

## API Endpoints

### Authentication

| Method | Endpoint | Description | Authentication |
|---------|----------|-------------|----------------|
| POST | `/api/auth/register` | Register a new user | Public |
| POST | `/api/auth/login` | Login and get JWT token | Public |

### Restaurants

| Method | Endpoint | Description | Authentication |
|---------|----------|-------------|----------------|
| GET | `/api/restaurants` | Get all restaurants | Public |
| GET | `/api/restaurants/{id}` | Get restaurant details | Public |
| GET | `/api/restaurants/{id}/availability?date=YYYY-MM-DD` | Check availability | Public |
| GET | `/api/restaurants/{id}/tables` | Get restaurant tables | Public |
| POST | `/api/restaurants` | Create a new restaurant | Admin only |

### Customers

| Method | Endpoint | Description | Authentication |
|---------|----------|-------------|----------------|
| POST | `/api/customers` | Register a new customer | Public |
| GET | `/api/customers/{id}` | Get customer profile | Public |

### Reservations

| Method | Endpoint | Description | Authentication |
|---------|----------|-------------|----------------|
| POST | `/api/reservations` | Create a new reservation | JWT required |
| GET | `/api/reservations/{id}` | Get reservation details | JWT required |
| PUT | `/api/reservations/{id}/cancel` | Cancel a reservation | JWT required |
| GET | `/api/reservations/customers/{customerId}` | Get customer's reservations | JWT required |

### Reviews

| Method | Endpoint | Description | Authentication |
|---------|----------|-------------|----------------|
| POST | `/api/reviews` | Create a review (requires completed reservation) | JWT required |
| GET | `/api/reviews/restaurants/{restaurantId}` | Get restaurant reviews | Public |
| GET | `/api/reviews/customers/{customerId}` | Get customer reviews | Public |

## Business Rules

1. **No Double-Booking**: A table cannot be reserved twice for the same time slot
2. **Capacity Check**: Number of guests must not exceed table capacity
3. **Opening Hours**: Reservations only during restaurant operating hours
4. **No Past Reservations**: Cannot book for dates/times in the past
5. **Cancellation Rules**: Can only cancel PENDING or CONFIRMED reservations
6. **Review Rules**: Only customers with COMPLETED reservations can review

## Design Decisions

### Time Slot Management
- Reservations use 2-hour time slots (configurable via `Constants.RESERVATION_SLOT_DURATION_HOURS`)
- Availability is checked based on slot overlap
- Prevents double-booking by checking time conflicts
- Ensures entire reservation slot fits within restaurant operating hours

### Reservation Status Flow
```
        ┌─────────────┐
        │   PENDING   │  (Initial state when created)
        └──────┬──────┘
               │
       ┌───────┴───────┐
       ▼               ▼
┌─────────────┐  ┌─────────────┐
│  CONFIRMED  │  │  CANCELLED  │  (Can cancel from PENDING or CONFIRMED)
└──────┬──────┘  └─────────────┘
       │
       ▼
┌─────────────┐
│  COMPLETED  │  (After reservation time has passed)
└─────────────┘
```

**Status Transition Rules:**
- Only PENDING or CONFIRMED reservations can be cancelled
- COMPLETED reservations cannot be cancelled
- Reviews can only be created for COMPLETED reservations

### Architecture
- **3-Layer Architecture**: Controller → Service → Repository
  - **Controller Layer**: Handles HTTP requests/responses, input validation, authentication
  - **Service Layer**: Contains all business logic, validation, and orchestration
  - **Repository Layer**: Data access using Spring Data JPA
- **DTO Pattern**: Entities are never exposed directly to API
  - Request DTOs: Validate input at API boundary
  - Response DTOs: Control output format and hide internal structure
- **Custom Exceptions**: Business-specific exceptions with proper HTTP status codes
  - `ResourceNotFoundException` → 404 Not Found
  - `ConflictException` → 409 Conflict (business rule violations)
  - `ValidationException` → 400 Bad Request
  - `UnauthorizedException` → 401 Unauthorized
- **Global Exception Handler**: Centralized error handling via `@RestControllerAdvice`
  - Consistent error response format
  - Proper HTTP status code mapping
  - Meaningful error messages (no stack traces exposed)

### Security
- JWT-based authentication using `io.jsonwebtoken` library
- Role-based access control (ADMIN, USER)
- Password encryption using BCrypt
- Protected endpoints require valid JWT token in `Authorization: Bearer <token>` header
- Public endpoints: authentication, restaurant browsing, customer registration

### Code Quality & Clean Code Principles

This project strictly follows Clean Code principles:

#### Naming Conventions
- **Classes**: PascalCase (e.g., `ReservationService`, `GlobalExceptionHandler`)
- **Methods/Variables**: camelCase (e.g., `createReservation`, `reservationDateTime`)
- **Constants**: UPPER_SNAKE_CASE (e.g., `RESERVATION_SLOT_DURATION_HOURS`, `MAX_RATING`)
- **Packages**: lowercase (e.g., `com.restaurant.reservation_api.service`)

#### Method Length
- **Target**: ≤ 25 lines per method (most methods follow this)
- **Maximum**: 35 lines (only for complex validation or mapping logic)
- **Refactoring**: Methods exceeding 35 lines are refactored into smaller, focused methods

#### Code Quality Rules
- ✅ **No Magic Numbers**: All constants defined in `Constants` class
  - Reservation slot duration: `Constants.RESERVATION_SLOT_DURATION_HOURS = 2`
  - Rating range: `Constants.MIN_RATING = 1`, `Constants.MAX_RATING = 5`
  - JWT expiration: `Constants.JWT_EXPIRATION_MS = 86400000`
- ✅ **No Code Duplication**: DRY principle followed throughout
- ✅ **Meaningful Names**: Self-documenting code with descriptive method/variable names
- ✅ **Single Responsibility**: Each class has one clear purpose
- ✅ **Proper Encapsulation**: All entity fields are private with getters/setters only where needed
- ✅ **Immutable DTOs**: Request and Response DTOs use records (Java 21) for immutability

#### Validation
- **Input Validation**: All inputs validated using Bean Validation annotations
  - `@NotNull`, `@NotBlank`, `@Min`, `@Max`, `@Email`, `@Pattern`
- **Business Rule Validation**: Enforced in Service layer
- **Clear Error Messages**: Validation errors return meaningful messages to clients

## Testing

### API Tests (api-tests.http)

The `api-tests.http` file contains comprehensive API test scenarios demonstrating:

**Happy Path Scenarios:**
- ✅ Create restaurant with tables
- ✅ Register customer
- ✅ Check availability (available)
- ✅ Make reservation successfully
- ✅ View reservation details
- ✅ Cancel reservation
- ✅ View customer history
- ✅ Create review for completed reservation

**Business Rule Violations:**
- ✅ Double-booking same table/time → 409 Conflict
- ✅ Booking in the past → 400 Bad Request
- ✅ Exceeding table capacity → 400 Bad Request
- ✅ Booking outside operating hours → 400 Bad Request
- ✅ Cancel completed reservation → 409 Conflict
- ✅ Review without completed reservation → 409 Conflict

**Validation Errors:**
- ✅ Missing required fields → 400 Bad Request
- ✅ Invalid email format → 400 Bad Request
- ✅ Invalid date format → 400 Bad Request
- ✅ Negative values → 400 Bad Request

**Not Found Scenarios:**
- ✅ Restaurant not found → 404
- ✅ Reservation not found → 404
- ✅ Customer not found → 404

**Usage:**
Use the `api-tests.http` file with REST Client extension in VS Code or IntelliJ IDEA. The file includes:
- Authentication flow (register → login → use token)
- All CRUD operations
- Error scenario testing
- Business rule validation

### Unit Tests

Run unit tests with:
```bash
cd reservation-api
mvn test
```

**Test Coverage:**

The project includes comprehensive unit tests using JUnit 5 and Mockito (47 tests total):

1. **ReservationServiceTest** (`ReservationServiceTest.java`) - 7 tests
   - Tests business logic for reservation creation
   - Validates double-booking prevention
   - Tests capacity validation
   - Tests operating hours validation
   - Tests cancellation rules
   - Tests past reservation prevention

2. **ReviewServiceTest** (`ReviewServiceTest.java`) - 5 tests
   - Tests review creation validation
   - Validates that only completed reservations can be reviewed
   - Tests duplicate review prevention
   - Tests rating range validation

3. **AuthServiceTest** (`AuthServiceTest.java`) - 4 tests
   - Tests user registration
   - Tests login authentication
   - Tests JWT token generation
   - Tests password encryption

4. **TableServiceTest** (`TableServiceTest.java`) - 8 tests
   - Tests table creation and retrieval
   - Tests table capacity validation
   - Tests restaurant-table relationships

5. **RestaurantServiceTest** (`RestaurantServiceTest.java`) - 11 tests
   - Tests restaurant CRUD operations
   - Tests restaurant validation
   - Tests restaurant existence checks

6. **AvailabilityServiceTest** (`AvailabilityServiceTest.java`) - 11 tests
   - Tests time slot generation
   - Tests availability calculation
   - Tests conflict detection logic

**Test Structure:**
- Uses `@ExtendWith(MockitoExtension.class)` for Mockito integration
- Mocks repository dependencies using `@Mock`
- Injects mocks into service using `@InjectMocks`
- Follows Given-When-Then pattern for test readability
- Tests both success cases and error cases

**Total Test Count:** 47 tests (46 service layer tests + 1 application context test)

## Database Schema

The application uses an in-memory H2 database with the following entities:

### Entities

1. **Customer**
   - Fields: `id`, `name`, `email` (unique), `phone`, `createdAt`
   - Relationships: One-to-Many with Reservations and Reviews
   - Validation: Email format, phone pattern validation

2. **Restaurant**
   - Fields: `id`, `name`, `address`, `phone`, `openingTime`, `closingTime`
   - Relationships: One-to-Many with Tables and Reviews
   - Validation: Required fields, phone pattern, time validation

3. **Table**
   - Fields: `id`, `tableNumber`, `capacity`, `restaurant` (Many-to-One)
   - Relationships: Many-to-One with Restaurant, One-to-Many with Reservations
   - Validation: Capacity must be positive

4. **Reservation**
   - Fields: `id`, `reservationDateTime`, `numberOfGuests`, `status`, `customer` (Many-to-One), `table` (Many-to-One), `createdAt`
   - Relationships: Many-to-One with Customer and Table, One-to-One with Review
   - Status: PENDING, CONFIRMED, COMPLETED, CANCELLED (enum)
   - Validation: Date/time not in past, guests count positive

5. **Review**
   - Fields: `id`, `rating` (1-5), `comment`, `customer` (Many-to-One), `restaurant` (Many-to-One), `reservation` (One-to-One)
   - Relationships: Many-to-One with Customer and Restaurant, One-to-One with Reservation
   - Validation: Rating range (1-5), requires completed reservation

6. **User**
   - Fields: `id`, `username` (unique), `email` (unique), `password` (encrypted), `role` (enum)
   - Relationships: None (separate authentication system)
   - Roles: ADMIN, USER (enum)
   - Implements `UserDetails` for Spring Security integration

### Database Configuration

- **Type**: H2 In-Memory Database
- **DDL Mode**: `create-drop` (schema recreated on each startup)
- **Console**: Enabled at `/h2-console`
- **Connection**: JDBC URL `jdbc:h2:mem:restaurantdb`, Username `sa`, Password (empty)
- **Time Zone**: UTC (configured in `application.properties`)

## Sample Data

On application startup, sample data is automatically created via `DataInitializer`:

- **3 Sample Restaurants** with different operating hours and table configurations:
  - Each restaurant has multiple tables with varying capacities (2, 4, 6, 8 guests)
  - Different opening/closing times for testing operating hours validation
- **2 Sample Customers** with valid contact information:
  - John Doe (email: `john.doe@example.com`)
  - Jane Smith (email: `jane.smith@example.com`)
- **3 Sample Users** (User emails match Customer emails for review functionality):
  - Admin User:
    - Username: `admin`
    - Email: `admin@restaurant.com`
    - Password: `admin123`
    - Role: `ADMIN`
  - John Doe User (matches John Doe customer):
    - Username: `johndoe`
    - Email: `john.doe@example.com`
    - Password: `user123`
    - Role: `USER`
  - Jane Smith User (matches Jane Smith customer):
    - Username: `janesmith`
    - Email: `jane.smith@example.com`
    - Password: `user123`
    - Role: `USER`

## Implementation Highlights

### Key Features Implemented

1. **Automatic Table Assignment**: When creating a reservation, the system automatically finds and assigns an available table that can accommodate the number of guests
2. **Time Slot Conflict Detection**: Prevents double-booking by checking for overlapping time slots
3. **Operating Hours Validation**: Ensures reservations are only made during restaurant operating hours, accounting for reservation slot duration
4. **Status-Based Business Rules**: Reservation status transitions are enforced (e.g., only cancellable reservations can be cancelled)
5. **Review Validation**: Reviews can only be created for completed reservations, preventing duplicate reviews

### Technical Highlights

- **Java 21 Features**: Uses records for immutable DTOs, pattern matching where applicable
- **Spring Boot 3.5.8**: Latest stable version with enhanced security and performance
- **JWT Authentication**: Stateless authentication with configurable expiration
- **OpenAPI Documentation**: Auto-generated API documentation via Swagger UI
- **Comprehensive Error Handling**: Custom exceptions with proper HTTP status codes
- **Transaction Management**: `@Transactional` annotations ensure data consistency
- **Lazy Loading**: JPA relationships use `FetchType.LAZY` for performance optimization

## API Documentation

Interactive API documentation is available via Swagger UI:
- **URL**: `http://localhost:8080/swagger-ui/index.html` or `http://localhost:8080/swagger-ui.html`
- **OpenAPI Spec**: `http://localhost:8080/v3/api-docs`

The Swagger UI provides:
- Complete API endpoint listing
- Request/response schemas
- Try-it-out functionality
- Authentication support (JWT token input)

## Development Notes

### Constants Configuration

All magic numbers are centralized in `Constants.java`:
- `RESERVATION_SLOT_DURATION_HOURS = 2`: Reservation time slot duration
- `MIN_RATING = 1`, `MAX_RATING = 5`: Review rating range
- `JWT_EXPIRATION_MS = 86400000`: JWT token expiration (24 hours)

### Exception Handling Strategy

- **GlobalExceptionHandler**: Centralized exception handling using `@RestControllerAdvice`
- **Custom Exceptions**: Business-specific exceptions extend base `BusinessException`
- **HTTP Status Mapping**:
  - 400 Bad Request: Validation errors
  - 401 Unauthorized: Authentication required
  - 404 Not Found: Resource not found
  - 409 Conflict: Business rule violations
  - 500 Internal Server Error: Unexpected errors (with logging, no stack trace exposed)

### Validation Strategy

- **Layer 1 - DTO Validation**: Bean Validation annotations on Request DTOs
- **Layer 2 - Service Validation**: Business rule validation in Service layer
- **Layer 3 - Entity Validation**: JPA constraints on entities

## Challenges & Solutions

### Challenge 1: Time Slot Conflict Detection

**Problem:** Preventing double-booking required checking if two time slots overlap, which is more complex than simple equality checks.

**Solution:** Implemented interval intersection logic in `AvailabilityService.checkTableAvailability()`. Two time slots overlap if `start1 < end2 AND start2 < end1`. This ensures accurate conflict detection even when reservation slots have duration (2 hours).

### Challenge 2: Automatic Table Assignment

**Problem:** When creating a reservation, the system needed to automatically find and assign an available table that can accommodate the number of guests, while also checking for time conflicts.

**Solution:** Implemented a two-step process in `ReservationService.findAvailableTable()`:
1. First filter tables by capacity using `TableService.findAvailableTablesForReservation()`
2. Then check each candidate table for time slot availability using `AvailabilityService.checkTableAvailability()`
This ensures both capacity and time availability are validated before assignment.

### Challenge 3: Operating Hours Validation with Slot Duration

**Problem:** Reservations must fit entirely within restaurant operating hours, not just start within them. A 2-hour reservation starting at 21:00 would end at 23:00, which might be outside closing time.

**Solution:** Modified `ReservationService.validateRestaurantOperatingHours()` to check that the reservation time is between `openingTime` and `(closingTime - slotDuration)`. This ensures the entire reservation slot fits within operating hours.

### Challenge 4: JWT Authentication Integration

**Problem:** Integrating JWT authentication with Spring Security while maintaining clean separation between authentication (User entity) and business entities (Customer entity).

**Solution:** Created separate `User` entity for authentication that implements `UserDetails`. Customer entity remains separate for business logic. `JwtAuthenticationFilter` extracts and validates tokens, while `SecurityConfig` configures protected endpoints. This maintains clear separation of concerns.

### Challenge 5: Review Validation for Completed Reservations Only

**Problem:** Ensuring reviews can only be created for completed reservations, and preventing duplicate reviews for the same reservation.

**Solution:** Implemented `ReviewService.validateReviewEligibility()` that checks:
1. Customer owns the reservation
2. Reservation status is COMPLETED
3. No existing review for the reservation (checked via `ReviewRepository.findByReservationId()`)

### Challenge 6: Method Length and Code Quality

**Problem:** Some business logic methods could become too long, violating the ≤25 lines requirement.

**Solution:** Refactored complex methods into smaller, focused private methods. For example, `ReservationService.createReservation()` delegates to `validateReservationDateTime()`, `validateRestaurantOperatingHours()`, and `findAvailableTable()`. This keeps methods under 25 lines while maintaining readability.

## License

This project is created for educational purposes as part of the Java Programming (OOP) - Spring Boot course.


