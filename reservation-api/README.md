# Restaurant Reservation API

## Author

- Name: Jack Zhang
- Student ID: 2023900904

## Project Description

A comprehensive RESTful API for managing restaurant reservations. The system allows customers to browse restaurants, check table availability in real-time, create reservations, and manage their bookings. The API enforces business rules including capacity constraints, opening hours validation, and prevents double-booking of tables.

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- Git (optional)

## How to Run

### Method 1: Using Maven Wrapper (Recommended)

1. Open PowerShell and navigate to the project folder:
   ```powershell
   cd c:\Users\26313\java-final-project\reservation-api
   ```

2. Build and run the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

3. The API will start at: http://localhost:8080

### Method 2: Using Installed Maven

1. Navigate to project folder:
   ```powershell
   cd c:\Users\26313\java-final-project\reservation-api
   ```

2. Clean and build:
   ```powershell
   mvn clean install
   ```

3. Run the application:
   ```powershell
   mvn spring-boot:run
   ```

### Verify Installation

Once the application starts, you should see:
- Console message: `[DataInitializer] inserted demo restaurant and tables`
- Access H2 Console at: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:restaurantdb`
  - Username: `sa`
  - Password: (leave empty)

## API Endpoints

### Restaurants

| Method | Endpoint                         | Description                              | Parameters                        |
| ------ | -------------------------------- | ---------------------------------------- | --------------------------------- |
| GET    | /api/restaurants                 | Get all restaurants                      | -                                 |
| GET    | /api/restaurants/{id}            | Get restaurant by ID                     | `id`: Restaurant ID               |
| GET    | /api/restaurants/{id}/availability | Check table availability for a date/time | `date` (YYYY-MM-DD), `partySize` (optional) |

**Example Request:**
```http
GET http://localhost:8080/api/restaurants/1/availability?date=2025-12-10&partySize=2
```

### Customers

| Method | Endpoint                          | Description                           | Request Body                          |
| ------ | --------------------------------- | ------------------------------------- | ------------------------------------- |
| POST   | /api/customers                    | Create a new customer                 | `{ "fullName": "...", "email": "...", "phone": "..." }` |
| GET    | /api/customers/{id}               | Get customer by ID                    | -                                     |
| GET    | /api/customers/{id}/reservations  | Get all reservations for a customer   | -                                     |

**Example Request:**
```http
POST http://localhost:8080/api/customers
Content-Type: application/json

{
  "fullName": "John Doe",
  "email": "john@example.com",
  "phone": "+1-555-1234"
}
```

### Reservations

| Method | Endpoint                    | Description                | Request Body                                |
| ------ | --------------------------- | -------------------------- | ------------------------------------------- |
| POST   | /api/reservations           | Create a new reservation   | `{ "customerId": 1, "restaurantId": 1, "diningTableId": 1, "date": "2025-12-10", "startTime": "18:00", "partySize": 2 }` |
| GET    | /api/reservations/{id}      | Get reservation by ID      | -                                           |
| POST   | /api/reservations/{id}/cancel | Cancel a reservation      | -                                           |

**Example Request:**
```http
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "customerId": 1,
  "restaurantId": 1,
  "diningTableId": 1,
  "date": "2025-12-10",
  "startTime": "18:00:00",
  "partySize": 2
}
```

## Design Decisions

### Entity Structure

**Restaurant-Table-Reservation Hierarchy:**
- **Restaurant**: Contains multiple tables and opening hours. Each restaurant has a one-to-many relationship with DiningTable and OpeningHours.
- **DiningTable**: Represents physical tables with a capacity constraint. Each table belongs to one restaurant.
- **Reservation**: Links a customer to a specific table at a restaurant for a time slot.
- **Customer**: Stores customer information and can have multiple reservations.

This structure separates concerns: restaurants manage their resources (tables, hours), while reservations coordinate between customers and available resources.

### Availability Checking Algorithm

The availability check works as follows:

1. **Filter by Day**: Retrieve opening hours matching the requested date's day of week.
2. **Generate Time Slots**: Create 2-hour reservation slots starting from opening time, sliding by 1-hour intervals for granularity.
3. **Check Overlaps**: For each slot and each table:
   - Query database for any reservations that overlap the time window `[startTime, endTime)`
   - Mark table as available only if no overlapping reservations exist
4. **Filter by Party Size**: Exclude tables with capacity less than the requested party size.
5. **Return Results**: Return list of time slots with available table counts and IDs.

This approach ensures:
- No double-booking (overlap detection)
- Capacity constraints are respected
- Only business hours are shown
- Fine-grained availability (1-hour sliding windows)

### Reservation Status Flow

The system implements a simplified status flow:

```
PENDING → CONFIRMED → COMPLETED
    ↓         ↓
  CANCELLED  CANCELLED
