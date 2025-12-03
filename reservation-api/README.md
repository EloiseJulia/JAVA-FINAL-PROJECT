# Restaurant Reservation API

Spring Boot API for managing restaurants, customers, and reservations. Configured for Java 21 and exposes OpenAPI (Swagger).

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

## Requirements
- Java 21 (JDK 21)
- Maven 3.9+

## Build & Run
```powershell
# From the project root (reservation-api)
mvn clean package
java -jar .\target\reservation-api-0.0.1-SNAPSHOT.jar
```
Service runs at `http://localhost:8080`.

## How to Run
```powershell
# Option A: Run via Spring Boot
mvn spring-boot:run

# Option B: Package + run the jar
mvn clean package
java -jar .\target\reservation-api-0.0.1-SNAPSHOT.jar
```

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
| GET    | `/api/reservations/{id}`                  | Get reservation details        |
| POST   | `/api/reservations/{id}/confirm`          | Confirm reservation            |
| POST   | `/api/reservations/{id}/complete`         | Complete reservation           |
| POST   | `/api/reservations/{id}/cancel`           | Cancel reservation             |
| GET    | `/api/reservations/customer/{customerId}` | Customer’s reservation history |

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

## Design Decisions
- DTOs for requests/responses; entities are not exposed directly
- Explicit status flow (PENDING → CONFIRMED → COMPLETED; CANCELLED is terminal)
- Availability checked on table+date+time (2-hour slot by design)
- Unique constraints: customer email; `(restaurant_id, table_number)`
- Controllers focus on HTTP; business rules in Services; data access via Repositories

## Testing
- Run unit tests: `mvn test`
- E2E evidence: `e2e-results.json` tracks manual runs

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

## Troubleshooting (Windows)
- Port 8080 in use: stop the process and restart
- Jar locked during build: stop any running `java -jar` first
