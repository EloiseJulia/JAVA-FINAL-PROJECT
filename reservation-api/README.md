# Restaurant Reservation System 🍽️

A comprehensive Spring Boot 3 REST API for restaurant reservation management, featuring complete business rule validation, input verification, and extensive test coverage.

## Project Overview

This project implements a fully-featured restaurant reservation system supporting:
- 📋 **Restaurant Management**: Create, retrieve, list restaurants
- 👥 **Customer Management**: Register, retrieve, view reservation history
- 🗓️ **Reservation Management**: Create, cancel, retrieve, check availability
- ✅ **Business Rules**: Prevent double-booking, capacity validation, operating hours enforcement, past date rejection
- 🔒 **Input Validation**: Bean Validation annotations, server-side explicit validation
- 📝 **Flexible Time Format**: Support both `HH:mm` and `HH:mm:ss` formats
- 🧪 **Comprehensive Testing**: 16 tests (10 unit + 6 integration) + 23 API scenarios

## Technology Stack

- **Java 21** (Eclipse Adoptium)
- **Spring Boot 3.5.9-SNAPSHOT**
- **Spring Data JPA** / Hibernate
- **H2 Database** (in-memory for dev/test)
- **JUnit 5** + Mockito
- **Jackson** (JSON serialization)
- **Maven** (build tool)

## Quick Start

### Prerequisites

- Java 21 or higher
- Maven 3.8+
- Git

### 1. Change to reservation-api


```bash
cd reservation-api
```

### 2. Compile Project

```bash
./mvnw.cmd clean compile
```

### 3. Run Unit & Integration Tests

```bash
# All tests
./mvnw.cmd test

# Only Service layer unit tests
./mvnw.cmd test -Dtest=ReservationServiceTest

# Only Controller layer integration tests
./mvnw.cmd test -Dtest=ReservationControllerTest
```

### 4. Package Application

```bash
./mvnw.cmd clean package -DskipTests
```

### 5. Start Application

```bash
java -jar target/restaurant-api-1.0.0.jar
```

Application will start on `http://localhost:8080`. Verify:

```bash
curl http://localhost:8080/api/home
# Expected: Hello from Restaurant API
```

## API Reference

### Restaurant Management

| Method | Endpoint | Description | Status Code |
|--------|----------|-------------|------------|
| POST | `/api/restaurants` | Create restaurant | 201 / 400 |
| GET | `/api/restaurants` | List all restaurants | 200 |
| GET | `/api/restaurants/{id}` | Get restaurant details | 200 / 404 |

**Example: Create Restaurant**
```bash
curl -X POST http://localhost:8080/api/restaurants \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Restaurant",
    "address": "123 Main St",
    "phone": "555-0123",
    "openTime": "11:00:00",
    "closeTime": "23:00:00",
    "tables": [
      {"tableNumber": 1, "capacity": 2},
      {"tableNumber": 2, "capacity": 4}
    ]
  }'
```

### Customer Management

| Method | Endpoint | Description | Status Code |
|--------|----------|-------------|------------|
| POST | `/api/customers` | Create customer | 201 / 400 |
| GET | `/api/customers/{id}` | Get customer details | 200 / 404 |

**Example: Create Customer**
```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Alice Johnson",
    "email": "alice@example.com",
    "phone": "555-1001"
  }'
```

### Reservation Management

| Method | Endpoint | Description | Status Code |
|--------|----------|-------------|------------|
| POST | `/api/reservations` | Create reservation | 201 / 400 / 409 |
| GET | `/api/reservations/{id}` | Get reservation details | 200 / 404 |
| POST | `/api/reservations/{id}/cancel` | Cancel reservation | 200 / 404 / 409 |
| GET | `/api/reservations/customer/{customerId}` | Customer reservation history | 200 |
| GET | `/api/reservations/availability?restaurantId={id}&date={date}` | Check availability | 200 |

**Example: Create Reservation (supports both HH:mm and HH:mm:ss)**
```bash
# Using HH:mm format
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "restaurantId": 1,
    "tableId": 1,
    "customerId": 1,
    "date": "2025-12-05",
    "time": "18:00",
    "numGuests": 2,
    "durationMinutes": 120
  }'

# Using HH:mm:ss format
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "restaurantId": 1,
    "tableId": 1,
    "customerId": 1,
    "date": "2025-12-05",
    "time": "18:00:00",
    "numGuests": 2,
    "durationMinutes": 120
  }'
```

