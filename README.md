# Restaurant Reservation API

## Author
- Name: Rayne Gao
- Student ID: 2023903116

## Project Description
A Spring Boot REST API for managing restaurants, tables, customers, reservations, and reviews. Supports JWT-based authentication, availability checking, and business-rule enforcement (capacity, no double-booking, opening hours, no past reservations, proper status transitions).

## Prerequisites
- Java 21
- Maven 3.9+ (or use the included `mvnw`/`mvnw.cmd`)

## How to Run
1) Clone and checkout your student-ID branch.
2) Start the app (choose one):
   - Spring Boot Dashboard (VS Code/IDE) app `reservation-0.0.1-SNAPSHOT` on port `8090`
   - Maven: `cd reservation && mvn -DskipTests spring-boot:run`
   - Jar: `cd reservation && java -jar target/reservation-0.0.1-SNAPSHOT.jar --server.port=8090`
3) API base: `http://localhost:8090`
4) H2 console: `http://localhost:8090/h2-console` (JDBC URL `jdbc:h2:mem:restaurantdb`, user `sa`, password empty)
5) JWT secret: set `SECURITY_JWT_SECRET` to a Base64-encoded 256-bit key (a safe dev default is in `application.properties`; override in production).

## How to Test
- Automated tests: `cd reservation && mvn test`
- HTTP flow (REST Client/Postman) via `reservation/api-tests.http`. Typical order:
  1) Register (409 ok if exists)
  2) Login (captures token)
  3) Create customer
  4) List restaurants & availability
  5) Create reservation
  6) Cancel or review
- Auto-write token into `api-tests.http`: `.\scripts\save-token.ps1 -Username apiuser1 -Password Password123! -BaseUrl http://localhost:8090 -HttpFile api-tests.http`
- If you prefer manual flow: call login, copy the `token` from the response, and paste it into `@token = ...` in `api-tests.http`.
- Auto-write token into `api-tests.http`:
  ```powershell
  cd reservation
  .\scripts\save-token.ps1 -Username apiuser1 -Password Password123! -BaseUrl http://localhost:8090 -HttpFile api-tests.http
  ```
- Sample test results: `reservation/api-test-results.json`.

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

## Business Rules (enforced)
- No double-booking per table/time/status (pending/confirmed).
- Party size cannot exceed table capacity.
- Booking must be within restaurant opening hours.
- Cannot book in the past.
- Reservation status transitions controlled (only pending->confirmed, pending/confirmed->cancelled, confirmed->completed).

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
| Method | Endpoint                                 | Description                                                 |
| ------ | ---------------------------------------- | ----------------------------------------------------------- |
| POST   | /api/reservations                        | Create reservation                                          |
| GET    | /api/reservations                        | List reservations (optional filters: customerId/status/date)|
| GET    | /api/reservations/{id}                   | Get reservation                                             |
| POST   | /api/reservations/{id}/cancel            | Cancel reservation                                          |
| POST   | /api/reservations/{id}/confirm           | Confirm reservation                                         |
| POST   | /api/reservations/{id}/complete          | Mark reservation as completed                               |

### Customers
| Method | Endpoint                     | Description                  |
| ------ | ---------------------------- | ---------------------------- |
| POST   | /api/customers               | Create customer              |
| GET    | /api/customers/{id}          | Get customer detail          |
| GET    | /api/customers/{id}/reservations | List customer reservations |

### Reviews
| Method | Endpoint                                      | Description                                         |
| ------ | --------------------------------------------- | --------------------------------------------------- |
| POST   | /api/reviews?customerId={cid}                 | Create review (only completed bookings)             |
| GET    | /api/reviews                                  | List reviews (filters: restaurantId/customerId/reservationId) |
| GET    | /api/reviews/restaurant/{id}                  | List reviews by restaurant                          |
| GET    | /api/reviews/customer/{id}                    | List reviews by customer                            |

## Sample Usage (HTTP Client)
See `api-tests.http` for ready-to-run requests. Typical flow:
1) Register -> 2) Login to get token -> 3) Create customer -> 4) List restaurant & availability -> 5) Create reservation -> 6) Cancel or review.

## Authentication & Roles
- Register/Login returns a JWT token; pass it as `Authorization: Bearer <token>`.
- `/api/auth/**` is public; most other endpoints require authentication.
- Role-based access: only `ADMIN` can create restaurants.

## Design Decisions
- **Layered architecture:** Controllers handle HTTP, Services enforce business rules, Repositories handle persistence.
- **Business rules:** Capacity validation, no double-booking (per table/time/status), opening hours check, no past reservations, controlled status transitions.
- **JWT security:** `/api/auth/**` and `/h2-console/**` are public; others require Bearer token.
- **Data seeding:** Flyway migrations (`V1__init_schema.sql`, `V2__seed_data.sql`) create schema and seed demo restaurant/tables/users/reservations.
- **DTOs and mappers:** Requests/responses decouple API from entities; bean validation on DTOs.
- **Exception handling:** Custom exceptions with a global handler returning consistent JSON errors.

## Challenges & Solutions
- **Schema ownership:** Flyway owns schema and seed data; `spring.jpa.hibernate.ddl-auto=validate` prevents accidental schema drift.
- **Postgres vs H2:** `application-dev` uses in-memory H2 (PostgreSQL mode), `application-postgres` targets real Postgres with `flyway.baseline-on-migrate=true` for existing dbs.
- **Port conflicts:** Configured `server.port=8090` to avoid clashes; document override option via `--server.port`.
- **Demo data collisions:** Let identity columns generate IDs in seeds, preventing PK conflicts.
- **JWT key robustness:** Added validation for Base64/256-bit secret and documented override via `SECURITY_JWT_SECRET`.

