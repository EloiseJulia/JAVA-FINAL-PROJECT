# Restaurant Reservation API

## Author Information

- Student ID: 2023900899

## Project Description

This is a REST API for a restaurant reservation system developed using Spring Boot 3.x and Java 21. The system allows customers to browse restaurants, check available time slots, and make reservations. It simulates a real-world reservation platform like OpenTable or The Fork.

## Project Features

### Core Functionality
- ✅ **Restaurant Management** - View all restaurants, view restaurant details, check available time slots
- ✅ **Reservation Management** - Create reservations, view reservation details, cancel reservations, view reservation history
- ✅ **Customer Management** - Register new customers, view customer profiles

### Implemented Business Rules
1. **No Double-Booking** - A table cannot have two reservations for the same time slot
2. **Capacity Validation** - Number of guests cannot exceed table capacity
3. **Operating Hours Check** - Reservations must be within restaurant operating hours
4. **No Past Reservations** - Cannot book for dates/times in the past
5. **Reservation Status Management** - Only PENDING or CONFIRMED reservations can be cancelled

## Technology Stack

- **Framework:** Spring Boot 3.5.8
- **Language:** Java 21
- **Database:** H2 (in-memory)
- **ORM:** Spring Data JPA
- **Validation:** Spring Validation (Bean Validation)
- **Build Tool:** Maven

## How to Run

### Prerequisites
- Java 21 or higher
- Maven 3.6+

### Starting the Application

```bash
# Navigate to project directory
cd reservation-api

# Clean previous builds
mvn clean

# Compile the project
mvn compile

# Start the application
mvn spring-boot:run
```

The application will start at `http://localhost:8080`.

### Accessing the Database Console (Optional)

The H2 database console can be accessed at:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:restaurantdb`
- Username: `sa`
- Password: (leave empty)

## Project Structure

```
src/main/java/com/restaurant/reservation_api/
├── model/                 # JPA Entity Classes
│   ├── Restaurant.java    # Restaurant Entity
│   ├── Table.java         # Dining Table Entity
│   ├── Customer.java      # Customer Entity
│   ├── Reservation.java   # Reservation Entity
│   └── ReservationStatus.java  # Reservation Status Enum
├── exception/             # Custom Exceptions
│   ├── BusinessException.java
│   ├── ResourceNotFoundException.java
│   └── ConflictException.java
├── repository/            # Data Access Layer (Spring Data JPA)
├── service/               # Business Logic Layer
├── controller/            # REST Controllers
├── dto/                   # Data Transfer Objects
└── ReservationApiApplication.java  # Main Application

```

## API Endpoints (Planned)

Detailed API documentation will be completed during further development.

### Restaurant Endpoints
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/restaurants` | Get all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant details (including tables) |
| GET | `/api/restaurants/{id}/availability` | Check available time slots for a specific date |

### Reservation Endpoints
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/reservations` | Create new reservation |
| GET | `/api/reservations/{id}` | View reservation details |
| PUT | `/api/reservations/{id}/cancel` | Cancel reservation |
| GET | `/api/customers/{customerId}/reservations` | View customer reservation history |

### Customer Endpoints
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/customers` | Register new customer |
| GET | `/api/customers/{id}` | View customer profile |

## Design Decisions

### Entity Relationship Design
- **Restaurant (1) ←→ (Many) Table** - One restaurant has multiple tables
- **Table (1) ←→ (Many) Reservation** - One table can have multiple reservations
- **Customer (1) ←→ (Many) Reservation** - One customer can have multiple reservations
- **Reservation (Many) ←→ (1) Table** - One reservation corresponds to one table
- **Reservation (Many) ←→ (1) Customer** - One reservation corresponds to one customer

### Reservation Status Flow
```
PENDING ──→ CONFIRMED ──→ COMPLETED
  ↓
CANCELLED (Can transition to CANCELLED from PENDING/CONFIRMED at any time)
```

### Reservation Conflict Detection
- On the same table, different reservations cannot have overlapping time periods
- Detection Logic: If two reservation time periods intersect, a conflict occurs

### Data Validation
- All required fields are annotated with `@NotNull` or `@NotBlank`
- Email fields use `@Email` validation
- Phone numbers use regex pattern validation
- Number of guests and capacity use `@Min` validation

## Exception Handling

The system uses a global exception handler to process all exceptions and return appropriate HTTP status codes:

- `400 Bad Request` - Input validation failed
- `404 Not Found` - Resource not found
- `409 Conflict` - Business rule violation (e.g., double-booking)
- `500 Internal Server Error` - Server internal error

## Development Progress

### Day 1 ✅ Completed
- [x] Project initialization and dependency configuration
- [x] Create core entity classes (Restaurant, Table, Customer, Reservation)
- [x] Create reservation status enum
- [x] Create custom exception classes
- [x] Configure application.properties
- [x] First code commit

### Day 2 (Planned)
- [ ] Create Repository interfaces
- [ ] Implement Service business logic layer
- [ ] Implement availability checking logic

### Day 3-4 (Planned)
- [ ] Create DTO classes
- [ ] Implement REST Controllers
- [ ] Implement global exception handler

### Day 5-6 (Planned)
- [ ] Create API test file (api-tests.http)
- [ ] Perform comprehensive testing

### Day 7 (Planned)
- [ ] Final review and documentation refinement

## Testing Plan

An `api-tests.http` file will be created with the following test scenarios:
- Successfully create reservation
- Double-booking scenario (should fail)
- Past time booking scenario (should fail)
- Capacity exceeded scenario (should fail)
- Outside operating hours scenario (should fail)
- Other edge cases

## Known Issues and Solutions

The project is currently in the early development stage. All features will be implemented incrementally.

## Reference Resources

- [Spring Boot Official Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA Documentation](https://spring.io/projects/spring-data-jpa)
- [Jakarta EE Bean Validation Standard](https://jakarta.ee/specifications/bean-validation/3.0/)

---

**Last Updated:** December 1, 2025