## Business Rules

### Reservation Creation Validation

1. **Required Fields** → Returns 400 Bad Request
   - restaurantId, tableId, customerId, date, time required
   - numGuests ≥ 1

2. **Time Format** → Returns 400 Bad Request
   - date format: `yyyy-MM-dd`
   - time format: `HH:mm` or `HH:mm:ss`

3. **Business Rule Conflicts** → Returns 409 Conflict
   - Cannot reserve past dates: `Cannot book in the past`
   - Guests exceed table capacity: `Number of guests exceeds table capacity`
   - Time slot overlap: `Table already booked (time slot overlaps)`
   - Outside restaurant hours: `Booking outside opening hours`

4. **Resource Not Found** → Returns 404 Not Found
   - Restaurant, table, or customer does not exist

## Testing

### H2 Console (Optional Database Viewer)

Access the H2 Console to view and query the in-memory database:

**URL**: `http://localhost:8080/h2-console`

**Connection Details**:
- JDBC URL: `jdbc:h2:mem:restaurantdb`
- Driver Class: `org.h2.Driver`
- User: `sa` (default)
- Password: (leave blank)

Click "Connect" to access the console. You can run SQL queries to inspect tables, data, and schema.

### Unit Tests (Mockito)

`src/test/java/com/restaurant/service/ReservationServiceTest.java` — 10 tests

Coverage of `ReservationService#create()` key branches:
- ✅ Successful reservation creation
- ✅ Capacity exceeded
- ✅ Time conflict
- ✅ Past date
- ✅ Before opening / after closing
- ✅ Restaurant not found
- ✅ Null dependency fields
- ✅ Cancel reservation
- ✅ Get non-existent reservation

### Integration Tests (MockMvc)

`src/test/java/com/restaurant/controller/ReservationControllerTest.java` — 6 tests

HTTP endpoint verification:
- ✅ POST /api/reservations → 201 Created / 400 Bad Request
- ✅ GET /api/reservations/{id} → 200 OK / 404 Not Found
- ✅ POST /api/reservations/{id}/cancel → 200 OK
- ✅ GET /api/reservations/customer/{customerId}
- ✅ GET /api/reservations/availability

### API Test Scenarios

`api-tests.http` — 23 REST Client requests

Includes:
- Initialization: Create restaurants, customers
- Happy Path: Reservations, queries, cancellations, flexible time format
- Business Rule Conflicts: Double booking, past date, capacity, operating hours (5 tests)
- Validation Errors: Negative guests, invalid format, missing fields (6 tests)
- 404 Not Found: Non-existent resources (3 tests)

**Run in VS Code REST Client**: Open `api-tests.http` file and click "Send Request" on each request.

## Project Structure

```
reservation-api/
├── src/
│   ├── main/java/com/restaurant/
│   │   ├── Application.java              # Spring Boot entry point
│   │   ├── controller/                   # REST endpoints
│   │   │   ├── HomeController.java
│   │   │   ├── RestaurantController.java
│   │   │   ├── CustomerController.java
│   │   │   └── ReservationController.java
│   │   ├── service/                      # Business logic
│   │   │   ├── RestaurantService.java
│   │   │   ├── CustomerService.java
│   │   │   └── ReservationService.java
│   │   ├── repository/                   # Data access
│   │   │   ├── RestaurantRepository.java
│   │   │   ├── CustomerRepository.java
│   │   │   ├── ReservationRepository.java
│   │   │   └── RestaurantTableRepository.java
│   │   ├── model/                        # Entities
│   │   │   ├── Restaurant.java
│   │   │   ├── Customer.java
│   │   │   ├── Reservation.java
│   │   │   ├── RestaurantTable.java
│   │   │   └── ReservationStatus.java
│   │   ├── dto/                          # Data transfer objects
│   │   │   ├── request/
│   │   │   │   ├── CreateRestaurantRequest.java
│   │   │   │   ├── CreateCustomerRequest.java
│   │   │   │   ├── CreateReservationRequest.java
│   │   │   │   └── FlexibleLocalTimeDeserializer.java
│   │   │   └── response/
│   │   │       ├── RestaurantResponse.java
│   │   │       ├── CustomerResponse.java
│   │   │       ├── ReservationResponse.java
│   │   │       └── RestaurantTableResponse.java
│   │   ├── mapper/                       # DTO mapping
│   │   │   └── SimpleMapper.java
│   │   ├── exception/                    # Custom exceptions
│   │   │   ├── BusinessException.java
│   │   │   ├── ConflictException.java
│   │   │   └── ResourceNotFoundException.java
│   │   └── web/                          # Web configuration
│   │       └── GlobalExceptionHandler.java
│   ├── resources/
│   │   └── application.properties
│   └── test/java/com/restaurant/
│       ├── service/
│       │   └── ReservationServiceTest.java
│       └── controller/
│           └── ReservationControllerTest.java
├── pom.xml
├── api-tests.http
└── README.md
```

