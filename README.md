# Restaurant Reservation API

## Author

- Name: [Summer]
- Student ID: [2023903692]

## Project Description

This is a restaurant reservation system API developed using Spring Boot 3.x and Java 21. The system allows customers to browse restaurants, check availability, and make online table reservations. Restaurant owners can manage their tables and track reservations.

## Technology Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (In-memory database)
- **Spring Validation**
- **Maven**

## How to Run

1. Ensure Java 21 and Maven are installed
2. Clone the repository
3. Navigate to the `reservation-api` folder inside the project
4. Run: `mvn spring-boot:run`
5. API is accessible at http://localhost:8080
6. H2 console is accessible at http://localhost:8080/h2-console

## API Endpoints

### Customer Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Register a new customer |
| GET | `/api/customers/{id}` | Get customer details |

### Restaurant Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants` | Get all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant details (including table information) |
| GET | `/api/restaurants/{id}/availability?date=YYYY-MM-DD` | Check restaurant availability for a specific date |

### Reservation Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reservations` | Create a new reservation |
| GET | `/api/reservations/{id}` | Get reservation details |
| PUT | `/api/reservations/{id}/cancel` | Cancel a reservation |
| GET | `/api/reservations/customers/{customerId}` | Get customer's reservation history |

## Design Decisions

### Entity Design

1. **Restaurant**
   - Contains basic information: name, address, phone
   - Contains business hours: openingTime, closingTime
   - One-to-many relationship with Table

2. **Table**
   - Contains table number and capacity
   - Belongs to one restaurant (many-to-one relationship)
   - Can have multiple reservations (one-to-many relationship)

3. **Reservation**
   - Contains reservation time, guest count, status
   - Belongs to one customer and one table (many-to-one relationships)
   - Status: PENDING, CONFIRMED, CANCELLED, COMPLETED

4. **Customer**
   - Contains basic information: name, email, phone
   - Can have multiple reservations (one-to-many relationship)

### Business Rules Implementation

1. **Prevent Duplicate Reservations**
   - When creating a reservation, check if the same table already has an active reservation (PENDING or CONFIRMED status) during the same time slot (2 hours)
   - Use JPQL queries to find conflicting reservations

2. **Capacity Validation**
   - When creating a reservation, verify that the guest count does not exceed the table capacity

3. **Business Hours Validation**
   - Verify that the reservation time is within the restaurant's business hours
   - Consider the reservation duration (2 hours), ensuring the reservation end time does not exceed the restaurant's closing time

4. **Prohibit Past Reservations**
   - Use `@Future` annotation and custom validation to ensure reservation time is in the future

5. **Cancellation Rules**
   - Only PENDING or CONFIRMED reservations can be cancelled

### Availability Check

- Divide business hours into 1-hour time slots
- Each time slot lasts 2 hours (reservation duration)
- Calculate the number of available tables for each time slot
- Exclude tables with existing active reservations

### Architecture Design

- **Layered Architecture**: Controller → Service → Repository
- **DTO Pattern**: Use Request and Response DTOs, do not directly expose entities
- **Exception Handling**: Custom exception classes + global exception handler
- **Validation**: Use Bean Validation annotations for input validation

## Challenges and Solutions

### Challenge 1: Time Slot Conflict Detection

**Problem**: How to accurately detect if two reservations conflict in time?

**Solution**:
- Use time slot overlap algorithm: `start1 < end2 && start2 < end1`
- Consider reservation duration (2 hours)
- Only check active reservations (PENDING and CONFIRMED)

### Challenge 2: Availability Calculation

**Problem**: How to efficiently calculate available time slots for a restaurant on a specific date?

**Solution**:
- Pre-calculate all possible time slots (from opening time to closing time, one per hour)
- Query all existing reservations for that date
- For each time slot, calculate the number of tables that are not reserved

### Challenge 3: Method Length Limitation

**Problem**: Business logic is complex, how to keep methods within 25 lines?

**Solution**:
- Split complex logic into multiple private methods
- Each method is responsible for a single responsibility
- Use constants to define magic numbers and messages

## Testing

The project includes an `api-tests.http` file in the `reservation-api` folder. Test scenarios include:

1. **Normal Scenarios**: Create customer, create reservation, check availability, cancel reservation, etc.
2. **Business Rule Violations**: Duplicate reservations, past reservations, exceeding capacity, reservations outside business hours
3. **Validation Errors**: Missing required fields, invalid email, negative numbers, etc.
4. **Resource Not Found**: Accessing non-existent resources

## Code Quality

- ✅ All methods ≤ 25 lines (some complex methods ≤ 35 lines)
- ✅ Use constants instead of magic numbers
- ✅ Follow DRY principle, no code duplication
- ✅ Meaningful naming
- ✅ Single Responsibility Principle
- ✅ Appropriate encapsulation (all fields are private)
- ✅ Immutable DTO design

## Project Structure

```
reservation-api/
├── src/main/java/com/restaurant/
├── ReservationApiApplication.java
├── config/
│   └── DataInitializer.java
├── controller/
│   ├── CustomerController.java
│   ├── RestaurantController.java
│   ├── ReservationController.java
│   └── AvailabilityController.java
├── dto/
│   ├── request/
│   │   ├── CreateCustomerRequest.java
│   │   └── CreateReservationRequest.java
│   └── response/
│       ├── CustomerResponse.java
│       ├── RestaurantResponse.java
│       ├── TableResponse.java
│       ├── ReservationResponse.java
│       ├── AvailabilityResponse.java
│       ├── TimeSlotResponse.java
│       └── ErrorResponse.java
├── exception/
│   ├── BusinessException.java
│   ├── ResourceNotFoundException.java
│   ├── ConflictException.java
│   ├── ValidationException.java
│   └── GlobalExceptionHandler.java
├── model/
│   ├── Customer.java
│   ├── Restaurant.java
│   ├── Table.java
│   ├── Reservation.java
│   └── ReservationStatus.java
├── repository/
│   ├── CustomerRepository.java
│   ├── RestaurantRepository.java
│   ├── TableRepository.java
│   └── ReservationRepository.java
└── service/
    ├── CustomerService.java
    ├── RestaurantService.java
    └── ReservationService.java
```

## Future Improvements

- [ ] Add JWT authentication
- [ ] Implement rating system
- [ ] Add unit tests (JUnit 5 + Mockito)
- [ ] Add Swagger/OpenAPI documentation
- [ ] Implement intelligent time slot suggestions
- [ ] Automatically assign tables based on party size

## License

This project is a course assignment project.
