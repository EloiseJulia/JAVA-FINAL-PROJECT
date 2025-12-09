# Restaurant Reservation API

## Author
- **Name**: mitch
- **Student ID**: 2023901705

## Project Description
This is a RESTful API for a restaurant reservation system built with Spring Boot 3.x, Java 21, Spring Data JPA, and H2 in-memory database. The API allows users to manage customers, restaurants (including tables), and reservations while enforcing key business rules such as no double-booking, capacity checks, opening hours, no past dates, and status transitions. It follows a layered architecture (Controller-Service-Repository) with DTOs for API contracts, custom exceptions, and full input validation.

Key features:
- Customer registration and profile viewing.
- Restaurant management (create, view, availability).
- Reservation creation, viewing, cancellation, and customer history.
- Automatic table assignment based on party size and availability.

The system is designed for production-like use, powering a mobile app or website similar to OpenTable.

## How to Run
1. **Prerequisites**:
   - Java 21 (JDK)
   - Maven 3.8+
   - VS Code with REST Client extension (for `api-tests.http`)

2. **Clone and Setup**:
   ```
   git clone [your-repo-url]
   cd final_project
   mvn clean install -DskipTests
   ```

3. **Run the Application**:
   ```
   mvn spring-boot:run
   ```
   - The API is available at `http://localhost:8080`.
   - H2 Database Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:restaurantdb`, Username: `sa`, Password: empty).
   - Swagger UI for API docs and testing: `http://localhost:8080/swagger-ui/index.html`.

4. **Test the API**:
   - Use `api-tests.http` in VS Code REST Client for happy/error paths.
   - Or use Swagger UI to interact with endpoints directly.

## API Endpoints

### Customers
| Method | Endpoint | Description | Request Body Example | Response |
|--------|----------|-------------|----------------------|----------|
| POST | /api/customers | Register new customer | `{"name": "John Doe", "email": "john@example.com", "phone": "1234567890"}` | 201 Created, CustomerResponse |
| GET | /api/customers/{id} | View customer profile | - | 200 OK, CustomerResponse |
| GET | /api/customers/{id}/reservations | View customer reservation history | - | 200 OK, List<ReservationResponse> |

### Restaurants
| Method | Endpoint | Description | Request Body Example | Response |
|--------|----------|-------------|----------------------|----------|
| POST | /api/restaurants | Create new restaurant with tables | `{"name": "Bistro", "address": "123 St", "openingTime": "12:00", "closingTime": "22:00", "tables": [{"number": 1, "capacity": 4}]}` | 201 Created, RestaurantResponse |
| GET | /api/restaurants | Get all restaurants | - | 200 OK, List<RestaurantSummaryResponse> |
| GET | /api/restaurants/{id} | Get restaurant details (incl. tables) | - | 200 OK, RestaurantResponse |
| GET | /api/restaurants/{id}/tables | Get restaurant tables | - | 200 OK, List<TableResponse> |
| GET | /api/restaurants/{id}/availability | Check availability for date | Query: `?date=2025-12-07` | 200 OK, List<AvailableTableResponse> |

### Reservations
| Method | Endpoint | Description | Request Body Example | Response |
|--------|----------|-------------|----------------------|----------|
| POST | /api/reservations | Create reservation (auto-assign table) | `{"customerId": 1, "restaurantId": 1, "date": "2025-12-07", "startTime": "18:00", "guests": 4}` | 201 Created, ReservationResponse |
| GET | /api/reservations/{id} | View reservation details | - | 200 OK, ReservationResponse |
| DELETE | /api/reservations/{id} | Cancel reservation | - | 204 No Content |

## Design Decisions
- **Entities & Relationships**: 
  - Customer (one-to-many Reservations).
  - Restaurant (one-to-many RestaurantTable).
  - RestaurantTable (many-to-one Restaurant, one-to-many Reservations).
  - Reservation (many-to-one Customer/Table, enum Status: PENDING, CONFIRMED, CANCELLED, COMPLETED).
  - Bidirectional mappings with CascadeType.ALL for child persistence.
- **Time Handling**: LocalDate for date, LocalTime for startTime; fixed 2-hour duration (120 minutes). Overlap check: start1 < end2 && start2 < end1.
- **Availability**: GET /restaurants/{id}/availability?date returns tables with no active reservations on date (filtered by capacity in response sorting).
- **Auto-Assignment**: Creates reservation by selecting smallest capacity >= guests from available tables; overlap checked post-assignment.
- **Status Flow**: PENDING (default) → CONFIRMED (auto on create) → CANCELLED/COMPLETED. Cancellation only from PENDING/CONFIRMED.
- **Validation**: Bean Validation on DTOs/entities; Service-level for business rules (e.g., date > now, time in hours).
- **Exceptions**: Hierarchy from BusinessException; Global handler maps to ErrorResponse with HTTP codes (400 Validation, 404 Not Found, 409 Conflict, 500 Generic).
- **Clean Code**: Methods ≤25 lines; constants for durations/hours; DTOs prevent entity exposure; no magic numbers.

## Challenges & Solutions
- **Double-Booking Prevention**: Initial JPQL overlap query failed in H2 (plusMinutes unsupported). Solution: Fetch date reservations, filter overlaps in Java (transparent, testable).
- **Auto-Table Assignment**: Ensured smallest fit by sorting tables by capacity; handled no-match with NoAvailableTableException.
- **Time Overlaps**: Defined clear logic in Service loop; tested edge cases (exact start/end) in unit tests.
- **DTO Serialization**: Nested entities in requests caused Jackson errors. Solution: Simple DTOs for create (e.g., CreateTableRequest), mapped to entities in Service.
- **Test Coverage**: Mocked repositories for isolation; covered success/error (capacity, date, overlap, cancellation) with JUnit 5/Mockito (6+ tests).

## Additional Notes
- **Database**: H2 in-memory for development; schema auto-created (create-drop).
- **Testing**: `api-tests.http` covers 15+ scenarios (happy/error); unit tests in `src/test/java`.
- **Bonus Features**: Swagger/OpenAPI for docs/UI; unit tests with Mockito; automatic sample data on startup.
- **Deployment**: For production, swap H2 for PostgreSQL/MySQL in application.yml.