## Architecture Design

### Layered Architecture

```
┌─────────────────────────────────────────────┐
│           REST Controller Layer             │
│     (HTTP request/response handling)        │
└────────────────┬────────────────────────────┘
                 │
┌────────────────▼────────────────────────────┐
│            Service Layer                    │
│   (Business logic, validation, rules)       │
└────────────────┬────────────────────────────┘
                 │
┌────────────────▼────────────────────────────┐
│          Repository Layer                   │
│      (Database access via JPA)              │
└────────────────┬────────────────────────────┘
                 │
┌────────────────▼────────────────────────────┐
│           H2 Database                       │
│        (In-memory for dev/test)             │
└─────────────────────────────────────────────┘
```

### Exception Handling Flow

```
Request → Controller → @Valid Bean Validation
                           ↓
                    MethodArgumentNotValidException
                           ↓
                    GlobalExceptionHandler
                           ↓
                    400 Bad Request (JSON)
```

### Reservation Creation Flow

```
1. CreateReservationRequest (with Bean Validation + @Valid)
        ↓
2. ReservationController#create()
        ↓
3. ReservationService#create()
   - Explicit validation (restaurantId, tableId, customerId, date, time)
   - Past date check
   - Capacity validation
   - Time conflict check
   - Operating hours validation
        ↓
4. reservationRepository.save(reservation)
        ↓
5. SimpleMapper.toReservationResponse(reservation)
        ↓
6. 201 Created + JSON response
```

## Database Constraints

### Entity-Level Constraints

| Entity | Constraint | Description |
|--------|-----------|-------------|
| Customer | UNIQUE(email) | Email uniqueness |
| Customer | NOT NULL(fullName, email) | Required fields |
| Restaurant | NOT NULL(name, openTime, closeTime) | Required fields |
| RestaurantTable | UNIQUE(restaurant_id, tableNumber) | Table number unique per restaurant |
| RestaurantTable | NOT NULL(capacity, restaurant_id) | Required fields |

### Cascade Operations

- Customer deletion cascades to associated reservations
- Restaurant deletion cascades to tables and reservations
- RestaurantTable deletion cascades to reservations

## Performance Optimization Recommendations

1. **Indexing**: Add database indexes on `Reservation.date`, `Reservation.customerId`
2. **Pagination**: Add pagination support to `/api/reservations/customer/{id}`
3. **Caching**: Cache restaurant operating hours (low change frequency)
4. **Transaction Isolation**: Use `SERIALIZABLE` isolation for reservation creation to prevent concurrent conflicts

## FAQ

**Q: What time formats are supported?**  
A: Reservation time supports both `HH:mm` and `HH:mm:ss` formats; date format is `yyyy-MM-dd`.

**Q: How are time conflicts handled?**  
A: System checks confirmed/pending reservations for overlap; returns 409 Conflict if found.

**Q: Can reservations be modified?**  
A: Current system does not support modification; cancel and recreate instead.

**Q: Does system support concurrent reservations?**  
A: Yes, using optimistic/pessimistic locking to prevent double-booking.

## Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

## License

MIT License - See LICENSE file for details

## Contact

- 📧 Email: your-email@example.com
- 💬 Issues: https://github.com/your-username/restaurant-reservation-api/issues

---

**Last Updated**: 2025-12-06  
**Java Version**: 21  
**Spring Boot Version**: 3.5.9-SNAPSHOT
