# Restaurant Reservation API — Endpoints Cheat Sheet

Base URL: `http://localhost:8080`

- Restaurants
  - `POST /api/restaurants` — Create restaurant (with tables)
  - `GET /api/restaurants` — List restaurants
  - `GET /api/restaurants/{id}` — Restaurant details
  - `GET /api/restaurants/{id}/availability?date=YYYY-MM-DD` — Availability by date

- Customers
  - `POST /api/customers` — Register customer
  - `GET /api/customers/{id}` — Customer details

- Reservations
  - `POST /api/reservations` — Create reservation
  - `GET /api/reservations/{id}` — Reservation details
  - `POST /api/reservations/{id}/confirm` — Confirm
  - `POST /api/reservations/{id}/complete` — Complete
  - `POST /api/reservations/{id}/cancel` — Cancel
  - `GET /api/reservations/customer/{customerId}` — Customer history

Quick Test (PowerShell):

```powershell
# Start app (Maven Wrapper)
./mvnw.cmd spring-boot:run
# Then open reservation-api/api-tests.http in VS Code and run cases
```

Swagger UI (if enabled by SpringDoc):
- `http://localhost:8080/swagger-ui/index.html`

Notes:
- Time slots: 2-hour blocks within restaurant opening/closing time
- Double-booking: same table + same date + same time (excluding CANCELLED)
- Validation: capacity, opening hours, past date/time, status transitions
