# Restaurant Reservation API

**Course:** Java Programming (OOP) - Spring Boot  
**Author:** Ben  
**Student ID:** 2023901701

## Project Description

A RESTful API for managing restaurant reservations built with Spring Boot 3.4.0 and Java 21. The system allows restaurants to manage their tables, customers to make reservations, and enforces business rules such as no double-booking, capacity validation, and opening hours restrictions.

## Features

### Core Functionality
- **Restaurant Management**: View restaurants and their details
- **Customer Management**: Register customers and view profiles
- **Reservation Management**: Create, view, and cancel reservations
- **Business Rules Enforcement**:
  - No double-booking (same table, same time)
  - Capacity validation (guests ≤ table capacity)
  - Opening hours respected (11:00 - 22:00)
  - No past reservations
  - Proper status transitions (PENDING → CONFIRMED → COMPLETED/CANCELLED)

### Technical Features
- Clean architecture with Controller → Service → Repository layers
- DTO pattern (entities never exposed directly)
- Custom exception handling with proper HTTP status codes
- Bean Validation for input validation
- H2 in-memory database
- Sample data initialization on startup

## How to Run

### Prerequisites
- Java 21
- Maven 3.9+

### Running the Application

```bash
# Navigate to project directory
cd reservation-api

# Run with Maven wrapper
./mvnw spring-boot:run

# Or with Maven
mvn spring-boot:run
```

The API will be available at: **http://localhost:8080**

### Accessing H2 Console

URL: **http://localhost:8080/h2-console**

- JDBC URL: `jdbc:h2:mem:restaurantdb`
- Username: `sa`
- Password: (leave blank)

## API Endpoints

### Restaurants

| Method | Endpoint                | Description              |
|--------|-------------------------|--------------------------|
| GET    | `/api/restaurants`      | Get all restaurants      |
| GET    | `/api/restaurants/{id}` | Get restaurant by ID     |
| POST   | `/api/restaurants`      | Create new restaurant    |

### Customers

| Method | Endpoint              | Description          |
|--------|-----------------------|----------------------|
| POST   | `/api/customers`      | Register new customer|
| GET    | `/api/customers/{id}` | Get customer by ID   |

### Reservations

| Method | Endpoint                            | Description                  |
|--------|-------------------------------------|------------------------------|
| POST   | `/api/reservations`                 | Create new reservation       |
| GET    | `/api/reservations/{id}`            | Get reservation by ID        |
| DELETE | `/api/reservations/{id}`            | Cancel reservation           |
| GET    | `/api/reservations/customer/{id}`   | Get customer's reservations  |

## Sample Data

The application initializes with:
- 1 Restaurant: "The Golden Fork"
  - Address: 123 Main Street, Shanghai
  - Hours: 11:00 - 22:00
- 5 Tables with varying capacities (2, 4, 6, 8, 8 seats)
- 2 Sample Customers:
  - John Doe (john.doe@example.com)
  - Jane Smith (jane.smith@example.com)

## Design Decisions

### Entity Relationships
- **Restaurant** (1) → (N) **RestaurantTable**: One restaurant has many tables
- **RestaurantTable** (1) → (N) **Reservation**: One table can have many reservations
- **Customer** (1) → (N) **Reservation**: One customer can have many reservations

### Time Slot Management
- Reservations use a 2-hour duration window
- Conflict detection checks for overlapping time slots
- Only PENDING and CONFIRMED reservations block time slots

### Status Flow
```
PENDING → CONFIRMED → COMPLETED
    ↓
CANCELLED
```

### Exception Handling
- **404 Not Found**: Resource doesn't exist
- **400 Bad Request**: Validation errors, past reservations, capacity exceeded
- **409 Conflict**: Double-booking, duplicate email, invalid status transitions
- **500 Internal Server Error**: Unexpected errors

## Testing

Use the provided `api-tests.http` file with REST Client (VS Code extension) or similar tools.

The test file includes:
- Happy path scenarios (successful operations)
- Error scenarios (validation failures, business rule violations)
- Edge cases (double-booking, capacity limits, time restrictions)

## Project Structure

```
src/main/java/com/restaurant/reservationapi/
├── config/
│   └── DataInitializer.java
├── controller/
│   ├── CustomerController.java
│   ├── ReservationController.java
│   └── RestaurantController.java
├── dto/
│   ├── request/
│   │   ├── CreateCustomerRequest.java
│   │   ├── CreateReservationRequest.java
│   │   └── CreateRestaurantRequest.java
│   └── response/
│       ├── CustomerResponse.java
│       ├── ReservationResponse.java
│       └── RestaurantResponse.java
├── exception/
│   ├── BusinessException.java
│   ├── ConflictException.java
│   ├── ErrorResponse.java
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   └── ValidationException.java
├── model/
│   ├── Customer.java
│   ├── Reservation.java
│   ├── ReservationStatus.java
│   ├── Restaurant.java
│   └── RestaurantTable.java
├── repository/
│   ├── CustomerRepository.java
│   ├── ReservationRepository.java
│   ├── RestaurantRepository.java
│   └── RestaurantTableRepository.java
├── service/
│   ├── CustomerService.java
│   ├── ReservationService.java
│   └── RestaurantService.java
└── ReservationApiApplication.java
```

## Clean Code Principles Applied

1. **Naming Conventions**: PascalCase for classes, camelCase for methods/variables
2. **Method Length**: All methods under 25 lines (most under 20)
3. **Single Responsibility**: Each class has one clear purpose
4. **DRY Principle**: No code duplication
5. **Encapsulation**: All fields private, proper use of DTOs
6. **Meaningful Names**: Descriptive method and variable names
7. **No Magic Numbers**: Constants used (e.g., `RESERVATION_DURATION_HOURS`)

## Challenges & Solutions

### Challenge 1: Conflict Detection
**Problem**: How to prevent double-booking of tables?  
**Solution**: Created custom JPQL query to find overlapping reservations within a 2-hour window, checking only PENDING and CONFIRMED statuses.

### Challenge 2: Circular Dependencies
**Problem**: Bidirectional relationships between entities caused Lombok issues.  
**Solution**: Used `@JsonIgnore` implicitly through DTOs - entities are never serialized directly.

### Challenge 3: Time Validation
**Problem**: Multiple time-related validations needed.  
**Solution**: Separated concerns into distinct validation methods in service layer: `validateReservationTime()`, `validateOpeningHours()`, `validateCapacity()`.

## Future Enhancements

- JWT Authentication for secure access
- Review system for completed reservations
- Smart table assignment based on party size
- Email notifications for reservation confirmations
- Swagger/OpenAPI documentation
