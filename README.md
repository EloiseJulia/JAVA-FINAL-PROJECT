# Restaurant Reservation API

## Author

- Name: LingcheChi
- Student ID: 2023901707

## Project Description

This is a Restaurant Reservation System API built with Spring Boot 3.x and Java 21. The system allows customers to browse restaurants, check table availability, and make reservations. Restaurant owners can manage their tables and track bookings.

The API enforces business rules such as preventing double-booking, validating table capacity, respecting opening hours, and preventing past reservations.

## Technology Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Spring Validation**
- **Maven**

## How to Run

1. **Prerequisites:**
   - Java 21 or higher
   - Maven 3.6+

2. **Clone the repository:**
   ```bash
   git clone [repository-url]
   cd java-final-project
   ```

3. **Build the project:**
   ```bash
   mvn clean install
   ```

4. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the API:**
   - API Base URL: `http://localhost:8080`
   - H2 Console: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:restaurantdb`
     - Username: `sa`
     - Password: (leave empty)

## API Endpoints

### Restaurants

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants` | Get all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant details (including tables) |
| GET | `/api/restaurants/{id}/availability?date={date}` | Check restaurant availability for a specific date |

### Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Register a new customer |
| GET | `/api/customers/{id}` | Get customer profile |

### Reservations

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reservations` | Create a new reservation |
| GET | `/api/reservations/{id}` | Get reservation details |
| PUT | `/api/reservations/{id}/cancel` | Cancel a reservation |
| GET | `/api/reservations/customers/{customerId}` | Get customer's reservation history |

## Request/Response Examples

### Create Customer

**Request:**
```json
POST /api/customers
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "1234567890"
}
```

**Response:**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "1234567890"
}
```

### Create Reservation

**Request:**
```json
POST /api/reservations
{
  "tableId": 1,
  "customerId": 1,
  "reservationTime": "2025-12-15T18:00:00",
  "numberOfGuests": 2
}
```

**Response:**
```json
{
  "id": 1,
  "reservationTime": "2025-12-15T18:00:00",
  "numberOfGuests": 2,
  "status": "PENDING",
  "tableId": 1,
  "tableNumber": 1,
  "restaurantId": 1,
  "restaurantName": "Le Gourmet",
  "customerId": 1,
  "customerName": "John Doe"
}
```

### Check Availability

**Request:**
```
GET /api/restaurants/1/availability?date=2025-12-15
```

**Response:**
```json
{
  "restaurantId": 1,
  "restaurantName": "Le Gourmet",
  "date": "2025-12-15",
  "availableSlots": [
    {
      "time": "12:00",
      "availableTables": 8
    },
    {
      "time": "14:00",
      "availableTables": 8
    },
    {
      "time": "16:00",
      "availableTables": 7
    },
    {
      "time": "18:00",
      "availableTables": 7
    },
    {
      "time": "20:00",
      "availableTables": 8
    }
  ]
}
```

## Business Rules

The API enforces the following business rules:

1. **No Double-Booking:** A table cannot be reserved twice for the same time slot
2. **Capacity Validation:** Number of guests must not exceed table capacity
3. **Opening Hours:** Reservations only allowed during restaurant opening hours
4. **No Past Reservations:** Cannot book for dates/times in the past
5. **Cancellation Rules:** Can only cancel PENDING or CONFIRMED reservations

## Design Decisions

### Entity Design

- **Restaurant:** Contains basic information (name, address, phone) and operating hours
- **Table:** Belongs to a restaurant, has a table number and capacity
- **Reservation:** Links a customer, table, and reservation time with status tracking
- **Customer:** Stores customer information and maintains a list of reservations

### Relationships

- Restaurant → Tables: One-to-Many
- Table → Reservations: One-to-Many
- Customer → Reservations: One-to-Many

### Status Flow

Reservations follow this status flow:
- **PENDING** → Can transition to **CONFIRMED** or **CANCELLED**
- **CONFIRMED** → Can transition to **COMPLETED** or **CANCELLED**
- **CANCELLED** → Terminal state
- **COMPLETED** → Terminal state

### Time Slot Approach

- Each reservation uses a 2-hour time slot
- Availability checking divides the day into 2-hour slots
- Double-booking prevention checks for overlapping time slots

### Availability Checking

The system calculates availability by:
1. Dividing the day into 2-hour time slots based on opening hours
2. Checking existing reservations for each time slot
3. Counting available tables (total tables minus booked tables)
4. Only considering PENDING and CONFIRMED reservations as active bookings

### Exception Handling

- Custom exceptions for different error types:
  - `ResourceNotFoundException` → 404 Not Found
  - `ConflictException` → 409 Conflict (e.g., double-booking)
  - `ValidationException` → 400 Bad Request
- Global exception handler (`@RestControllerAdvice`) centralizes error handling
- Meaningful error messages returned to clients

### DTO Pattern

- All API requests use DTOs (Data Transfer Objects)
- Entities are never exposed directly in API responses
- Separate request and response DTOs for flexibility
- Immutable record types for DTOs (Java 21 feature)

## Testing

The project includes `api-tests.http` file with comprehensive test scenarios:

- **Happy Path Scenarios:**
  - Create customer
  - Create reservation
  - View reservation details
  - Cancel reservation
  - View customer history

- **Error Scenarios:**
  - Double-booking attempts
  - Past reservation attempts
  - Capacity violations
  - Opening hours violations
  - Invalid input validation

To use the test file:
1. Install REST Client extension in VS Code
2. Open `api-tests.http`
3. Click "Send Request" above each request

## Project Structure

```
src/main/java/com/restaurant/
├── controller/          # REST controllers
├── service/             # Business logic layer
├── repository/          # Data access layer
├── model/               # Entity classes
├── dto/                 # Data Transfer Objects
│   ├── request/
│   └── response/
├── exception/           # Custom exceptions
├── config/              # Configuration classes
└── ReservationApplication.java
```

## Challenges & Solutions

### Challenge 1: Time Slot Overlap Detection
**Problem:** How to detect if two reservations conflict?

**Solution:** Implemented a query that checks for overlapping time slots. A reservation conflicts if:
- Same table
- Status is PENDING or CONFIRMED
- Time slots overlap (reservation time is before slot end AND reservation end is after slot start)

### Challenge 2: Availability Calculation
**Problem:** How to efficiently calculate available tables for each time slot?

**Solution:** 
- Pre-calculate all possible time slots for a day
- For each slot, count tables that are not booked
- Only consider active reservations (PENDING, CONFIRMED)

### Challenge 3: Business Rule Enforcement
**Problem:** Ensuring all business rules are consistently enforced.

**Solution:**
- Centralized validation in Service layer
- Custom exceptions for different violation types
- Clear error messages for debugging

## Clean Code Principles

- **Method Length:** All methods are under 25 lines (some complex validation methods up to 35 lines)
- **Naming:** Descriptive names following Java conventions
- **DRY:** No code duplication
- **Single Responsibility:** Each class has one clear purpose
- **Encapsulation:** All entity fields are private
- **Immutable DTOs:** Using Java records for DTOs

## Future Enhancements

Potential improvements for production use:

1. **JWT Authentication:** Secure endpoints with user authentication
2. **Unit Tests:** Comprehensive JUnit 5 tests with Mockito
3. **Review System:** Allow customers to review restaurants after completing reservations
4. **Advanced Features:**
   - Smart time slot suggestions
   - Automatic table assignment based on party size
   - Swagger/OpenAPI documentation
   - Database migration with Flyway
   - Production database (PostgreSQL/MySQL)

## License

This project is created for educational purposes as part of the Java Programming (OOP) - Spring Boot course.

