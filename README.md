# Restaurant Reservation API

## Author
- Name: [Rayne Gao]
- Student ID: [2023903116]

## Project Description
A Spring Boot REST API for managing restaurants, tables, customers, reservations, and reviews. Supports JWT-based authentication, availability checking, and business-rule enforcement (capacity, no double-booking, opening hours, no past reservations, proper status transitions).

## How to Run
1. Clone the repository and switch to your student-ID branch.
2. Navigate to the project folder: `cd reservation`
3. Run: `mvn -DskipTests spring-boot:run`
4. API available at: `http://localhost:8090`
5. H2 console: `http://localhost:8090/h2-console` (JDBC URL `jdbc:h2:mem:restaurantdb`, user/password empty)

## How to Test
- Unit/Service tests: `mvn test` (covers AuthService, RestaurantService, ReservationService, ReviewService, plus a controller slice).
- HTTP flow tests: use `api-tests.http` (IDE HTTP client) or run equivalent curl/Postman calls; typical flow: register -> login (capture token) -> create customer -> list restaurants/availability -> create reservation -> cancel/review.
- Sample test results: see `api-test-results.json` (generated from a full happy-path run).

## Error Response Format
All errors are wrapped by the global exception handler in a consistent JSON:
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Cannot book in the past",
  "path": "/api/reservations",
  "timestamp": "2025-12-03T15:07:46.9622937"
}
```
Typical statuses: `400` (validation/business rule), `401/403` (auth/authz), `404` (not found), `409` (conflict, e.g., duplicate registration or double booking).

## API Endpoints

### Auth
| Method | Endpoint              | Description          |
| ------ | --------------------- | -------------------- |
| POST   | /api/auth/register    | Register new user    |
| POST   | /api/auth/login       | Login and get JWT    |

### Restaurants
| Method | Endpoint                         | Description                    |
| ------ | -------------------------------- | ------------------------------ |
| GET    | /api/restaurants                 | List restaurants               |
| GET    | /api/restaurants/{id}            | Get restaurant detail          |
| POST   | /api/restaurants                 | Create restaurant (with tables)|
| GET    | /api/restaurants/{id}/availability?date=YYYY-MM-DD&time=HH:mm | Check table availability |

### Reservations
| Method | Endpoint                                 | Description                    |
| ------ | ---------------------------------------- | ------------------------------ |
| POST   | /api/reservations                        | Create reservation             |
| GET    | /api/reservations/{id}                   | Get reservation                |
| POST   | /api/reservations/{id}/cancel            | Cancel reservation             |

### Customers
| Method | Endpoint                     | Description                  |
| ------ | ---------------------------- | ---------------------------- |
| POST   | /api/customers               | Create customer              |
| GET    | /api/customers/{id}          | Get customer detail          |
| GET    | /api/customers/{id}/reservations | List customer reservations |

### Reviews
| Method | Endpoint                      | Description                           |
| ------ | ----------------------------- | ------------------------------------- |
| POST   | /api/reviews?customerId={cid} | Create review (only completed bookings)|
| GET    | /api/reviews/restaurant/{id}  | List reviews by restaurant            |
| GET    | /api/reviews/customer/{id}    | List reviews by customer              |

## Sample Usage (HTTP Client)
See `api-tests.http` for ready-to-run requests. Typical flow:
1) Register -> 2) Login to get token -> 3) Create customer -> 4) List restaurant & availability -> 5) Create reservation -> 6) Cancel or review.

## Design Decisions
- **Layered architecture:** Controllers handle HTTP, Services enforce business rules, Repositories handle persistence.
- **Business rules:** Capacity validation, no double-booking (per table/time/status), opening hours check, no past reservations, controlled status transitions.
- **JWT security:** `/api/auth/**` and `/h2-console/**` are public; others require Bearer token.
- **Data seeding:** `data.sql` seeds a demo restaurant, tables, user, and sample reservation for quick testing.
- **DTOs and mappers:** Requests/responses decouple API from entities; bean validation on DTOs.
- **Exception handling:** Custom exceptions with a global handler returning consistent JSON errors.

## Challenges & Solutions
- **Schema vs data initialization race:** Enabled `spring.jpa.defer-datasource-initialization=true` so `data.sql` runs after schema creation.
- **H2 insert quoting issues:** Fixed `data.sql` string quoting to avoid syntax errors.
- **Port conflicts:** Configured `server.port=8090` to avoid clashes; document override option via `--server.port`.
- **Demo data collisions:** Removed hard-coded IDs in seeds to let identity columns generate, preventing PK conflicts.
