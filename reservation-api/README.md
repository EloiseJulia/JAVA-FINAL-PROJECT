# Restaurant Reservation API

A production-ready Spring Boot REST API for managing restaurant reservations, supporting multi-restaurant scenarios with table management, customer registration, and comprehensive reservation lifecycle operations. Built with Java 21, Spring Boot 3.3.4, and fully documented via OpenAPI/Swagger.

## Author
- Name: Chen Zihan
- Student ID: 2023900905

## Project Description
Spring Boot REST API to manage restaurants, dining tables, customers, and reservations. It enforces core business rules: no double-booking, capacity checks, opening-hour limits, and no past reservations. Designed with clean architecture (Controller → Service → Repository) and DTO pattern.

## Project Summary
- Manage restaurants and dining tables
- Register customers
- Create, confirm, complete, and cancel reservations
- Enforced rules: no double-booking, capacity checks, opening-hour limits, no past reservations

## Technology Stack
- **Java**: 21 (LTS)
- **Spring Boot**: 3.3.4
- **Spring Data JPA**: with Hibernate 6.5.3
- **Database**: H2 (in-memory, auto-configured)
- **Validation**: Jakarta Bean Validation
- **API Documentation**: SpringDoc OpenAPI 2.3.0 (Swagger UI)
- **Build Tool**: Maven 3.9+
- **Testing**: JUnit 5, Spring Boot Test

## Prerequisites
- Java 21 (JDK 21) installed and in PATH
- Maven 3.9+ (or use included Maven Wrapper `mvnw.cmd`)
- Port 8080 available

## Project Structure
```
reservation-api/
├── src/
│   ├── main/
│   │   ├── java/com/restaurant/reservationapi/
│   │   │   ├── config/           # Configuration (DataInitializer, OpenAPI)
│   │   │   ├── controller/       # REST controllers
│   │   │   ├── dto/              # Request/Response DTOs
│   │   │   ├── exception/        # Custom exceptions & global handler
│   │   │   ├── model/            # JPA entities
│   │   │   ├── repository/       # Spring Data JPA repositories
│   │   │   ├── service/          # Business logic layer
│   │   │   └── Application.java  # Spring Boot main class
│   │   └── resources/
│   │       └── application.properties  # App configuration
│   └── test/
│       └── java/                 # Unit & integration tests
├── logs/                         # Application logs
├── api-tests.http                # HTTP client test scenarios
├── pom.xml                       # Maven dependencies
└── README.md                     # This file
```

## Configuration

### Database (H2)
The application uses H2 in-memory database with the following settings:
```properties
spring.datasource.url=jdbc:h2:mem:restaurantdb
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=create-drop
```

### H2 Console Access
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:restaurantdb`
- Username: `sa`
- Password: (leave blank)

### Application Properties
Key configurations in `application.properties`:
- Server port: `8080`
- Timezone: `Asia/Shanghai`
- Logging level: `DEBUG` for application, `INFO` for Spring
- JPA: `show-sql=true`, `format-sql=true`

## Build & Run

### Using Maven Wrapper (Recommended)
```powershell
# Build the project
.\mvnw.cmd clean package

# Run the application
java -jar .\target\reservation-api-0.0.1-SNAPSHOT.jar
```

### Using Installed Maven
```powershell
# Build
mvn clean package

# Run
java -jar .\target\reservation-api-0.0.1-SNAPSHOT.jar
```

### Development Mode
```powershell
# Run with hot reload (requires spring-boot-devtools)
.\mvnw.cmd spring-boot:run
```

Service runs at `http://localhost:8080`.

## API Docs
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## API Endpoints (Tables)

### Restaurants
| Method | Endpoint                                             | Description                   |
| ------ | ---------------------------------------------------- | ----------------------------- |
| GET    | `/api/restaurants`                                   | List all restaurants          |
| GET    | `/api/restaurants/{id}`                              | Get restaurant details        |
| GET    | `/api/restaurants/{id}/availability?date=YYYY-MM-DD` | Check availability for a date |
| POST   | `/api/restaurants`                                   | Create restaurant and tables  |

### Customers
| Method | Endpoint              | Description        |
| ------ | --------------------- | ------------------ |
| POST   | `/api/customers`      | Register customer  |
| GET    | `/api/customers`      | List customers     |
| GET    | `/api/customers/{id}` | Get customer by id |

### Reservations
| Method | Endpoint                                  | Description                    |
| ------ | ----------------------------------------- | ------------------------------ |
| POST   | `/api/reservations`                       | Create reservation             |
| GET    | `/api/reservations`                       | List all reservations          |
| GET    | `/api/reservations/{id}`                  | Get reservation details        |
| POST   | `/api/reservations/{id}/confirm`          | Confirm reservation            |
| POST   | `/api/reservations/{id}/complete`         | Complete reservation           |
| POST   | `/api/reservations/{id}/cancel`           | Cancel reservation             |
| GET    | `/api/reservations/customer/{customerId}` | Customer's reservation history |

## Quick Start (E2E via REST Client)
Use `api-tests.http` in VS Code:
1. Create a restaurant with tables
2. Register a customer (unique email via `{{$timestamp}}`)
3. Create a reservation — happy path uses `tableId=2`, `2030-01-02 13:00:00`
4. Confirm the reservation
5. Complete the reservation

## Endpoints Overview
- Restaurants: create, list, get, availability
- Customers: register, list, get
- Reservations: create, get, confirm, complete, cancel, by-customer

## Validation & Error Codes
- 400 Bad Request: invalid input, out-of-hours, capacity exceeded
- 404 Not Found: restaurant/table/customer/reservation missing
- 409 Conflict: double-booking or invalid status transition

## Architecture & Design

