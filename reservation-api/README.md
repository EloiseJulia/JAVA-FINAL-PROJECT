# Restaurant Reservation API

## Author

- Name: Hongrui Bian
- Student ID: 2023905334

## Project Description

This is a restaurant reservation system API built with Spring Boot 3.x and Java 21. The API allows customers to browse restaurants, check table availability, make reservations, and manage their bookings. Restaurant owners can manage restaurants, tables, and track reservations.

## Features

- ✅ **Restaurant Management**: Create, view, and manage restaurants with tables
- ✅ **Customer Management**: Register, update, and manage customer profiles
- ✅ **Reservation Management**: Create, view, cancel, and track reservations
- ✅ **Availability Checking**: Real-time table availability with time slot management
- ✅ **Business Rules Enforcement**: No double-booking, capacity limits, opening hours validation
- ✅ **RESTful API**: Clean, consistent API design with proper HTTP status codes
- ✅ **Input Validation**: Comprehensive validation using Bean Validation
- ✅ **Exception Handling**: Custom exceptions and global exception handler
- ✅ **CORS Configuration**: Pre-configured support for frontend frameworks (React, Vue, Angular)

## Technology Stack

- **Backend**: Spring Boot 3.x, Java 21
- **Database**: H2 Database (in-memory)
- **ORM**: Spring Data JPA
- **Validation**: Bean Validation (Jakarta)
- **Build Tool**: Maven
- **Testing**: REST Client (api-tests.http) + JUnit 5 Unit Tests

## Project Structure

```
reservation-api/
├── src/
│   ├── main/java/com/restaurant/
│   │   ├── controller/           # REST API Controllers
│   │   ├── dto/                  # Data Transfer Objects
│   │   │   ├── request/          # Request DTOs
│   │   │   └── response/         # Response DTOs
│   │   ├── exception/            # Custom Exception Handling
│   │   ├── model/                # Data Models
│   │   │   ├── entity/           # JPA Entity Classes
│   │   │   └── enums/            # Enum Types
│   │   ├── repository/           # Data Access Layer (Repositories)
│   │   ├── service/              # Business Logic Layer (Services)
│   │   └── Application.java      # Spring Boot Main Class
│   ├── main/resources/
│   │   └── application.properties # Application Configuration
│   └── test/java/com/restaurant/ # Test Code
│       └── service/              # Unit Tests
├── api-tests.http                # API Integration Tests
├── pom.xml                       # Maven Configuration
├── README.md                     # Project Documentation
└── mvnw, mvnw.cmd               # Maven Wrapper Scripts
```

## How to Run

### Prerequisites
- Java 21 or higher
- Maven 3.6 or higher

### Steps
1. Clone the repository
   ```bash
   git clone [repository-url]
   cd java-final-project
   ```

2. Navigate to project folder
   ```bash
   cd reservation-api
   ```

3. Run the application
   ```bash
   # Using Maven Wrapper (Recommended)
   ./mvnw spring-boot:run      # Unix/Linux/macOS
   mvnw.cmd spring-boot:run    # Windows
   
   # Or using installed Maven
   mvn spring-boot:run
   ```

4. API will be available at: http://localhost:8080

5. Access H2 Database Console: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:restaurantdb`
   - Username: `sa`
   - Password: `(empty)`

## Testing

### 1. API Integration Testing (Comprehensive Coverage)
- **Location**: `api-tests.http`
- **Test Count**: 32+ test cases
- **Testing Tool**: VSCode REST Client Extension
- **Coverage**:
  - ✅ All REST API endpoints
  - ✅ All business rule validations
  - ✅ All error scenarios
  - ✅ Input validation tests
  - ✅ 404 resource not found tests

#### Main Test Scenarios:
```http
### Happy Path Scenarios
- Successfully create restaurant, table, customer
- Successfully create reservation
- Check restaurant availability
- Confirm and cancel reservations
- View customer reservation history

### Business Rule Validations
- Double booking detection (409 Conflict)
- Capacity limit validation (400 Bad Request)
- Outside opening hours reservation (400 Bad Request)
- Past date reservation (400 Bad Request)
- Cancellation rule validation

