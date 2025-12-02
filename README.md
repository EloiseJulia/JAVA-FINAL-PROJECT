# Restaurant Reservation API

## Author
- Name: Joker
- Student ID: 2023905496

## Project Description
RESTful API for managing restaurants, tables, customers, and reservations with business rules for availability, capacity, opening hours, and status transitions.

## How to Run
1. `cd reservation-api`
2. Run the app: `./mvnw spring-boot:run`
3. Base URL: `http://localhost:8080`

## API Endpoints
| Method | URL | Description |
| --- | --- | --- |
| GET | /api/restaurants | List restaurants |
| GET | /api/restaurants/{id} | Get restaurant details with tables |
| GET | /api/restaurants/{id}/availability?date=YYYY-MM-DD | Get available time slots for a date |
| POST | /api/restaurants | Create restaurant with tables |
| POST | /api/customers | Register a customer |
| GET | /api/customers/{id} | Get customer info |
| POST | /api/reservations | Create reservation |
| GET | /api/reservations/customer/{customerId} | Get reservations for a customer |
| GET | /api/reservations/{id} | Get reservation detail |
| DELETE | /api/reservations/{id} | Cancel reservation |
| PUT | /api/reservations/{id}/status?status=COMPLETED | Update reservation status |

## Design Decisions
- DTOs at the boundary: controllers accept/return DTOs only to avoid leaking entities.
- Time split: `LocalDate` + `LocalTime` to compare business hours and same-day past checks safely.
- Availability: 2-hour dining slots; availability endpoint reports slots where any table is free.
- Business guards: Service layer enforces capacity, overlap, opening hours, past-time, and status transition rules with custom exceptions and global handler.

## Challenges & Notes
- Mocking with Java 21 required Mockito subclass mock-maker configuration; added under `src/test/resources/mockito-extensions`.
- Availability uses hourly slots within opening hours; adjust slot granularity easily in `RestaurantService`.
- Use `api-tests.http` for manual end-to-end checks (happy path + conflict scenarios).
