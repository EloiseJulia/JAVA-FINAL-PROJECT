# Restaurant Reservation API

## Author

- Name: [Your Name]
- Student ID: [Your ID]

## Project Description

Spring Boot API to manage restaurants, customers, and reservations with business rules: no double-booking, capacity validation, opening hours, no past reservations, and controlled status transitions.

## How to Run

```powershell
mvn spring-boot:run -f .\reservation-api\pom.xml
```

API available at: `http://localhost:8080`

## API Endpoints

### Restaurants

- GET `/api/restaurants` — List restaurants
- GET `/api/restaurants/{id}` — Restaurant details (includes tables)
- POST `/api/restaurants` — Create restaurant
- POST `/api/restaurants/{id}/tables` — Add table to restaurant
- GET `/api/restaurants/{id}/availability?date=YYYY-MM-DD` — Date-only available tables (excludes tables booked that day)
- GET `/api/restaurants/{id}/availability?date=YYYY-MM-DD&time=HH:mm:ss` — Time-slot availability (2h slot overlap detection)

### Customers

- POST `/api/customers` — Register customer
- GET `/api/customers/{id}` — Get customer profile
- GET `/api/customers/{id}/reservations` — Customer reservation history (latest first)

### Reservations

- POST `/api/reservations` — Create reservation
- GET `/api/reservations/{id}` — Get reservation
- POST `/api/reservations/{id}/cancel` — Cancel reservation (PENDING/CONFIRMED only)
- POST `/api/reservations/{id}/confirm` — Confirm reservation (PENDING → CONFIRMED)
- POST `/api/reservations/{id}/complete` — Complete reservation (CONFIRMED → COMPLETED)

## Design Decisions

- Layered architecture: Controller → Service → Repository; DTO boundary for requests/responses.
- Fixed slot duration `DEFAULT_SLOT_HOURS = 2` hours (public constant) used for overlap checks.
- Overlap rule: existingStart < newEnd AND existingEnd > newStart (existingEnd = existingStart + slotHours).
- Date-only availability excludes tables with any active (PENDING/CONFIRMED) reservation on that date.
- Time-slot availability performs precise overlap detection against active reservations.
- Status transitions enforced in service layer; invalid transitions raise conflicts.

## Sample Properties

Configured H2 in-memory DB, JPA `create-drop`, and JSON time settings in `src/main/resources/application.properties`.

## Business Rules

1. No double-booking: Overlap detection on 2-hour slot.
2. Capacity check: guests ≤ table capacity.
3. Opening hours: reservationTime between `openTime` and `closeTime`.
4. No past reservations: reservationTime must be future.
5. Cancellation: only PENDING or CONFIRMED can be cancelled.
6. Completion: only CONFIRMED can be completed.

## Error Responses

| Status | When |
|--------|------|
| 201 Created | Successful resource creation |
| 400 Bad Request | Validation issues (missing fields) |
| 404 Not Found | Resource does not exist |
| 409 Conflict | Business rule violation (double-booking, capacity, past time, opening hours, invalid status transition) |

## Testing

Use `reservation-api/api-tests.http` (VS Code REST Client) for happy path and error scenarios. Includes: success create, double-booking, capacity overflow, past time, outside hours, cancel/confirm/complete, history, invalid payload. Additional scenarios recommended: repeated cancel, cancel completed, not-found resource.
