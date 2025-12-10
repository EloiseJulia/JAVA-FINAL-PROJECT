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
- Reservation status transitions controlled (only pending→confirmed, pending/confirmed→cancelled, confirmed→completed).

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
- **Data seeding:** `data.sql` seeds a demo restaurant, tables, user, and sample reservation for quick testing.
- **DTOs and mappers:** Requests/responses decouple API from entities; bean validation on DTOs.
- **Exception handling:** Custom exceptions with a global handler returning consistent JSON errors.

## Challenges & Solutions
- **Schema vs data initialization race:** Enabled `spring.jpa.defer-datasource-initialization=true` so `data.sql` runs after schema creation.
- **H2 insert quoting issues:** Fixed `data.sql` string quoting to avoid syntax errors.
- **Port conflicts:** Configured `server.port=8090` to avoid clashes; document override option via `--server.port`.
- **Demo data collisions:** Removed hard-coded IDs in seeds to let identity columns generate, preventing PK conflicts.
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

## Phase 7: Cloud Deployment (参考方案)

- 后端：将后端 Docker 镜像推送到镜像仓库（GHCR/Docker Hub），在 Railway/Render 部署容器，环境变量需包含 `SPRING_PROFILES_ACTIVE=postgres`、`DB_URL/DB_USERNAME/DB_PASSWORD`、`SECURITY_JWT_SECRET`、`SERVER_PORT=8090`。
- 数据库：使用托管 Postgres（Railway/Render 提供），把连接串填入后端环境变量。
- 前端：在 Vercel/Netlify 部署静态站点，构建命令 `npm run build`，输出目录 `dist`，设置环境变量 `VITE_API_BASE` 指向已部署后端地址。
- 域名：前端可绑定自定义域；后端若暴露公网注意 CORS 允许域设置。

## Phase 8: Documentation 进一步完善

- 在 README 补充：部署环境变量清单、前端/后端访问地址、常见故障排查（CORS/数据库连通/时区）。
- 若有 CI/CD（GitHub Actions），记录触发条件与所需密钥（如 REGISTRY_TOKEN）。

## Phase 9: WeChat 小程序愿景（文档）

- 说明同一 REST API 可服务小程序；需新增微信登录 token 交换、支付（若需要）对接。
- 前端技术栈：WXML/WXSS/JS；开发工具：微信开发者工具；认证：微信登录换取后端 JWT。

## Phase 10: 可适配性

- 简述如何用其他栈重建（如 Node/Nest、ASP.NET Core），保持相同 REST 契约与数据库模式。
- 提到可选的数据库切换（MySQL/SQLite）和差异注意点（方言、时间类型、索引）。