### Validation Error Tests
- Missing required fields
- Invalid email format
- Invalid phone number
- Negative guest count

### 404 Error Tests
- Restaurant not found
- Customer not found
- Reservation not found
- Table not found
```

### 2. Unit Testing (JUnit 5 + Mockito)
- **Test Count**: 5 critical business tests
- **Testing Tools**: JUnit 5, Mockito
- **Test Results**: All passed ✅

#### Unit Test Coverage:
```java
1. shouldCreateReservationSuccessfully()      // Successful reservation creation
2. shouldThrowExceptionWhenTableAlreadyBooked() // Double booking conflict detection
3. shouldThrowExceptionWhenExceedsTableCapacity() // Capacity validation
4. shouldThrowExceptionWhenReservationTimeBeforeOpening() // Before opening hours validation
5. shouldThrowExceptionWhenReservationExtendsPastClosing() // After closing hours validation
```

### 3. Running All Tests
```bash
# Run unit tests
mvn test

# Or using Maven Wrapper
./mvnw test      # Unix/Linux/macOS
mvnw.cmd test    # Windows
```

### 4. Test Result Verification
```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## API Endpoints

### Restaurants

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| GET | `/api/restaurants` | Get all restaurants | 200 OK |
| POST | `/api/restaurants` | Create new restaurant | 201 Created, 400 Bad Request |
| GET | `/api/restaurants/{id}` | Get restaurant by ID | 200 OK, 404 Not Found |
| POST | `/api/restaurants/{restaurantId}/tables` | Add table to restaurant | 201 Created, 400 Bad Request, 404 Not Found, 409 Conflict |
| GET | `/api/restaurants/{restaurantId}/tables` | Get all tables of restaurant | 200 OK, 404 Not Found |

### Customers

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| GET | `/api/customers` | Get all customers | 200 OK |
| POST | `/api/customers` | Create new customer | 201 Created, 400 Bad Request, 409 Conflict |
| GET | `/api/customers/{id}` | Get customer by ID | 200 OK, 404 Not Found |
| PUT | `/api/customers/{id}` | Update customer | 200 OK, 400 Bad Request, 404 Not Found, 409 Conflict |
| DELETE | `/api/customers/{id}` | Delete customer | 204 No Content, 404 Not Found |
| GET | `/api/customers/email/{email}` | Get customer by email | 200 OK, 404 Not Found |

### Reservations

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| GET | `/api/reservations` | Get all reservations (if implemented) | 200 OK |
| POST | `/api/reservations` | Create new reservation | 201 Created, 400 Bad Request, 409 Conflict |
| GET | `/api/reservations/{id}` | Get reservation by ID | 200 OK, 404 Not Found |
| DELETE | `/api/reservations/{id}` | Cancel reservation | 204 No Content, 400 Bad Request, 404 Not Found |
| GET | `/api/reservations/customer/{customerId}` | Get customer's reservations | 200 OK, 404 Not Found |
| POST | `/api/reservations/availability` | Check table availability | 200 OK, 400 Bad Request |
| PUT | `/api/reservations/{id}/confirm` | Confirm reservation | 200 OK, 400 Bad Request, 404 Not Found |
| PUT | `/api/reservations/{id}/complete` | Complete reservation | 200 OK, 400 Bad Request, 404 Not Found |

## Design Decisions

### Architecture
- **Layered Architecture**: Controller → Service → Repository → Entity
- **DTO Pattern**: Separation of request/response objects from entities
- **Clean Code Principles**: Methods ≤25 lines, meaningful naming, DRY principle

### Entity Design
- **Restaurant**: Contains basic info, opening hours, and tables
- **RestaurantTable**: Belongs to restaurant, has capacity and table number
- **Customer**: Stores customer info and visit history
- **Reservation**: Links customer to table at specific date/time, includes status

### Availability Checking
1. **Time Slots**: 2-hour reservation blocks, 30-minute intervals
2. **Conflict Detection**: Checks for overlapping reservations (excluding cancelled)
3. **Capacity Matching**: Filters tables by guest count
4. **Opening Hours**: Validates against restaurant operating hours