### Layered Architecture
```
Controller Layer (REST API)
    ↓
Service Layer (Business Logic)
    ↓
Repository Layer (Data Access)
    ↓
Database (H2)
```

### Design Patterns
- **DTO Pattern**: Separate request/response objects from domain entities
- **Repository Pattern**: Spring Data JPA for data access abstraction
- **Service Layer**: Encapsulates business logic and transaction boundaries
- **Exception Handling**: Global `@RestControllerAdvice` for consistent error responses

### Business Rules
1. **Reservation Status Flow**:
   - `PENDING` → `CONFIRMED` → `COMPLETED`
   - `CANCELLED` is terminal (no transitions from CANCELLED)
   - Cannot cancel completed reservations

2. **Validation Rules**:
   - No past reservations
   - Guests must not exceed table capacity
   - Reservations must be within restaurant opening hours
   - No double-booking (same table, date, and time)

3. **Data Constraints**:
   - Unique customer email
   - Unique table number per restaurant
   - All temporal fields use `LocalDate` and `LocalTime`

### Key Design Decisions
- **In-memory H2**: Fast startup, ideal for development and testing
- **No authentication**: Simplified for assignment scope; production would add Spring Security
- **Eager validation**: Fail fast on invalid requests
- **Transaction management**: `@Transactional` on service methods
- **OpenAPI first**: Auto-generated docs ensure API contract is up-to-date

## Testing

### Unit Tests
```powershell
# Run all tests
.\mvnw.cmd test

# Run specific test class
.\mvnw.cmd test -Dtest=ReservationServiceTest

# Run with coverage
.\mvnw.cmd clean verify
```

### Test Coverage
- **Service Layer**: `ReservationService`, `RestaurantService`, `CustomerService`
- **Business Rules**: Validation logic, conflict detection, status transitions
- **Edge Cases**: Past dates, capacity limits, opening hours, double-booking

### Integration Testing
Use the included `api-tests.http` file with VS Code REST Client extension:
1. Open `api-tests.http`
2. Click "Send Request" for each scenario
3. Scenarios include:
   - Happy path: create → confirm → complete
   - Error cases: validation failures, conflicts, not found
   - Edge cases: duplicate emails, invalid times, capacity exceeded

### E2E Evidence
- Manual test results tracked in `e2e-results.json`
- Automated scenarios in `api-tests.http`

## Submission Checklist (Professor Requirements)
- Java 21 enforced; build uses `release=21`
- Build & Run commands provided; service on 8080
- Swagger available and reachable
- Validation and error codes implemented (400/404/409)
- Unit tests and E2E scenarios present (`api-tests.http`)
- E2E evidence saved in `e2e-results.json`
- Endpoints cover all required operations
- Multiple meaningful commits with clear messages
 - Branching: work on personal branch named exactly with student ID
 - Commit messages in English; descriptive and logical progression

## Dependencies

Key Maven dependencies (see `pom.xml` for full list):
- `spring-boot-starter-web` - REST API support
- `spring-boot-starter-data-jpa` - JPA/Hibernate
- `spring-boot-starter-validation` - Bean Validation
- `h2` - In-memory database
- `springdoc-openapi-starter-webmvc-ui` - Swagger UI
- `spring-boot-starter-test` - Testing framework

## Development Guide

### Adding a New Entity
1. Create entity class in `model/` with JPA annotations
2. Add repository interface in `repository/`
3. Implement service in `service/` with business logic
4. Create DTOs in `dto/request` and `dto/response`
5. Add controller in `controller/` with REST mappings
6. Write unit tests in `test/`

### Logging
Logs are written to:
- Console: All levels
- File: `logs/spring.log` (DEBUG level)

### Common Development Tasks
```powershell
# Clean build
.\mvnw.cmd clean

# Skip tests during build
.\mvnw.cmd package -DskipTests

# Run specific test
.\mvnw.cmd test -Dtest=CustomerServiceTest

# View dependency tree
.\mvnw.cmd dependency:tree
```

## Performance Considerations
- H2 in-memory database: Fast but data is lost on restart
- Connection pooling: HikariCP (default in Spring Boot)
- Query optimization: Indexed columns on frequently queried fields
- Lazy loading: Careful with N+1 query issues in JPA

## Known Limitations
- Single-instance deployment (no clustering)
- No persistent storage (data lost on restart)
- No authentication/authorization
- No email notifications for reservation confirmations
- Fixed 2-hour reservation slot (not configurable)
- No support for recurring reservations

## Future Enhancements
- [ ] Add Spring Security for authentication
- [ ] Support PostgreSQL/MySQL for production
- [ ] Implement email notifications
- [ ] Add caching with Redis
- [ ] Support for reservation modifications
- [ ] Admin dashboard UI
- [ ] Metrics and monitoring (Actuator)
- [ ] Docker containerization

## Troubleshooting

### Port 8080 Already in Use
```powershell
# Find process using port 8080
Get-NetTCPConnection -LocalPort 8080

# Kill the process
Stop-Process -Id <PID> -Force
```

### Jar File Locked During Build
```powershell
# Stop all Java processes
Get-Process -Name java | Stop-Process -Force

# Then rebuild
.\mvnw.cmd clean package
```

### H2 Console Not Accessible
- Ensure app is running
- Check `application.properties` has `spring.h2.console.enabled=true`
- Access at `http://localhost:8080/h2-console`

### Tests Failing
```powershell
# Clean and rebuild
.\mvnw.cmd clean test

# Check for port conflicts
Get-NetTCPConnection -LocalPort 8080
```

## License
MIT License - See LICENSE file for details

## Contact
- **Author**: Chen Zihan
- **Student ID**: 2023900905
- **Course**: [Course Name/Code]
- **Institution**: [University Name]