## Unit & API Tests
- JUnit 5 + Mockito service/controller tests under `src/test/java/com/restaurant/reservation`.
- Manual/REST-client flows captured in `reservation/api-tests.http`; auto-token script `scripts/save-token.ps1`.

## Phase 5: Analytics (Metabase) Quick Start

Spin up Metabase + Postgres (for analytics/dev) via Docker:

```bash
cd reservation
docker compose -f docker-compose.metabase.yml up -d
```

Defaults (override via env vars):
- App DB: `postgres://postgres:postgres@localhost:5432/restaurantdb`
- Metabase UI: http://localhost:3000

After Metabase starts:
1) Open the UI, create the admin user.
2) Add a database source pointing to the app DB above.
3) Build simple dashboards: reservations per day, reservations by restaurant/status, reviews by restaurant.

## Phase 6: Dockerized Stack (Backend + Frontend + Postgres)

Prepare env (optional):
```
cp .env.docker.example .env.docker  # adjust as needed
```

Build & run:
```
cd reservation
docker compose up -d --build
```

Services:
- Backend API: http://localhost:8090 (profile `postgres`, talks to containerized Postgres)
- Frontend (nginx): http://localhost:4173
- Postgres: localhost:5432 (db/user/pass from env, defaults in .env.docker.example)

Metabase (analytics) remains in `docker-compose.metabase.yml` and can be started separately if needed.

## Phase 7: Cloud Deployment (reference)

- Backend: push the backend Docker image to GHCR/Docker Hub and deploy to Railway/Render. Env vars: `SPRING_PROFILES_ACTIVE=postgres`, `DB_URL/DB_USERNAME/DB_PASSWORD`, `SECURITY_JWT_SECRET`, `SERVER_PORT=8090`, `SECURITY_CORS_ALLOWED_ORIGINS`.
- Database: use managed Postgres (Railway/Render); paste the connection string into the backend env vars.
- Frontend: deploy static build to Vercel/Netlify; build command `npm run build`, output `dist`; set `VITE_API_BASE` to the deployed backend URL.
- Domain: bind a custom domain for the frontend; if the backend is public, add that domain to CORS.
- Helpers:
  - Local build/push: `cd reservation && ./scripts/build-and-push-backend.ps1 -Image yourname/reservation-backend:latest -Push`.
  - GitHub Actions manual deploy: `.github/workflows/deploy.yml` (`workflow_dispatch`) builds/pushes the Docker image with `REGISTRY_USERNAME/REGISTRY_TOKEN` secrets; optional Netlify deploy with `NETLIFY_AUTH_TOKEN/NETLIFY_SITE_ID` and `frontend_api_base`.
  - Render: `reservation/render.yaml` preset for Docker web service; still need to set DB/JWT/CORS envs in dashboard.
  - Netlify: `reservation/netlify.toml` preconfigures build (`base=frontend`, publish `dist`); set `VITE_API_BASE` to backend URL in Netlify env.

## Phase 8: Documentation polish

- Env vars checklist:
  - `SPRING_PROFILES_ACTIVE=postgres` (cloud) or `dev` (local H2)
  - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (Postgres)
  - `SECURITY_JWT_SECRET` (Base64 256-bit), `SECURITY_JWT_EXP_MINUTES`
  - `SECURITY_CORS_ALLOWED_ORIGINS` (comma-separated domains)
  - `SERVER_PORT` (default 8090), `TZ` if host timezone differs
  - Frontend: `VITE_API_BASE` pointing to backend URL
- Service URLs (docker compose defaults): backend `http://localhost:8090`, frontend `http://localhost:4173`, Metabase `http://localhost:3000`.
- Troubleshooting:
  - CORS 403: add your frontend domain to `security.cors.allowed-origins`.
  - DB connect errors: verify host/port/user/pass match Postgres service; check Flyway table `flyway_schema_history` exists.
  - Timezone offsets: set `TZ` for containers and ensure DB uses UTC or consistent zone.
  - JWT invalid: ensure `SECURITY_JWT_SECRET` is Base64-encoded 32-byte key.
- CI/CD: if using GitHub Actions to push images, add secrets like `REGISTRY_USERNAME`, `REGISTRY_TOKEN`; consider a second workflow to build+push Docker images on tag.

## Phase 9: WeChat mini-program (docs only)

- API reuse: mini-program calls the same REST endpoints; add an auth endpoint to exchange WeChat login code for backend JWT.
- Additions (future): WeChat OAuth verification, optional payment callbacks if enabling paid reservations.
- Frontend stack: WXML/WXSS/JS with WeChat DevTools; keep API contract unchanged to avoid backend changes.

## Phase 10: Portability

- Backend swap: can be rebuilt with Node/NestJS or ASP.NET Core while keeping the same REST paths/payloads and DB schema.
- DB swap: MySQL/SQLite workable; adjust JDBC URL, dialect, indexes, and Flyway scripts for dialect differences.
- Frontend swap: React app can be replicated in Vue/Svelte while hitting the same API and `VITE_API_BASE` equivalent.
