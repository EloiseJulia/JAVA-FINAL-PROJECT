# Restaurant Reservation System (Final Project) Planning Notes

> This document consolidates all requirements and penalty risks before coding begins, preventing missed items and back-and-forth.

## Project Positioning
- Spring Boot 3 + Java 21 **REST API** simulating a real-world reservation platform.
- Targets mobile/web clients; must expose reliable restaurant, customer, and reservation endpoints.

## Core Goals
1. **Restaurant management**: list restaurants, fetch details, inspect daily availability.
2. **Reservation management**: create, view, cancel bookings, and show customer history.
3. **Customer management**: register customers and fetch their profiles.
4. **Business rules**: prevent double-booking, enforce capacity, respect opening hours, block past-dated requests, guard status transitions.
5. **Validation & error handling**: Bean Validation + global exception handling, consistent JSON payloads, correct HTTP status codes.

## Key Business Rules (from `subject.md`)
- A single table cannot be booked twice for the same slot (double-booking).
- Party size must not exceed table capacity.
- Reservations are allowed only inside restaurant opening hours.
- No bookings in the past.
- Only PENDING or CONFIRMED reservations can be cancelled; status transitions must stay consistent.

## Technical & Architectural Requirements
- Spring Boot 3.x, Spring Data JPA, H2, Spring Validation, centralized exception handling.
- Strict layering: Controller (HTTP), Service (business), Repository (data).
- Use DTOs—never expose entities directly; keep fields private, honor clean-code naming/length rules.
- Custom business exceptions plus `@RestControllerAdvice` for uniform error payloads.

## Deliverables & Grading Focus (from `grade.md`)
- **README.md**: documents design and usage (this file is the planning version; extend later with endpoint usage).
- **api-tests.http**: ≥10 requests, covering happy paths and rule violations.
- **Git history**: ≥10 meaningful English commits, showing incremental progress (no “big bang”).
- **Bonus (optional)**: Service-layer unit tests (JUnit + Mockito), JWT auth, review system, Swagger or other advanced ideas.

## Requirement Coverage Snapshot (from `subject.md` / `start.md` / `hints.md` / `grade.md`)
- **API capabilities**: full CRUD for restaurants/customers/reservations, availability checks; all endpoints follow RESTful URLs, HTTP verbs, and status codes, exchanging JSON bodies.
- **Business rules**: enforce anti-double-booking, capacity, opening-hours, past-date checks, and the status machine (PENDING → CONFIRMED → COMPLETED/CANCELLED; only PENDING/CONFIRMED cancelable), plus any custom constraints.
- **Clean Code**: methods ≤25 lines (≤35 with strong justification); naming conventions respected; fields private with only required getters/setters; avoid magic numbers and duplication; keep single responsibility.
- **Layered architecture**: Controllers handle HTTP only, Services encapsulate business logic, Repositories handle data; DTOs wrap all external I/O; expose errors via custom exceptions + `@RestControllerAdvice`.
- **Validation & exceptions**: Bean Validation annotations on inputs; global handler returns precise messages with matching HTTP statuses (400/404/409/500, etc.).
- **Git workflow**: use the student-ID branch name; ≥10 English, descriptive commits with incremental delivery; never work on `main`.
- **Testing & docs**: `api-tests.http` includes ≥10 cases (success + each failure); README must list author, run steps, API table, design decisions, challenges.
- **Bonus ideas**: ≥5 meaningful JUnit + Mockito tests, JWT auth, review module, Swagger/smart availability, etc.

## Required Files & Directory Blueprint
```
java-final-project/
├── README.md                      # Requirements recap, design, run guide, endpoint docs
├── readmeen.md                    # English version of the planning README
├── api-tests.http                 # ≥10 API request samples
├── ressources/
│   ├── start.md                   # Checklist & workflow
│   ├── hints.md                   # Technical tips
│   └── grade.md                   # Grading rubric
├── subject.md                     # Official assignment description
└── reservation-api/               # Spring Boot project root (artifact name flexible)
    ├── src/main/java/com/restaurant/
    │   ├── controller/            # e.g., `RestaurantController`
    │   ├── service/               # e.g., `ReservationService`
    │   ├── repository/            # Spring Data JPA interfaces
    │   ├── dto/                   # Request/response/summaries
    │   ├── entity/                # `Restaurant`, `DiningTable`, `Reservation`, `Customer`
    │   ├── enums/                 # `ReservationStatus`, etc.
    │   └── exception/             # Custom exceptions + global handler
+    ├── src/main/resources/
    │   ├── application.yml        # H2 + Jackson settings
    │   └── data.sql (optional)    # Seed data
    └── src/test/java/...          # Bonus JUnit + Mockito tests
```

## Critical Milestones & Penalty Risks
- **Timeline**: Gitee invite opens Dec 1; deadline is Dec 7 at 23:42. Late submission, ignoring the invite, wrong branch name, missing README, or uncompilable project triggers automatic penalties.
- **Workflow**: Accept invite → clone repo → switch to student-ID branch → design → implement → test → document → push frequently. Skipping any stage risks losing points.
- **Common pitfalls**: coding on `main`, non-English commit messages, single “all-in-one” commit, missing `.gitignore`, no validation, unhandled errors, business logic in controllers, lack of DTOs.

## Initial Package/File Plan
- `controller/`: `RestaurantController`, `ReservationController`, `CustomerController`
- `service/`: matching service classes encapsulating business rules
- `repository/`: Spring Data interfaces
- `dto/`: request/response objects (create reservation, restaurant details, customer info, etc.)
- `entity/`: `Restaurant`, `DiningTable`, `Reservation`, `Customer`
- `enums/`: `ReservationStatus`
- `exception/`: custom exceptions, error responses, global handler
- `api-tests.http`, `application.yml` (H2 config), `README.md`

## Next Steps
1. Design entities and relationships (ER diagram or textual spec) with fields and constraints.
2. List RESTful endpoints (URL, HTTP method, request/response schema).
3. Define DTOs and validation annotations.
4. Implement service-layer business rules plus repository queries.
5. Build global exceptions, error codes, and unified response format.
6. Prepare `api-tests.http` with both happy paths and rule-violation cases.
7. Decide which bonus features (tests/JWT/review/Swagger) fit the schedule.

Re-check `subject.md` and `ressources/grade.md` before coding to ensure no mandatory requirement is missed.

