# Restaurant Reservation API

## Overview
A Spring Boot 3.x (Java 21) backend for managing restaurants, tables, customers, and reservations. Provides REST endpoints for browsing restaurants, checking availability, creating/canceling reservations, and viewing customer history.

## Tech Stack
- Java 21, Spring Boot 3.x
- Spring Web, Spring Data JPA, H2
- Spring Validation, global exception handling (`@RestControllerAdvice`)

## Development Plan
1) Design data model and business rules (entities, relationships, state machine, availability/conflict detection).
2) Implement layered structure: DTOs → Controller → Service → Repository.
3) Enforce business validations: no double-booking, capacity limits, opening hours, no past bookings, valid cancellation states.
4) Add `api-tests.http` covering happy paths and error scenarios.
5) Finalize README and run local verification.

## Run Locally
```bash
mvn spring-boot:run
# Default URL: http://localhost:8080
```

## Project Structure
- `src/main/java`: Application source
- `src/main/resources`: Configuration (H2, application properties)
- `src/test/java`: Tests
- `api-tests.http`: REST Client scenarios (to be added)

## Next Steps
- Draw ER diagram and endpoint list to confirm entities/fields and state transitions.
- Define DTOs and exception types; scaffold controllers/services/repositories.
- Implement business checks, global exception handler, and REST Client tests.
