# Restaurant Reservation API

## Author

- Name: [Your Name]
- Student ID: [Your ID]

## Project Description

A Restaurant Reservation API built with Spring Boot that allows customers to browse restaurants, check availability, and make reservations online. This API is designed to power mobile apps and websites for restaurant booking services.

## How to Run

1. Make sure you have Java 21 and Maven installed
2. Navigate to project folder: `cd reservation-api`
3. Run: `mvn spring-boot:run`
4. API available at: http://localhost:8080

## API Endpoints

### Restaurants

| Method | Endpoint                           | Description                     |
|--------|------------------------------------|---------------------------------|
| GET    | /api/restaurants                   | Get all restaurants             |
| GET    | /api/restaurants/{id}              | Get restaurant details + tables |
| GET    | /api/restaurants/{id}/availability | Get available time slots        |

### Customers

| Method | Endpoint                         | Description               |
|--------|----------------------------------|---------------------------|
| POST   | /api/customers                   | Register a new customer   |
| GET    | /api/customers/{id}              | Get customer profile      |
| GET    | /api/customers/{id}/reservations | Get reservation history   |

### Reservations

| Method | Endpoint                       | Description              |
|--------|--------------------------------|--------------------------|
| POST   | /api/reservations              | Create a new reservation |
| GET    | /api/reservations/{id}         | Get reservation details  |
| PUT    | /api/reservations/{id}/cancel  | Cancel a reservation     |

## Business Rules

1. **No Double Booking**: A table cannot be reserved twice for the same time slot
2. **Capacity Check**: Number of guests must not exceed table capacity
3. **Opening Hours**: Reservations only during restaurant opening hours
4. **No Past Reservations**: Cannot book for dates/times in the past
5. **Cancellation Rules**: Can only cancel PENDING or CONFIRMED reservations

## Sample Requests

### Register Customer
```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com","phone":"13800138000"}'
```

### Check Availability
```bash
curl "http://localhost:8080/api/restaurants/1/availability?date=2025-12-10"
```

### Create Reservation
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{"tableId":1,"customerId":1,"reservationDate":"2025-12-10","timeSlot":"14:00","numberOfGuests":2}'
```

### Cancel Reservation
```bash
curl -X PUT http://localhost:8080/api/reservations/1/cancel
```

## HTTP Status Codes

| Code | Meaning                                          |
|------|--------------------------------------------------|
| 200  | Success                                          |
| 201  | Resource created                                 |
| 400  | Bad Request - Validation error                   |
| 404  | Not Found - Resource not found                   |
| 409  | Conflict - Business rule violation               |
| 500  | Internal Server Error                            |

## H2 Database Console

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:restaurantdb`
- Username: `sa`
- Password: (leave empty)

## Project Structure

```
reservation-api/
├── pom.xml
├── api-tests.http
├── README.md
└── src/main/java/com/restaurant/
    ├── ReservationApiApplication.java
    ├── config/DataLoader.java
    ├── controller/
    │   ├── RestaurantController.java
    │   ├── CustomerController.java
    │   └── ReservationController.java
    ├── dto/
    │   ├── request/
    │   │   ├── CreateCustomerRequest.java
    │   │   └── CreateReservationRequest.java
    │   └── response/
    │       ├── ErrorResponse.java
    │       ├── RestaurantResponse.java
    │       ├── TableResponse.java
    │       ├── CustomerResponse.java
    │       ├── ReservationResponse.java
    │       └── AvailabilityResponse.java
    ├── exception/
    │   ├── ConflictException.java
    │   ├── GlobalExceptionHandler.java
    │   ├── ResourceNotFoundException.java
    │   └── ValidationException.java
    ├── model/
    │   ├── Restaurant.java
    │   ├── RestaurantTable.java
    │   ├── Customer.java
    │   ├── Reservation.java
    │   └── ReservationStatus.java
    ├── repository/
    │   ├── RestaurantRepository.java
    │   ├── TableRepository.java
    │   ├── CustomerRepository.java
    │   └── ReservationRepository.java
    └── service/
        ├── RestaurantService.java
        ├── CustomerService.java
        └── ReservationService.java
```

## Design Decisions

### Architecture
- **Layered Architecture**: Controller → Service → Repository
- **DTO Pattern**: Entities are never exposed directly to API responses
- **Global Exception Handler**: Centralized error handling with @RestControllerAdvice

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

### Time Slot Strategy
- 2-hour time slots starting from restaurant opening time
- Example: Restaurant open 11:00-22:00 → Slots: 11:00, 13:00, 15:00, 17:00, 19:00

## Challenges & Solutions

### Challenge 1: Preventing Double Booking
**Solution**: Query existing reservations with PENDING or CONFIRMED status for the same table, date, and time slot before creating a new reservation.

### Challenge 2: Availability Calculation
**Solution**: Generate all possible time slots based on restaurant hours, then filter out tables that already have active reservations for each slot.

### Challenge 3: Business Rule Validation
**Solution**: Implemented validation methods in the Service layer that throw custom exceptions (ValidationException, ConflictException) which are handled by GlobalExceptionHandler.

## Testing

### API Tests
Use the `api-tests.http` file with VS Code REST Client extension to test all API endpoints. The file includes:
- Happy path scenarios (9 tests)
- Business rule violation tests (6 tests)
- Not found scenarios (3 tests)
- Validation error tests (5 tests)

Total: 23 API test cases

### Unit Tests (JUnit 5 + Mockito)
Run unit tests with: `mvn test`

Test classes:
- `ReservationServiceTest` - 7 tests (create, double-booking, capacity, hours, cancel)
- `CustomerServiceTest` - 4 tests (register, duplicate email, find by id)
- `RestaurantServiceTest` - 6 tests (find all, find by id, availability)

Total: 17 unit tests
