# Restaurant Reservation API

## Overview
A Spring Boot 3.x (Java 21) backend that manages restaurants, tables, customers, and reservations. It exposes REST endpoints for browsing restaurants, checking availability, creating/canceling reservations, and viewing customer history.

## Tech Stack
- Java 21, Spring Boot 3.3.5
- Spring Web, Spring Data JPA, H2
- Spring Validation, global exception handling (`@RestControllerAdvice`)
- Spring Security + JWT, springdoc-openapi

## Features & Endpoints
- Restaurants: create/list/detail, and availability by time window/party size.
- Reservations: create, detail, cancel (only `PENDING`/`CONFIRMED`), customer history.
- Customers: register and fetch profile.

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/auth/register` | Register customer account and return JWT |
| POST | `/api/auth/login` | Login and return JWT |
| POST | `/api/restaurants` | Create restaurant with tables/hours |
| GET | `/api/restaurants` | List restaurants |
| GET | `/api/restaurants/{id}` | Restaurant details incl. tables |
| GET | `/api/restaurants/{id}/availability?startTime=&endTime=&partySize=` | Available tables within hours, same-day |
| POST | `/api/auth/register` | Register customer account and return JWT |
| POST | `/api/auth/login` | Login and return JWT |
| POST | `/api/customers` | Register customer |
| GET | `/api/customers/{id}` | Customer profile |
| GET | `/api/customers/{id}/reservations` | Customer reservation history |
| POST | `/api/reservations` | Create reservation |
| GET | `/api/reservations/{id}` | Reservation detail |
| POST | `/api/reservations/{id}/confirm` | Confirm reservation |
| POST | `/api/reservations/{id}/complete` | Mark reservation completed |
| POST | `/api/reservations/{id}/cancel` | Cancel reservation |
| POST | `/api/reservations/{id}/reviews` | Leave a review (completed only) |
| GET | `/api/restaurants/{id}/reviews` | List restaurant reviews |

Auth: Bearer JWT required for most endpoints. Restaurant creation requires `ADMIN` (seeded admin user: `admin@example.com` / `admin123`). Swagger UI at `/swagger-ui.html`, OpenAPI JSON at `/v3/api-docs`. In Swagger, click “Authorize” and paste the **token only** (no `Bearer ` prefix); UI will add the header automatically.

## Business Rules
- Same table cannot be double-booked for overlapping times (non-cancelled reservations).
- Party size cannot exceed table capacity.
- Reservation must be in the future, start/end on the same day, and within restaurant opening hours.
- Only `PENDING` or `CONFIRMED` reservations can be cancelled; only `PENDING` can be confirmed; only `CONFIRMED` can be completed; only completed reservations can be reviewed.

## Run Locally
```bash
cd reservation-api
mvn spring-boot:run
# Default URL: http://localhost:8080
```
Quick auth flow:
1) Login admin to create restaurants:
   ```bash
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"email":"admin@example.com","password":"admin123"}'
   ```
2) Create restaurant with admin token:
   ```bash
   curl -X POST http://localhost:8080/api/restaurants \
     -H "Authorization: Bearer <ADMIN_TOKEN>" \
     -H "Content-Type: application/json" \
     -d '{ "name":"Sunset Diner","address":"123","phone":"555","openingTime":"10:00:00","closingTime":"22:00:00","tables":[{"name":"T1","capacity":4}] }'
   ```
3) Register/Login customer (`/api/auth/register` or `/api/auth/login`) and use the returned token for reservations.

## Testing
- REST flows: `api-tests.http` (happy paths + rule violations + auth).
- Build: `mvn test` (or `mvn compile` at minimum).

## Project Layout
- `reservation-api/`: Maven module containing the Spring Boot application
  - `src/main/java`: Application source (controllers, services, repositories, DTOs, entities)
  - `src/main/resources`: Configuration (H2, application properties)
  - `src/test/java`: Tests
- `docs/FEATURES_CN.md`: 中文功能说明、Swagger/命令行操作指南、Bonus 对应关系
- `docs/DEVELOPMENT_FULL.md`: Long-form developer notes (stack, skeleton, next steps)
- `ressources/`: Original instructions/grade hints (do not modify)
- `DEVELOPMENT.md`: Short pointer to the full development notes

## Bonus Coverage
- Bonus 1: Service-layer unit tests with Mockito in `src/test/java/com/restaurant/service/ReservationServiceTest.java` (success/failure paths).
- Bonus 2: JWT auth, protected endpoints, role-based ADMIN vs CUSTOMER.
- Bonus 3: Review system (1-5 rating + comment, only completed reservations, one review per reservation).
- Bonus 4: Swagger/OpenAPI documentation available at `/swagger-ui.html`.
