# Restaurant Reservation API

## Author

- Name: Apryl
- Student ID: 2023902788

## Project Description

The Restaurant Reservation API is a comprehensive system that allows customers to browse restaurants, check table availability, and make reservations online. Restaurant owners can manage their establishments, tables, and track bookings through this API.

Key features include:

- Restaurant management (create, update, delete, view)
- Table management for each restaurant
- Customer registration and profile management
- Reservation system with business rule enforcement
- Availability checking to prevent double-booking

## Project Structure

```
reservation-api/
├── src/
│   ├── main/
│   │   ├── java/com/restaurant/
│   │   │   ├── controller/
│   │   │   │   ├── CustomerController.java
│   │   │   │   ├── ReservationController.java
│   │   │   │   ├── RestaurantController.java
│   │   │   │   └── TableController.java
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   │   ├── AvailabilityRequest.java
│   │   │   │   │   ├── CreateReservationRequest.java
│   │   │   │   │   ├── CreateRestaurantRequest.java
│   │   │   │   │   ├── CreateTableRequest.java
│   │   │   │   │   ├── UpdateReservationRequest.java
│   │   │   │   │   ├── UpdateRestaurantRequest.java
│   │   │   │   │   └── UpdateTableRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── AvailabilityResponse.java
│   │   │   │       ├── CustomerResponse.java
│   │   │   │       ├── ReservationResponse.java
│   │   │   │       ├── RestaurantResponse.java
│   │   │   │       └── TableResponse.java
│   │   │   ├── exception/
│   │   │   │   ├── BusinessException.java
│   │   │   │   ├── CustomerNotFoundException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── InvalidReservationException.java
│   │   │   │   ├── ReservationConflictException.java
│   │   │   │   ├── ReservationNotFoundException.java
│   │   │   │   ├── RestaurantNotFoundException.java
│   │   │   │   └── TableNotFoundException.java
│   │   │   ├── model/
│   │   │   │   ├── restaurant/
│   │   │   │   │   ├── Address.java
│   │   │   │   │   └── Restaurant.java
│   │   │   │   ├── Customer.java
│   │   │   │   ├── Reservation.java
│   │   │   │   ├── ReservationStatus.java
│   │   │   │   └── RestaurantTable.java
│   │   │   ├── repository/
│   │   │   │   ├── CustomerRepository.java
│   │   │   │   ├── ReservationRepository.java
│   │   │   │   ├── RestaurantRepository.java
│   │   │   │   └── TableRepository.java
│   │   │   ├── service/
│   │   │   │   ├── CustomerService.java
│   │   │   │   ├── ReservationService.java
│   │   │   │   ├── RestaurantService.java
│   │   │   │   └── TableService.java
│   │   │   └── RestaurantReservationApiApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/restaurant/
│           ├── service/
│           │   ├── ReservationServiceTest.java
│           │   └── RestaurantServiceTest.java
│           └── RestaurantReservationApiApplicationTests.java
├── .gitattributes
├── .gitignore
├── README.md
├── api-test.http
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## How to Run

1. Clone the repository
2. Navigate to project folder: `cd reservation-api`
3. Run: `mvn spring-boot:run`
4. API available at: http://localhost:8081

## API Endpoints

### Restaurants

| Method | Endpoint                           | Description                   |
| ------ | ---------------------------------- | ----------------------------- |
| POST   | /api/restaurants                   | Create a new restaurant       |
| GET    | /api/restaurants                   | Get all restaurants           |
| GET    | /api/restaurants/{id}              | Get restaurant details        |
| PUT    | /api/restaurants/{id}              | Update restaurant information |
| DELETE | /api/restaurants/{id}              | Delete a restaurant           |
| GET    | /api/restaurants/{id}/availability | Check restaurant availability |

### Tables

| Method | Endpoint                              | Description                          |
| ------ | ------------------------------------- | ------------------------------------ |
| POST   | /api/tables                           | Create a new table                   |
| GET    | /api/tables                           | Get all tables                       |
| GET    | /api/tables/{id}                      | Get table details                    |
| GET    | /api/tables/restaurant/{restaurantId} | Get tables for a specific restaurant |
| GET    | /api/tables/capacity/{minCapacity}    | Get tables with minimum capacity     |
| PUT    | /api/tables/{id}                      | Update table information             |
| DELETE | /api/tables/{id}                      | Delete a table                       |

### Customers

| Method | Endpoint            | Description             |
| ------ | ------------------- | ----------------------- |
| POST   | /api/customers      | Register a new customer |
| GET    | /api/customers      | Get all customers       |
| GET    | /api/customers/{id} | Get customer profile    |

### Reservations

| Method | Endpoint                          | Description                        |
| ------ | --------------------------------- | ---------------------------------- |
| POST   | /api/reservations                 | Create a new reservation           |
| GET    | /api/reservations/{id}            | Get reservation details            |
| GET    | /api/reservations?customerId={id} | Get customer's reservation history |
| PUT    | /api/reservations/{id}            | Update reservation                 |
| PUT    | /api/reservations/{id}/cancel     | Cancel a reservation               |

## Design Decisions

### Entity Structure

1. **Restaurant**: Represents a restaurant with name, address, contact information, and operating hours
2. **RestaurantTable**: Represents a table in a restaurant with table number and capacity
3. **Customer**: Represents a customer with name, email, and phone number
4. **Reservation**: Represents a booking with date, time slot, guest count, and status

### Relationship Design

- A Restaurant has many RestaurantTables (One-to-Many)
- A RestaurantTable belongs to one Restaurant (Many-to-One)
- A Customer can have many Reservations (One-to-Many)
- A Reservation is for one Customer and one RestaurantTable (Many-to-One)

### Availability Checking Logic

To prevent double-booking, the system checks for time slot conflicts:

1. Retrieves all existing reservations for a table on a specific date
2. Compares the requested time slot with existing reservations
3. Ensures no overlapping time slots exist

### Reservation Status Flow

Reservations can have the following statuses:

- **PENDING**: Initial state when reservation is created
- **CONFIRMED**: Reservation is confirmed (future enhancement)
- **CANCELLED**: Reservation was cancelled by customer
- **COMPLETED**: Reservation date has passed (future enhancement)

Valid transitions:

- PENDING → CANCELLED
- CONFIRMED → CANCELLED

### Business Rule Enforcement

1. **No Double-Booking**: Time slot overlap checking prevents the same table from being booked twice
2. **Capacity Check**: Number of guests cannot exceed table capacity
3. **Operating Hours**: Reservations must be within restaurant's opening hours
4. **No Past Reservations**: Cannot book for dates/times that have already passed
5. **Cancellation Rules**: Only PENDING or CONFIRMED reservations can be cancelled

## Challenges & Solutions

### Challenge 1: Time Slot Conflict Detection

**Problem**: Accurately detecting overlapping time slots for table reservations
**Solution**: Implemented a robust algorithm that compares start and end times to identify any overlaps

### Challenge 2: Business Rule Validation

**Problem**: Enforcing multiple business rules consistently across create and update operations
**Solution**: Centralized validation logic in service layer with clear exception handling

### Challenge 3: Data Integrity

**Problem**: Maintaining consistency between related entities (restaurants, tables, reservations)
**Solution**: Used JPA relationships and cascading operations where appropriate

## Unit Tests

The project includes comprehensive unit tests for the service layer using JUnit 5 and Mockito:

1. **ReservationServiceTest**: Tests all reservation-related business logic including:
   - Successful reservation creation
   - Validation of business rules (capacity, operating hours, past dates)
   - Conflict detection for double-booking scenarios
   - Exception handling for various error conditions
   - Reservation cancellation logic
   - Update reservation functionality

2. **RestaurantServiceTest**: Tests restaurant-related functionality including:
   - Availability checking with various scenarios
   - Restaurant CRUD operations
   - Validation of business rules
   - Exception handling

All tests follow the Arrange-Act-Assert pattern and cover both happy paths and error cases.

## API Testing

The API includes comprehensive tests covering:

### Happy Path Scenarios:
1. Creating restaurants, tables, customers, and reservations successfully
2. Viewing restaurant availability
3. Updating and cancelling reservations
4. Managing restaurant information

### Error Scenarios:
1. Attempting to double-book a table → 409 Conflict
2. Booking in the past → 400 Bad Request
3. Exceeding table capacity → 400 Bad Request
4. Booking outside restaurant operating hours → 400 Bad Request
5. Invalid input validation → 400 Bad Request
6. Accessing non-existent resources → 404 Not Found

### Test Execution:
These tests can be executed using VS Code REST Client extension by running the `api-test.http` file, which contains:
- 26 comprehensive test cases covering all core functionality
- Both successful operations and error condition validations
- Realistic data examples for testing all business rules

Tests are structured to demonstrate that all required business rules work correctly and can be verified by running the HTTP requests in sequence.