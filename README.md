# Restaurant Reservation API

Author: _Your Name_  
Java 21 · Spring Boot 3 · H2 In-Memory DB

## How to Run
```bash
mvn spring-boot:run
# or inside reservation-api:
./mvnw spring-boot:run
```
API base URL: `http://localhost:8080/api`

## API Endpoints
| Method | Path | Description |
| ------ | ---- | ----------- |
| POST | /api/restaurants | Create restaurant with tables |
| GET | /api/restaurants | List restaurants |
| GET | /api/restaurants/{id} | Get restaurant details (includes tables) |
| POST | /api/customers | Create customer |
| POST | /api/reservations | Create reservation |
| GET | /api/reservations/{id} | Get reservation details |
| DELETE | /api/reservations/{id} | Cancel reservation |

## Design Decisions
- **DTO Pattern**: Controllers only accept/return DTOs, keeping JPA entities internal and allowing validation at the boundary.
- **Business Rules & Overlap Check**: Reservations are 2-hour slots (`RESERVATION_DURATION_HOURS` constant). Double booking is prevented by checking time-window overlap: a conflict exists when `newStart < existingEnd && existingStart < newEnd`, ignoring cancelled reservations.
- **Validation & Exceptions**: Bean Validation on DTOs, custom `ResourceNotFoundException` (404) and `BusinessException` (409), handled centrally in `GlobalExceptionHandler`.

## Testing
- REST Client scenarios live in `api-tests.http` (VS Code REST Client). Covers happy paths (create/list/cancel) and rule violations (double booking, capacity, past date, missing restaurant).

## Notes
- H2 console: `http://localhost:8080/h2-console` (url `jdbc:h2:mem:restaurantdb`).