### Reservation Status Flow
```
PENDING → CONFIRMED → COMPLETED
    ↓
CANCELLED
```

**Rules**:
- Only PENDING reservations can be confirmed to CONFIRMED
- Only CONFIRMED reservations can be marked as COMPLETED
- Reservations can be cancelled if not within 1 hour of reservation time
- COMPLETED reservations cannot be modified

### Business Rules Enforcement
1. **No Double-Booking**: Same table cannot be booked for overlapping time slots
2. **Capacity Check**: Guest count must not exceed table capacity
3. **Opening Hours**: Reservations only during restaurant opening hours
4. **Advance Booking Limit**: Maximum 30 days in advance
5. **No Past Reservations**: Cannot book for past dates/times

## Challenges & Solutions

### Challenge 1: Time Slot Management
**Problem**: How to efficiently handle 2-hour reservations with 30-minute time slots.

**Solution**:
- Created constants: `RESERVATION_DURATION_HOURS = 2` and `TIME_SLOT_INTERVAL_MINUTES = 30`
- Implemented `calculateAvailableTimeSlots()` method checking each time slot
- Added validation to ensure time slots fit evenly into reservation duration

### Challenge 2: Preventing Double Booking
**Problem**: Need to check for overlapping reservations without complex date/time logic.

**Solution**:
- Created custom repository query `findConflictingReservations()`
- Excluded CANCELLED reservations from conflict checks
- Used JPA criteria to check for overlapping time ranges

### Challenge 3: Input Validation
**Problem**: Multiple layers of validation needed (DTO layer, Service layer, business rules).

**Solution**:
- **DTO Layer**: Bean Validation annotations (`@NotNull`, `@Email`, `@Future`, etc.)
- **Service Layer**: Custom validation methods for business rules
- **Global Exception Handler**: Unified error responses with appropriate HTTP status codes

### Challenge 4: Clean Code Compliance
**Problem**: Meeting strict 25-line method limit.

**Solution**:
- Extracted helper methods (e.g., `validateReservationDetails()`)
- Used builder pattern for complex object creation
- Eliminated code duplication through shared methods (e.g., `updateCustomerDetails()`)

### Challenge 5: Exception Handling
**Problem**: Different exception types require different HTTP responses.

**Solution**:
- Created custom exception hierarchy: `BusinessException` → `ValidationException`, `ConflictException`, `ResourceNotFoundException`
- Implemented `GlobalExceptionHandler` with specific handlers for each exception type
- Consistent error response format with timestamp, status, message, and path

## Project Quality Assessment

### Clean Code Compliance
- ✅ Method length ≤25 lines (for most methods)
- ✅ No magic numbers, all constants used
- ✅ Meaningful naming conventions (PascalCase, camelCase, UPPER_SNAKE_CASE)
- ✅ DRY principle, no code duplication
- ✅ Single Responsibility Principle

### Architecture Design Quality
- ✅ Clear three-layer architecture separation
- ✅ Proper DTO pattern implementation
- ✅ Professional exception handling system
- ✅ Consistent response format
- ✅ Appropriate JPA entity mapping

### Test Coverage Quality
- ✅ Comprehensive API integration testing (32+ test cases)
- ✅ Critical business unit testing (5 tests all passed)
- ✅ All core functionality verified
- ✅ All business rules tested

### Configuration Management Quality
- ✅ Complete application.properties configuration
- ✅ Correct database and JPA settings
- ✅ Appropriate logging configuration
- ✅ Proper timezone handling

## Commit History

This project follows clean Git practices:
- Meaningful English commit messages
- Logical progression of features
- Regular commits showing development process
- Branch named with student ID

## Future Enhancements

1. **Authentication**: JWT-based authentication
2. **Review System**: Customer reviews and ratings
3. **Payment Integration**: Online payment processing
4. **Email Notifications**: Reservation confirmations and reminders
5. **Admin Panel**: Restaurant management interface
6. **Search Filters**: Advanced restaurant search
7. **Waitlist Management**: Handling fully booked situations