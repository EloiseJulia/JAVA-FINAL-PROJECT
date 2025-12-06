# Restaurant Reservation API

## Author Information

- Name: Terry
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

### Bonus Features
- ✅ **Swagger Documentation** - Interactive API documentation at `/swagger-ui/index.html`
- ✅ **JUnit Unit Tests** - Comprehensive unit tests for core business logic
- ✅ **Review/Rating System** - Customers can rate and review restaurants (1-5 stars)
- ✅ **JWT Authentication** - Secure authentication using JSON Web Tokens

## Technology Stack

- **Framework:** Spring Boot 3.3.5
- **Language:** Java 21
- **Database:** H2 (in-memory)
- **ORM:** Spring Data JPA
- **Validation:** Spring Validation (Bean Validation)
- **Security:** Spring Security + JWT Authentication
- **Documentation:** Swagger/OpenAPI 3.0
- **Testing:** JUnit 5, Mockito
- **Build Tool:** Maven

## How to Run
# Environment Variables & Configuration

The main configuration file is `src/main/resources/application.properties`. Key configuration items:

| Property                | Description                                  | Example Value                |
|-------------------------|----------------------------------------------|------------------------------|
| `spring.datasource.url` | H2 database connection URL                   | `jdbc:h2:mem:restaurantdb`   |
| `spring.datasource.username` | Database username                        | `sa`                         |
| `spring.datasource.password` | Database password                        | *(empty)*                    |
| `spring.jpa.hibernate.ddl-auto` | Schema generation strategy             | `update`                     |
| `jwt.secret`            | JWT signing secret (custom property)         | `your_jwt_secret_key`        |
| `jwt.expiration`        | JWT token expiration in ms (custom property) | `86400000`                   |

**Note:**
- For security, do not hardcode sensitive values (e.g., the JWT secret) into a public repository. Use environment variables or CI/CD secret injection.
- To customize the JWT secret, set `jwt.secret=your_secret_key` in `src/main/resources/application.properties` or provide it through an environment variable.
- For more configuration options, refer to the official Spring Boot documentation.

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

## API Documentation

### Interactive Documentation (Swagger UI)
Visit `http://localhost:8080/swagger-ui/index.html` to access the interactive API documentation. You can view all endpoints, test them directly from the browser, and see request/response schemas.

### Test Suite
Detailed API tests are available in the `api-tests.http` file which serves as both documentation and executable tests.

# API Request & Response Examples

Below are typical request and response JSON examples for key endpoints:

**Register Customer**
Request:
```json
{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "phoneNumber": "1234567890",
  "password": "password123"
}
```
Response:
```json
{
  "token": "eyJhbGciOi...",
  "email": "alice@example.com",
  "name": "Alice Johnson",
  "role": "CUSTOMER"
}
```

**Create Reservation**
Request:
```json
{
  "customerId": 1,
  "tableId": 2,
  "reservationTime": "2025-12-10T18:30:00",
  "numberOfGuests": 4
}
```
Response:
```json
{
  "id": 10,
  "customerId": 1,
  "tableId": 2,
  "reservationTime": "2025-12-10T18:30:00",
  "numberOfGuests": 4,
  "status": "PENDING"
}
```

**Error Response (Validation Failed)**
```json
{
  "timestamp": "2025-12-07T12:00:00.000+08:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Number of guests exceeds table capacity",
  "path": "/api/reservations"
}
```

## API Endpoints

### Authentication Endpoints
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/register` | Register a new customer account |
| POST | `/api/auth/login` | Login and receive a JWT token |

### Restaurant Endpoints
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/restaurants` | Get all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant details |
| POST | `/api/restaurants` | Create a new restaurant |
| PUT | `/api/restaurants/{id}` | Update restaurant details |
| DELETE | `/api/restaurants/{id}` | Delete a restaurant |

