# Restaurant Reservation API

## Author
- Name: Neil(Guo ShuHao)
- Student ID: 2023905316

## Project Description
A Spring Boot 3.x REST API for managing restaurants, dining tables, customers, and reservations. Enforces key business rules: no double-booking, capacity checks, opening hours, no past reservations, and controlled status transitions.

## How to Run
1. Prerequisites: JDK 21, Maven 3.9+
2. Build (skip tests if needed):
   ```powershell
   mvn -U -DskipTests package
   ```
3. Run the fat jar:
   ```powershell
   java -jar ".\target\reservation-api-0.0.1-SNAPSHOT.jar"
   ```
4. API available at: `http://localhost:8080`
5. H2 console: `http://localhost:8080/h2-console` (JDBC: `jdbc:h2:mem:restaurantdb`)

## API Endpoints

### Restaurants
- `GET /api/restaurants` — List restaurants
- `GET /api/restaurants/{id}` — Restaurant details
- `POST /api/restaurants` — Create restaurant (JSON request)
- `POST /api/restaurants/{id}/tables` — Add table (JSON request)
- `GET /api/restaurants/{id}/availability?date=YYYY-MM-DD&time=HH:mm:ss` — Availability

### Reservations
- `POST /api/reservations` — Create reservation (JSON)
- `GET /api/reservations/{id}` — Get reservation details
- `POST /api/reservations/{id}/cancel` — Cancel (PENDING/CONFIRMED only)
- `POST /api/reservations/{id}/confirm` — Confirm (PENDING only)
- `POST /api/reservations/{id}/complete` — Complete (CONFIRMED only)

### Customers
- `POST /api/customers` — Register customer (JSON)
- `GET /api/customers/{id}` — Customer profile
- `GET /api/customers/{id}/reservations` — Customer reservation history

## Business Rules
1. No double-booking: same table & time-slot prohibited (409)
2. Capacity check: guests must not exceed table capacity (409)
3. Opening hours: reservations only within restaurant open/close times (400/409)
4. No past reservations: reservation time must be in future (400/409)
5. Cancellation rules: only PENDING/CONFIRMED can be cancelled (409)

## Design Decisions
- Layered architecture: Controller → Service → Repository
- DTO Pattern: JSON requests mapped to DTOs; entities not exposed directly
- Global exception handler maps business/validation errors to proper HTTP codes
- Time handling: `LocalDate`, `LocalTime`, `LocalDateTime` per context
- Springdoc OpenAPI enabled for API discoverability

## Testing
- Unit tests (JUnit 5) for `ReservationService` and application context
- REST Client file: `api-tests.http` covers happy paths and error scenarios
- Quick validation script (PowerShell) available to run endpoints sequentially

## Configuration
Key settings in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:h2:mem:restaurantdb
spring.datasource.driverClassName=org.h2.Driver
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jackson.date-format=yyyy-MM-dd HH:mm:ss
spring.jackson.time-zone=Asia/Shanghai
```

## How to Validate Quickly
With app running in Terminal 1, execute requests in Terminal 2 using `api-tests.http` (VS Code REST Client) or the provided PowerShell script to assert status codes and bodies for each scenario.

## Challenges & Solutions
- Maven plugin resolution issues: prefer running packaged fat JAR instead of `spring-boot:run`
- Aligning API with JSON request bodies: controllers updated to consume DTOs and correct param names
- Enforcing rules without bloating controllers: validations centralized in service layer

## Commit Strategy
- Multiple incremental commits on `2023905316` demonstrating evolution: models/config, controllers, DTOs, services/exceptions, build config, editor settings, tests, and docs.