```

- **PENDING**: Initial state when reservation is created
- **CONFIRMED**: Restaurant confirms the reservation (not implemented in basic version)
- **CANCELLED**: Customer or restaurant cancels
- **COMPLETED**: Reservation time has passed (not auto-updated in basic version)

Business rules:
- Only PENDING and CONFIRMED reservations can be cancelled
- Past-time bookings are rejected at creation
- 2-hour default slot duration

### Transaction Management

All write operations use `@Transactional` to ensure data consistency:
- Reservation creation validates multiple constraints atomically
- Cancellation updates status and timestamp together
- Prevents race conditions in double-booking scenarios

## Challenges & Solutions

### Challenge 1: Preventing Double-Booking

**Problem**: Multiple concurrent requests could book the same table for overlapping times.

**Solution**: 
- Implemented `findOverlappingReservations()` repository method with precise time range query
- Used `@Transactional` on service methods to ensure atomic read-check-write operations
- Database-level constraints could be added for additional safety

### Challenge 2: Time Slot Granularity vs. Flexibility

**Problem**: Fixed 2-hour slots might be too rigid, but allowing arbitrary times could complicate availability checking.

**Solution**:
- Backend enforces 2-hour reservation duration for consistency
- Availability endpoint uses 1-hour sliding windows, giving users multiple start time options
- This balances operational simplicity with customer flexibility

### Challenge 3: Opening Hours Validation

**Problem**: Need to validate reservations against restaurant's variable opening hours per day of week.

**Solution**:
- Modeled `OpeningHours` as separate entity with day-of-week field
- Service layer filters by weekday and validates `startTime` and `endTime` against opening hours
- Supports different hours for different days (e.g., shorter Sunday hours)

### Challenge 4: Data Initialization for Testing

**Problem**: Need consistent test data without manual database setup.

**Solution**:
- Created `DataInitializer` component implementing `ApplicationRunner`
- Seeds demo restaurant with tables and opening hours on startup
- Only runs if database is empty (idempotent)
- Makes API immediately testable after fresh start

### Challenge 5: Clean Error Handling

**Problem**: Need to distinguish between different failure scenarios (not found, business rule violation).

**Solution**:
- Created custom exceptions: `ResourceNotFoundException` (404) and `BusinessRuleViolationException` (409)
- Implemented `GlobalExceptionHandler` with `@ControllerAdvice` to map exceptions to appropriate HTTP status codes
- Returns consistent error response format across all endpoints

## Testing

You can test the API using the included `api-tests.http` file with the REST Client extension in VS Code, or use tools like Postman or curl.

**Quick Test Sequence:**

1. Create a customer:
   ```http
   POST http://localhost:8080/api/customers
   Content-Type: application/json

   {
     "name": "Test User",
     "email": "test@example.com",
     "phone": "+1-555-9999"
   }
   ```

2. Check availability (use a future date):
   ```http
   GET http://localhost:8080/api/restaurants/1/availability?date=2025-12-10&partySize=2
   ```

3. Create a reservation (use table ID from availability response):
   ```http
   POST http://localhost:8080/api/reservations
   Content-Type: application/json

   {
     "customerId": 1,
     "restaurantId": 1,
     "diningTableId": 1,
     "date": "2025-12-10",
     "startTime": "18:00:00",
     "partySize": 2
   }
   ```

4. View reservation:
   ```http
   GET http://localhost:8080/api/reservations/1
   ```

## Technology Stack

- **Spring Boot 3.5.9-SNAPSHOT**: Framework for building the REST API
- **Spring Data JPA**: Data access layer with Hibernate ORM
- **H2 Database**: In-memory database for development and testing
- **Spring Validation**: Request validation with Jakarta Bean Validation
- **Java 21**: Programming language with modern features

## Database Schema

The application uses an H2 in-memory database with the following main tables:
- `restaurant`: Restaurant details
- `dining_table`: Tables belonging to restaurants
- `opening_hours`: Restaurant opening hours by day of week
- `customer`: Customer information
- `reservation`: Booking records linking customers to tables