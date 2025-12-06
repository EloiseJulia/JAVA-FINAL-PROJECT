# Restaurant Reservation API


## Project Description

A Restaurant Reservation API built with Spring Boot that allows customers to browse restaurants, check availability, and make reservations online.

## Current Phase: Phase 3 - Reservation Core

### Phase 1 (Completed):
- Spring Boot project structure with Maven
- Restaurant and Table entities with JPA mapping
- Restaurant listing and details API endpoints
- Global exception handling framework
- Sample data initialization
- Customer entity with JPA mapping
- Customer registration with email uniqueness validation
- Customer profile retrieval
- Input validation with Bean Validation annotations
- Reservation entity with status management (PENDING, CONFIRMED, CANCELLED, COMPLETED)
- Create reservation API with full business rule validation
- No double-booking enforcement
- Capacity validation
- Opening hours validation
- Past date/time validation

## How to Run

1. Make sure you have Java 21 and Maven installed
2. Navigate to project folder
3. Run: `mvn spring-boot:run`
4. API available at: http://localhost:8080

## API Endpoints

### Restaurants

| Method | Endpoint              | Description                    |
|--------|-----------------------|--------------------------------|
| GET    | /api/restaurants      | Get all restaurants            |
| GET    | /api/restaurants/{id} | Get restaurant details + tables|

### Customers

| Method | Endpoint           | Description              |
|--------|--------------------|--------------------------|
| POST   | /api/customers     | Register a new customer  |
| GET    | /api/customers/{id}| Get customer profile     |

### Reservations

| Method | Endpoint           | Description              |
|--------|--------------------|--------------------------|
| POST   | /api/reservations  | Create a new reservation |

## Sample API Responses

### POST /api/reservations (Create Reservation)
Request:
```json
{
  "tableId": 1,
  "customerId": 1,
  "reservationDate": "2025-12-04",
  "timeSlot": "12:00",
  "numberOfGuests": 2
}
```
Response (201 Created):
```json
{
  "id": 1,
  "tableId": 1,
  "tableNumber": 1,
  "restaurantName": "La Bella Italia",
  "customerId": 1,
  "customerName": "Test User",
  "reservationDate": "2025-12-04",
  "timeSlot": "12:00:00",
  "numberOfGuests": 2,
  "status": "PENDING",
  "createdAt": "2025-12-03T20:20:45"
}
```

### Error Response (409 Conflict - Double Booking)
```json
{
  "timestamp": "2025-12-03T20:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Table is already booked for this time slot"
}
```

### Error Response (400 Bad Request - Capacity Exceeded)
```json
{
  "timestamp": "2025-12-03T20:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Number of guests (10) exceeds table capacity (2)"
}
```

### Error Response (400 Bad Request - Outside Opening Hours)
```json
{
  "timestamp": "2025-12-03T20:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Time slot 08:00 is outside restaurant hours (11:00 - 22:00)"
}
```

### Error Response (400 Bad Request - Past Date)
```json
{
  "timestamp": "2025-12-03T20:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Cannot make reservation for past date/time"
}
```

## Business Rules Enforced

1. **No Double Booking**: A table cannot be reserved twice for the same time slot
2. **Capacity Check**: Number of guests must not exceed table capacity
3. **Opening Hours**: Reservations only during restaurant opening hours
4. **No Past Reservations**: Cannot book for dates/times in the past

## H2 Database Console

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:restaurantdb`
- Username: `sa`
- Password: (leave empty)

## Project Structure

```
reservation-api/
├── pom.xml
├── .gitignore
├── README.md
└── src/main/
    ├── java/com/restaurant/
    │   ├── ReservationApiApplication.java
    │   ├── config/
    │   │   └── DataLoader.java
    │   ├── controller/
    │   │   ├── RestaurantController.java
    │   │   ├── CustomerController.java
    │   │   └── ReservationController.java
    │   ├── dto/
    │   │   ├── request/
    │   │   │   ├── CreateCustomerRequest.java
    │   │   │   └── CreateReservationRequest.java
    │   │   └── response/
    │   │       ├── ErrorResponse.java
    │   │       ├── RestaurantResponse.java
    │   │       ├── TableResponse.java
    │   │       ├── CustomerResponse.java
    │   │       └── ReservationResponse.java
    │   ├── exception/
    │   │   ├── ConflictException.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   ├── ResourceNotFoundException.java
    │   │   └── ValidationException.java
    │   ├── model/
    │   │   ├── Restaurant.java
    │   │   ├── RestaurantTable.java
    │   │   ├── Customer.java
    │   │   ├── Reservation.java
    │   │   └── ReservationStatus.java
    │   ├── repository/
    │   │   ├── RestaurantRepository.java
    │   │   ├── TableRepository.java
    │   │   ├── CustomerRepository.java
    │   │   └── ReservationRepository.java
    │   └── service/
    │       ├── RestaurantService.java
    │       ├── CustomerService.java
    │       └── ReservationService.java
    └── resources/
        └── application.properties
```

## Design Decisions

### Architecture
- **Layered Architecture**: Controller → Service → Repository
- **DTO Pattern**: Entities are never exposed directly to API responses

### Entity Relationships
- Restaurant has many Tables (OneToMany)
- Table belongs to one Restaurant (ManyToOne)
- Reservation belongs to one Table (ManyToOne)
- Reservation belongs to one Customer (ManyToOne)

### Reservation Status Flow
```
PENDING → CONFIRMED → COMPLETED
    ↓         ↓
CANCELLED  CANCELLED
```

### Exception Handling
- Custom exceptions for different error types
- Global exception handler with @RestControllerAdvice
- Proper HTTP status codes (200, 201, 400, 404, 409, 500)
