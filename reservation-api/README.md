# Restaurant Reservation API

## Author
- Name: Joker
- Student ID: 2023905496

## How to Run
1. From the `reservation-api` directory run: `./mvnw spring-boot:run`
2. API base URL: `http://localhost:8080`

## API Endpoints
| Method | URL | Description |
| --- | --- | --- |
| GET | /api/restaurants | List restaurants |
| GET | /api/restaurants/{id} | Get restaurant details with tables |
| GET | /api/restaurants/{id}/availability?date=YYYY-MM-DD | Get available time slots for a date |
| GET | /api/restaurants/{id}/suggestions?date=YYYY-MM-DD&guests=N&time=HH:MM:SS | Smart time slot suggestions |
| POST | /api/restaurants | Create restaurant with tables |
| POST | /api/customers | Register a customer |
| GET | /api/customers/{id} | Get customer info |
| POST | /api/reservations | Create reservation |
| GET | /api/reservations/customer/{customerId} | Get reservations for a customer |
| GET | /api/reservations/{id} | Get reservation detail |
| DELETE | /api/reservations/{id} | Cancel reservation |
| PUT | /api/reservations/{id}/status?status=COMPLETED | Update reservation status |
| POST | /api/auth/register | Register user (JWT) |
| POST | /api/auth/login | Login (JWT) |

## Design Decisions
- **DTO first**: Controllers exchange DTOs only to keep entities hidden and decoupled from HTTP payloads.
- **Date/Time split**: `LocalDate` + `LocalTime` make opening-hours and overlap checks straightforward and timezone-safe for this scope.
- **Overlap guard**: `ReservationService` enforces a 2-hour slot; it rejects bookings when any existing reservation for the table overlaps the requested window or when no table fits capacity.
- **Suggestions**: Available slots are sorted by distance to preferred time and limited to top candidates for quick booking hints.
- **Validation at the edge**: `@Valid` on controller inputs plus Bean Validation annotations on DTOs/entities ensure bad data is rejected with 400 before business logic.
- **Clear HTTP semantics**: Creation endpoints return 201 Created; cancel uses DELETE and returns 204 No Content.
- **Security**: JWT-based auth protects reservation endpoints; use `Authorization: Bearer <token>`. Restaurant/customer reads remain public.

## Testing
- Use `api-tests.http` in the project root (VS Code REST Client / IntelliJ HTTP Client compatible).
- Start the app, then run the requests in order to cover happy path and error scenarios (double-booking, past date, capacity overflow).
- H2 in-memory DB recreates on each start, so IDs begin at 1 for the scripted scenarios.
