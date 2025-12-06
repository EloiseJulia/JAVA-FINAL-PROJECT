# Restaurant Reservation API

## Author

- Name: Benyuan Dai
- Student ID: 2023902791

## Project Description

This is a restaurant reservation system API based on Spring Boot, which realizes the complete functions of restaurant management, table inquiry, real-time usability check and reservation. The system adopts JWT token authentication, and supports user registration and login and role rights management (USER/ADMIN). It includes strict business rule verification, such as preventing double booking, capacity check, business time limit, etc.

## How to Run

1. Clone the repository

   ```bash
   git clone https://gitee.com/professor_baptiste/java-final-project.git
   ```

2. Navigate to project folder

   ```bash
   git checkout 2023902791
   # No need to use the cd, it is already in the project folder.
   ```

3. Run: `mvn spring-boot:run`

4. API available at: [http://localhost:8080](http://localhost:8080/)

5. H2 Console available at: http://localhost:8080/h2-console

## API Endpoints

### Authentication

| Method | Endpoint             | Description           | Authentication |
| :----- | :------------------- | :-------------------- | :------------- |
| POST   | `/api/auth/register` | Register new user     | Public         |
| POST   | `/api/auth/login`    | Login user            | Public         |
| GET    | `/api/auth/me`       | Get current user info | Authenticated  |

### Restaurants

| Method | Endpoint                             | Description              | Authentication |
| :----- | :----------------------------------- | :----------------------- | :------------- |
| POST   | `/api/restaurants`                   | Create restaurant        | ADMIN          |
| GET    | `/api/restaurants`                   | Get all restaurants      | Public         |
| GET    | `/api/restaurants?city={city}`       | Get restaurants by city  | Public         |
| GET    | `/api/restaurants/{id}`              | Get restaurant by ID     | Public         |
| GET    | `/api/restaurants/{id}/tables`       | Get restaurant tables    | Public         |
| GET    | `/api/restaurants/{id}/availability` | Check table availability | Public         |

### Reservations

| Method | Endpoint                                      | Description                     | Authentication |
| :----- | :-------------------------------------------- | :------------------------------ | :------------- |
| POST   | `/api/reservations`                           | Create reservation              | USER           |
| GET    | `/api/reservations/{id}`                      | Get reservation by ID           | USER           |
| GET    | `/api/reservations/my-reservations`           | Get user's reservations         | USER           |
| GET    | `/api/reservations/restaurant/{restaurantId}` | Get all restaurant reservations | ADMIN          |
| PUT    | `/api/reservations/{id}/confirm`              | Confirm reservation             | ADMIN          |
| PUT    | `/api/reservations/{id}/cancel`               | Cancel reservation              | USER           |
| PUT    | `/api/reservations/{id}/complete`             | Complete reservation            | ADMIN          |

## Design Decisions

### Entity Structure

- **Restaurant** ↔ **DiningTable **(One-to-many) : One restaurant has multiple tables
- **User** ↔ **Reservation** (One-to-many) : One user can have multiple reservations
- **DiningTable** ↔ **Reservation** (One-to-many) : One table can have multiple reservations (at different times)
- JPA object-relational mapping with complete validation annotations
- See ERD.md for more details. - [click me](./docs/ERD.md)

### Availability Checking

1. **Time Overlap Detection**: Custom query method to check if a table has non-cancelled reservations in the same time slot
2. **Capacity Validation**: Number of guests cannot exceed table capacity
3. **Operating Hours Validation**: Reservation time must be within restaurant operating hours
4. **Future Time Validation**: Cannot book reservations in the past

### Status Flow

State machine pattern for reservation status management:

- **PENDING** → **CONFIRMED** (Admin confirmation)
- **PENDING** → **CANCELLED** (User or admin cancellation)
- **CONFIRMED** → **COMPLETED** (Admin marks as completed)
- **CONFIRMED** → **CANCELLED** (User or admin cancellation)

```text
      ┌─────────┐
      │ PENDING │───┐
      └─────────┘   │
           │        │
    ┌──────▼──────┐ │
    │  CONFIRMED  │ │
    └──────┬──────┘ │
           │        │
    ┌──────▼──────┐ │
    │  COMPLETED  │ │
    └─────────────┘ │
                    │
             ┌──────▼──────┐
             │  CANCELLED  │
             └─────────────┘
```

### Security Design

1. **JWT Authentication**: Stateless authentication suitable for RESTful APIs
2. **BCrypt Encryption**: Secure password storage
3. **Role-Based Access Control**:
   - USER: Can only manage own reservations
   - ADMIN: Can manage all restaurants and reservations
4. **Input Validation**: Bean Validation ensures data integrity

## Challenges & Solutions

### 1. Preventing Double Bookings

**Challenge**: Efficient detection of time slot overlaps for the same table
**Solution**: Custom query method in ReservationRepository that checks for time overlaps in a single query

### 2. Business Rule Validation Chain

**Challenge**: Multiple business rules need validation during reservation creation (capacity, time, conflicts, etc.)
**Solution**: Validation chain implementation in ReservationService, validating each rule sequentially with clear error messages

### 3. JWT Integration

**Challenge**: Integrating JWT authentication with Spring Security
**Solution**: Created JwtAuthenticationFilter and added JWT validation to Spring Security filter chain

### 4. Data Initialization

**Challenge**: Application needs sample data on startup for testing
**Solution**: Created DataInitializer configuration class using CommandLineRunner to automatically create sample data

### 5. Unified Exception Handling

**Challenge**: Different exception types need different HTTP status codes and error messages
**Solution**: Created GlobalExceptionHandler using @RestControllerAdvice to uniformly handle all exceptions, returning standardized ErrorResponse

## Technical Stack

- **Java 21** - Programming language
- **Spring Boot 3.2.0** - Framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database for development
- **JWT** - Token-based authentication
- **Bean Validation** - Input validation

## Business Rules Implemented

1. ✅ No double-booking (same table, same time)
2. ✅ Capacity validation (guests ≤ table capacity)
3. ✅ Opening hours respected
4. ✅ No past reservations
5. ✅ Proper status transitions
6. ✅ User can only cancel own reservations
7. ✅ ADMIN can manage all restaurants and reservations

## Sample Test Users

Application automatically creates on startup:

- **Regular User**: `testuser` / `password`
- **Admin User**: `admin` / `admin123`

## Testing

Create `api-tests.http` file with API test scenarios:

[click me](./docs/api-tests.http)

## Project Structure

```text
restaurant-reservation-api(JAVA-FINAL-PROJECT)/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── restaurant/
│       │           ├── RestaurantReservationApplication.java
│       │           ├── controller/
│       │           │   ├── AuthController.java
│       │           │   ├── RestaurantController.java
│       │           │   └── ReservationController.java
│       │           ├── service/
│       │           │   ├── RestaurantService.java
│       │           │   ├── ReservationService.java
│       │           │   ├── UserService.java
│       │           │   ├── AvailabilityService.java
│       │           │   └── CustomUserDetailsService.java
│       │           ├── repository/
│       │           │   ├── RestaurantRepository.java
│       │           │   ├── DiningTableRepository.java
│       │           │   ├── ReservationRepository.java
│       │           │   └── UserRepository.java
│       │           ├── model/
│       │           │   ├── entity/
│       │           │   │   ├── Restaurant.java
│       │           │   │   ├── DiningTable.java
│       │           │   │   ├── Reservation.java
│       │           │   │   └── User.java
│       │           │   └── enums/
│       │           │       └── ReservationStatus.java
│       │           ├── dto/
│       │           │   ├── request/
│       │           │   │   ├── CreateRestaurantRequest.java
│       │           │   │   ├── CreateReservationRequest.java
│       │           │   │   ├── RegisterRequest.java
│       │           │   │   └── LoginRequest.java
│       │           │   └── response/
│       │           │       ├── RestaurantResponse.java
│       │           │       ├── TableResponse.java
│       │           │       ├── ReservationResponse.java
│       │           │       └── LoginResponse.java
│       │           ├── exception/
│       │           │   ├── GlobalExceptionHandler.java
│       │           │   ├── ResourceNotFoundException.java
│       │           │   ├── ConflictException.java
│       │           │   ├── ValidationException.java
│       │           │   ├── BusinessException.java
│       │           │   └── ErrorResponse.java
│       │           ├── security/
│       │           │   ├── JwtUtil.java
│       │           │   ├── JwtAuthenticationFilter.java
│       │           │   └── SecurityConfig.java
│       │           └── config/
│       │               └── DataInitializer.java
│       └── resources/
│           └── application.properties
├── docs/
│   ├── api-tests.http
│   └── ERD.md
├── .gitignore
├── README.md
└── pom.xml
```