### Table Endpoints
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/tables` | Create a new table |
| GET | `/api/tables/{id}` | Get table details |
| GET | `/api/tables/restaurant/{restaurantId}` | Get all tables for a restaurant |

### Customer Endpoints
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/customers` | Get all customers |
| GET | `/api/customers/{id}` | Get customer profile |
| POST | `/api/customers` | Register new customer |
| PUT | `/api/customers/{id}` | Update customer profile |
| DELETE | `/api/customers/{id}` | Delete a customer |

### Reservation Endpoints
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/reservations` | Get all reservations |
| GET | `/api/reservations/{id}` | View reservation details |
| POST | `/api/reservations` | Create new reservation |
| PUT | `/api/reservations/{id}` | Update reservation (guests/status) |
| PUT | `/api/reservations/{id}/cancel` | Cancel reservation |
| GET | `/api/reservations/customer/{customerId}` | View customer reservation history |

### Review Endpoints
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/reviews` | Add a new review |
| GET | `/api/reviews/restaurant/{id}` | Get reviews for a restaurant |
| GET | `/api/reviews/customer/{id}` | Get reviews by a customer |

## JWT Authentication

### How to Use JWT Authentication

1. **Register a new account:**
```bash
POST /api/auth/register
{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "phoneNumber": "1234567890",
  "password": "password123"
}
```
Returns: `{ "token": "eyJhbGciOi...", "email": "alice@example.com", "name": "Alice Johnson", "role": "CUSTOMER" }`

2. **Login with existing credentials:**
```bash
POST /api/auth/login
{
  "email": "alice@example.com",
  "password": "password123"
}
```
Returns: `{ "token": "eyJhbGciOi...", ... }`

3. **Access protected endpoints:**
Include the JWT token in the Authorization header:
```
Authorization: Bearer eyJhbGciOi...
```

### Protected Endpoints
All API endpoints (except `/api/auth/register`, `/api/auth/login`, and Swagger documentation) require JWT authentication.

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

### Day 2 ✅ Completed
- [x] Create Repository interfaces
- [x] Implement Service business logic layer
- [x] Implement availability checking logic

### Day 3-4 ✅ Completed
- [x] Create DTO classes
- [x] Implement REST Controllers
- [x] Implement global exception handler

### Day 5-6 ✅ Completed
- [x] Create API test file (api-tests.http)
- [x] Perform comprehensive testing
- [x] Fix bugs in validation logic

### Day 7 ✅ Completed
- [x] Final review and documentation refinement

### Bonus Features ✅ Completed
- [x] Swagger/OpenAPI documentation integration
- [x] JUnit 5 unit tests for core services
- [x] Review and rating system implementation
- [x] JWT authentication and authorization

## Testing

### Unit Tests
The project includes JUnit 5 unit tests for core business logic:
- `ReservationServiceTest.java` - Tests reservation creation, conflict detection, and validation

To run all unit tests:
```bash
mvn test
```

### API Integration Tests
The project includes a comprehensive API test suite located in `api-tests.http`.

#### How to Run API Tests
1. Install the **REST Client** extension for VS Code.
2. Open `api-tests.http`.
3. Click "Send Request" above each test case.
4. The response will appear in a separate window.

The test suite covers:
- Happy paths for all resources (Customer, Restaurant, Table, Reservation, Review)
- JWT authentication (register, login, protected endpoints)
- Business rule violations (Double-booking, Capacity exceeded, Operating hours)
- Error handling (401 Unauthorized, 404 Not Found, 400 Bad Request, 409 Conflict)

## Known Issues and Solutions

- **H2 Database Reset**: Since the database is in-memory, all data is lost when the application restarts. This is by design for development purposes.
- **Timezone Handling**: The application currently uses the server's local time. For production, UTC should be enforced.

## Reference Resources

- [Spring Boot Official Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA Documentation](https://spring.io/projects/spring-data-jpa)
- [Jakarta EE Bean Validation Standard](https://jakarta.ee/specifications/bean-validation/3.0/)

---

**Last Updated:** December 7, 2025
