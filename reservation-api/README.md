# Reservation API

Simple Restaurant Reservation REST API for the assignment.

Run

```powershell
cd "c:\Users\26313\java-final-project\reservation-api"
.\mvnw.cmd spring-boot:run
```

Endpoints (prefix `/api`)
- `GET /restaurants` - list restaurants
- `GET /restaurants/{id}` - restaurant detail with tables
- `GET /restaurants/{id}/availability?date=YYYY-MM-DD&partySize=2` - availability slots
- `POST /customers` - create customer
- `GET /customers/{id}` - get customer
- `GET /customers/{id}/reservations` - customer reservations
- `POST /reservations` - create reservation
- `GET /reservations/{id}` - get reservation
- `POST /reservations/{id}/cancel` - cancel reservation (only PENDING/CONFIRMED)

# Reservation API

Lightweight REST API for restaurant reservations built with Spring Boot, JPA and H2 (in-memory) for development.

Prerequisites

- Java 21
- Maven (the project includes the Maven Wrapper)

Run (Windows PowerShell)

```powershell
cd "c:\Users\26313\java-final-project\reservation-api"
.\mvnw.cmd spring-boot:run
```

Server: http://localhost:8080

H2 Console

- URL: `http://localhost:8080/h2-console`
- JDBC URL (default): `jdbc:h2:mem:restaurantdb`

Primary endpoints (prefix `/api`)

- `GET /api/restaurants` — list restaurants
- `GET /api/restaurants/{id}` — restaurant details with tables
- `GET /api/restaurants/{id}/availability?date=YYYY-MM-DD&partySize=2` — availability slots for the given date
- `POST /api/customers` — create customer (JSON body)
- `GET /api/customers/{id}` — get customer
- `GET /api/customers/{id}/reservations` — list customer's reservations
- `POST /api/reservations` — create reservation (JSON body)
# Reservation API

Lightweight Restaurant Reservation REST API built with Spring Boot, Spring Data JPA and H2 (in-memory) for development — created for the assignment.

## Prerequisites

- Java 21
- Maven (project includes Maven Wrapper)

## Run (Windows PowerShell)

Start from project root:

```powershell
cd "c:\Users\26313\java-final-project\reservation-api"
.\n+\mvnw.cmd spring-boot:run
```

Or run the packaged JAR after building:

```powershell
cd "c:\Users\26313\java-final-project\reservation-api"
.\mvnw.cmd -DskipTests package
java -jar target\reservation-api-0.0.1-SNAPSHOT.jar
```

Server address: `http://localhost:8080`

H2 Console (dev only): `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:restaurantdb`)

## Important: Request correlation & error debugging

The application adds an `X-Request-Id` response header for every request and includes the same `requestId` in error response bodies. If you encounter an unexpected HTTP 500, copy the `X-Request-Id` header (or the `requestId` field from the JSON error body) and provide it when asking for help — that ID lets us locate the exact server-side stack trace in the logs.

## API Endpoints (prefix `/api`)

- `GET  /api/restaurants` — list restaurants
- `GET  /api/restaurants/{id}` — restaurant detail (includes tables)
- `GET  /api/restaurants/{id}/availability?date=YYYY-MM-DD&partySize=N` — availability slots for the date
- `POST /api/customers` — create customer (JSON body)
- `GET  /api/customers/{id}` — get customer
- `GET  /api/customers/{id}/reservations` — list customer's reservations
- `POST /api/reservations` — create reservation (JSON body)
- `GET  /api/reservations/{id}` — get reservation
- `POST /api/reservations/{id}/cancel` — cancel reservation (only `PENDING`/`CONFIRMED` allowed)

All endpoints accept and return JSON. Validation errors return `400 Bad Request` with a descriptive body; business rule violations return `409 Conflict` and explain the reason.

## Business Rules

- Prevent double booking for the same table and overlapping time slots.
- Party size must not exceed table capacity.
- Reservation time must fall within restaurant opening hours.
- Cannot book past date/time.
- Only `PENDING` or `CONFIRMED` reservations can be cancelled.

## Integration testing (quick)

- A VS Code friendly test file is included: `api-tests.http`. Edit the `@date` variable at the top of that file to a present/future date before running the requests. Use the REST Client extension or run `curl` commands as shown below.

Example `curl` commands (PowerShell):

```powershell
# create customer
curl -X POST http://localhost:8080/api/customers -H "Content-Type: application/json" -d '{"fullName":"Alice Example","email":"alice@example.com","phone":"123456789"}' -i

# check availability
curl "http://localhost:8080/api/restaurants/1/availability?date=2025-12-04&partySize=2" -i

# create reservation
curl -X POST http://localhost:8080/api/reservations -H "Content-Type: application/json" -d '{"customerId":1,"diningTableId":1,"restaurantId":1,"date":"2025-12-04","startTime":"18:00:00","partySize":2}' -i
```

## Developer notes

- DTOs: `src/main/java/com/restaurant/reservation_api/model/dto`
- Mappers: `src/main/java/com/restaurant/reservation_api/model/mapper`
- Services: `src/main/java/com/restaurant/reservation_api/service`
- Repositories: `src/main/java/com/restaurant/reservation_api/repository`

The project follows Controller → Service → Repository layering and does not expose JPA entities directly in API responses.

## If you see HTTP 500

1. Copy the `X-Request-Id` response header (or the `requestId` in the error JSON).
2. Share that ID with me and I will search the server logs for the matching stack trace and propose a focused fix.

---

Author: Jack Zhang (Student ID: 2023900904)
