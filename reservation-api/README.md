# Restaurant Reservation API

## Author

- Name: Liu Yunfei
- Student ID: 2023905324

## Project Description

Restaurant Reservation API implemented with Spring Boot. Provides endpoints to manage restaurants, tables, customers and reservations. Core business rules are enforced (no double-booking, capacity checks, cancellation rules, no past bookings).

## Project Structure

```
reservation-api/
├── src/
│   ├── main/
│   │   ├── java/com/restaurant/reservation_api/
│   │   │   ├── ReservationApiApplication.java         # Main Spring Boot entry point
│   │   │   ├── controller/                             # HTTP request handling
│   │   │   │   ├── AuthController.java                 # JWT register/login endpoints
│   │   │   │   ├── CustomerController.java             # Customer CRUD
│   │   │   │   ├── ReservationController.java          # Reservation management (protected)
│   │   │   │   └── RestaurantController.java           # Restaurant management & availability
│   │   │   ├── service/                                # Business logic layer
│   │   │   │   ├── AuthService.java                    # User registration & login
│   │   │   │   ├── AvailabilityService.java            # Table availability checking
│   │   │   │   ├── CustomerService.java                # Customer operations
│   │   │   │   ├── JwtProvider.java                    # JWT token generation/validation
│   │   │   │   ├── ReservationService.java             # Reservation business rules
│   │   │   │   └── RestaurantService.java              # Restaurant operations
│   │   │   ├── repository/                             # Data access layer (Spring Data JPA)
│   │   │   │   ├── CustomerRepository.java
│   │   │   │   ├── ReservationRepository.java
│   │   │   │   ├── RestaurantOpeningHoursRepository.java
│   │   │   │   ├── RestaurantRepository.java
│   │   │   │   ├── RestaurantTableRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   ├── model/                                  # JPA entities
│   │   │   │   ├── Customer.java
│   │   │   │   ├── Reservation.java
│   │   │   │   ├── Restaurant.java
│   │   │   │   ├── RestaurantOpeningHours.java
│   │   │   │   ├── RestaurantTable.java
│   │   │   │   ├── TimeSlot.java
│   │   │   │   └── User.java                           # JWT user (for authentication)
│   │   │   ├── dto/                                    # Data Transfer Objects
│   │   │   │   ├── request/                            # Inbound DTOs
│   │   │   │   │   ├── AvailabilityCheckRequest.java
│   │   │   │   │   ├── CreateCustomerRequest.java
│   │   │   │   │   ├── CreateReservationRequest.java
│   │   │   │   │   ├── CreateRestaurantRequest.java
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   ├── RegisterRequest.java
│   │   │   │   │   ├── UpdateCustomerRequest.java
│   │   │   │   │   └── UpdateReservationRequest.java
│   │   │   │   └── response/                           # Outbound DTOs
│   │   │   │       ├── AvailabilityResponse.java
│   │   │   │       ├── AuthResponse.java
│   │   │   │       ├── CustomerResponse.java
│   │   │   │       ├── ReservationResponse.java
│   │   │   │       ├── RestaurantResponse.java
│   │   │   │       ├── RestaurantTableResponse.java
│   │   │   │       ├── TimeSlotResponse.java
│   │   │   │       └── TokenResponse.java
│   │   │   ├── exception/                              # Custom exceptions & global handler
│   │   │   │   ├── BusinessRuleException.java          # Business rule violations (400)
│   │   │   │   ├── GlobalExceptionHandler.java         # @RestControllerAdvice
│   │   │   │   ├── ReservationConflictException.java   # Conflicts (409)
│   │   │   │   ├── ResourceNotFoundException.java      # Not found (404)
│   │   │   │   └── ValidationException.java            # Validation errors (400)
│   │   │   ├── filter/                                 # HTTP filters
│   │   │   │   └── JwtFilter.java                      # JWT token extraction & validation
│   │   │   └── constants/
│   │   │       └── ReservationConstants.java           # Application constants
│   │   └── resources/
│   │       ├── application.properties                  # Spring Boot configuration
│   │       └── data.sql                                # H2 initialization (optional)
│   └── test/
│       └── java/com/restaurant/reservation_api/
│           ├── ReservationApiApplicationTests.java     # Spring context test
│           └── service/                                # Service layer unit tests
│               ├── AvailabilityServiceTest.java
│               ├── CustomerServiceTest.java
│               ├── ReservationServiceTest.java
│               └── RestaurantServiceTest.java
├── test-scripts/
│   └── jwt-flow.sh                                     # Automated end-to-end JWT test script
├── api-tests.http                                      # REST Client test file (VSCode)
├── openapi.yaml                                        # OpenAPI 3.0 specification
├── pom.xml                                             # Maven configuration & dependencies
└── README.md                                           # This file
```

### Key Components

- **Controllers**: RESTful endpoints, HTTP handling only
- **Services**: All business logic (availability checks, validation, JWT, etc.)
- **Repositories**: Spring Data JPA for data access
- **Models**: JPA entities with validation and constraints
- **DTOs**: Separate request/response objects (entities never exposed directly)
- **Exception Handling**: Custom exceptions caught by GlobalExceptionHandler
- **JwtFilter**: OncePerRequestFilter registered for `/api/reservations/*` to enforce authentication
- **Tests**: Unit tests with Mockito + integration test

## How to Run

1. Clone the repository
2. Navigate to project folder
3. Build and run (from `reservation-api`):

```bash
cd reservation-api
./mvnw spring-boot:run
```

API available at: `http://localhost:8080`

### Port Conflict Resolution

If port 8080 is already in use, you can resolve it with:

**macOS/Linux:**
```bash
lsof -ti:8080 | xargs kill -9
```

**Windows (PowerShell):**
```powershell
Stop-Process -Id (Get-NetTCPConnection -LocalPort 8080).OwningProcess -Force
```

Then restart the application.

## How to Run Tests

Run all unit tests:

```bash
cd reservation-api
./mvnw test
```

Test coverage includes:
- **AvailabilityServiceTest**: Table availability and conflict detection
- **CustomerServiceTest**: Customer CRUD operations and error handling
- **ReservationServiceTest**: Reservation creation, cancellation, and validation errors
- **RestaurantServiceTest**: Restaurant operations and search functionality

All tests use JUnit 5 with Mockito for mocking dependencies.

## Entity Design

### Customer

| Field | Type | Constraints | DB | Description |
|---|---:|---|---|---|
| id | Long | — | `@Id`, `@GeneratedValue` | Primary identifier |
| name | String | `@NotBlank`, `@Size(2,100)` | `nullable=false` | Customer full name |
| email | String | `@NotBlank`, `@Email` | `nullable=false, unique` | Unique email address |
| phoneNumber | String | `@NotBlank`, `phone pattern` | `nullable=false` | International phone number |
| reservations | List<Reservation> | — | `@OneToMany(mappedBy="customer")` | Customer reservations |
| createdAt | LocalDateTime | — | `nullable=false, updatable=false` | Creation timestamp |
| updatedAt | LocalDateTime | — | `nullable=false` | Last update timestamp |

Associations: One-to-many Customer → Reservation.

---

### Restaurant

| Field | Type | Constraints | DB | Description |
|---|---:|---|---|---|
| id | Long | — | `@Id`, `@GeneratedValue` | Primary identifier |
| name | String | `@NotBlank`, `@Size(2,100)` | `nullable=false` | Restaurant name |
| address | String | `@NotBlank`, `@Size(max=200)` | `nullable=false` | Postal address |
| phoneNumber | String | `@NotBlank` | `nullable=false` | Contact phone |
| description | String | `@NotBlank`, `@Size(max=500)` | `nullable=false` | Short description |
| tables | List<RestaurantTable> | — | `@OneToMany(mappedBy="restaurant")` | Tables in this restaurant |
| openingHours | List<RestaurantOpeningHours> | — | `@OneToMany(mappedBy="restaurant")` | Operating hours configuration |
| reservations | List<Reservation> | — | `@OneToMany(mappedBy="restaurant")` | Reservations for this restaurant |
| createdAt | LocalDateTime | — | `nullable=false, updatable=false` | Creation timestamp |
| updatedAt | LocalDateTime | — | `nullable=false` | Last update timestamp |

Associations: One-to-many Restaurant → RestaurantTable, RestaurantOpeningHours, Reservation.

---

### RestaurantTable

| Field | Type | Constraints | DB | Description |
|---|---:|---|---|---|
| id | Long | — | `@Id`, `@GeneratedValue` | Primary identifier |
| tableNumber | String | `@NotBlank` | `nullable=false` | Table label (e.g. "T1") |
| capacity | Integer | `@Min(1)` | `nullable=false` | Seating capacity |
| restaurant | Restaurant | — | `@ManyToOne`, `@JoinColumn(nullable=false)` | Owning restaurant |
| reservations | List<Reservation> | — | `@ManyToMany(mappedBy="tables")` | Reservations that use this table |
| createdAt / updatedAt | LocalDateTime | — | timestamps | Timestamps |

Associations: Many-to-one RestaurantTable → Restaurant; Many-to-many RestaurantTable ↔ Reservation.

---

### Reservation

| Field | Type | Constraints | DB | Description |
|---|---:|---|---|---|
| id | Long | — | `@Id`, `@GeneratedValue` | Primary identifier |
| reservationNumber | String | — | `unique, nullable=false` | Human-friendly reservation code |
| startTime / endTime | LocalDateTime | `@NotNull`, future checks in DTO/service | `nullable=false` | Reservation time window |
| numberOfGuests | Integer | `@Min(1)` | `nullable=false` | Party size |
| status | enum | — | `@Enumerated(EnumType.STRING)` | Reservation status (PENDING, CONFIRMED, CANCELLED, COMPLETED, NO_SHOW) |
| specialRequests | String | `@Size(max=500)` | — | Optional notes |
| customer | Customer | `@ManyToOne` | `@JoinColumn(nullable=false)` | Booking customer |
| restaurant | Restaurant | `@ManyToOne` | `@JoinColumn(nullable=false)` | Target restaurant |
| tables | List<RestaurantTable> | `@ManyToMany` | `@JoinTable` | Tables assigned to the booking |
| createdAt / updatedAt | LocalDateTime | — | timestamps | Timestamps |

Status transitions: PENDING → CONFIRMED → COMPLETED / NO_SHOW; PENDING / CONFIRMED can be CANCELLED.

---

### RestaurantOpeningHours

| Field | Type | Constraints | DB | Description |
|---|---:|---|---|---|
| id | Long | — | `@Id`, `@GeneratedValue` | Primary identifier |
| dayOfWeek | DayOfWeek | `@NotNull` | `nullable=false` | Weekday enum |
| openTime / closeTime | LocalTime | `@NotNull` | `nullable=false` | Opening and closing times |
| isHoliday / holidayName | Boolean / String | — | — | Optional holiday flag/name |
| restaurant | Restaurant | — | `@ManyToOne` | Owning restaurant |

Helper methods: `isWithinOpeningHours(startTime, endTime)` to check if a time window is inside operating hours.

---

### TimeSlot (non-entity)

Represents a start/end pair used by availability queries. Contains availability metadata such as `available`, `availableTables`, and `totalCapacity`.

---

### ReservationConstants

Common constants used across the application:

- `MIN_RESERVATION_DURATION_MINUTES` = 60
- `MAX_RESERVATION_DURATION_MINUTES` = 240
- `MAX_ADVANCE_BOOKING_DAYS` = 90
- `DEFAULT_OPEN_HOUR` = 11
- `DEFAULT_CLOSE_HOUR` = 22
- `RESERVATION_PREFIX` = "RES"
- `MAX_CONTINUOUS_BOOKING_MINUTES` = 180
- `MIN_ADVANCE_BOOKING_MINUTES` = 60
- `MIN_CANCELLATION_HOURS` = 2


## API Endpoints (summary table)

The table below summarizes main API endpoints, expected request/response payloads, and whether authentication is required.

| Area | Method | Path | Request | Response | Auth |
|---|---|---|---|---|---|
| **Restaurants** |
| List all | GET | `/api/restaurants` | — | List of `RestaurantResponse` | No |
| Get by ID | GET | `/api/restaurants/{id}` | — | `RestaurantResponse` (includes `tables`, `openingHours`) | No |
| Search | GET | `/api/restaurants/search?name=` | — | List of `RestaurantResponse` | No |
| Create | POST | `/api/restaurants` | `CreateRestaurantRequest` | `RestaurantResponse` | No |
| Delete | DELETE | `/api/restaurants/{id}` | — | 204 No Content | No |
| **Tables** |
| List tables | GET | `/api/restaurants/{id}/tables` | — | List of `TableInfo` | No |
| Add table | POST | `/api/restaurants/{id}/tables` | `CreateTableRequest` | `TableInfo` | No |
| **Opening Hours** |
| List hours | GET | `/api/restaurants/{id}/opening-hours` | — | List of `OpeningHoursInfo` | No |
| Add hours | POST | `/api/restaurants/{id}/opening-hours` | `OpeningHoursRequest` | `OpeningHoursInfo` | No |
| **Availability** |
| Check availability | GET | `/api/restaurants/{id}/availability?date=` | Optional: `numberOfGuests`, `durationMinutes` | `AvailabilityResponse` | No |
| **Customers** |
| Create | POST | `/api/customers` | `CreateCustomerRequest` | `CustomerResponse` | No |
| Get by ID | GET | `/api/customers/{id}` | — | `CustomerResponse` | No |
| Get by email | GET | `/api/customers/email/{email}` | — | `CustomerResponse` | No |
| Search | GET | `/api/customers/search?name=` | — | List of `CustomerResponse` | No |
| Update | PUT | `/api/customers/{id}` | `UpdateCustomerRequest` | `CustomerResponse` | No |
| Delete | DELETE | `/api/customers/{id}` | — | 204 No Content | No |
| **Reservations** |
| Create | POST | `/api/reservations` | `CreateReservationRequest` | `ReservationResponse` | **Yes (JWT)** |
| By customer | GET | `/api/reservations/customer/{customerId}` | — | List of `ReservationResponse` | No |
| By restaurant | GET | `/api/reservations/restaurant/{restaurantId}` | — | List of `ReservationResponse` | No |
| Cancel | PUT | `/api/reservations/{id}/cancel` | — | `ReservationResponse` (cancelled) | No |
| **Authentication** |
| Register | POST | `/api/auth/register` | `RegisterRequest` (`email`, `password`) | `AuthResponse` (user + `token.accessToken`) | No |
| Login | POST | `/api/auth/login` | `LoginRequest` (`email`, `password`) | `AuthResponse` (user + `token.accessToken`) | No |

### API Request/Response Examples

Detailed request/response examples are available in `reservation-api/api-tests.http` (REST Client format).

### How to test JWT-protected endpoints (preferred: automated script)

Preferred method: use the provided automation script which performs register → login → create customer → create restaurant → add table → create reservation (using the JWT token for the protected endpoint). This gives a reproducible flow for grading and local verification.

1. Start the application (from `reservation-api`):

```bash
./mvnw spring-boot:run
# OR build and run the jar
./mvnw clean package -DskipTests
java -jar target/reservation-api-0.0.1-SNAPSHOT.jar
```

2. Run the automated JWT flow script (ensure app is running, create another terminal better):

```bash
cd reservation-api
bash test-scripts/jwt-flow.sh
```

The script performs registration and login, captures the returned JWT, and uses it to call the protected `POST /api/reservations` endpoint. It prints HTTP responses to the console — look for a `ReservationResponse` with a `reservationNumber` and `status: PENDING`.


Notes:
- The controller maps the authenticated JWT email to a `Customer` (customer.email == token subject). Create a `Customer` with the same email before creating a reservation if not using the script.
- Tokens include a `role` claim; fine-grained role enforcement is not fully implemented.

## Challenges & Solutions

- **Challenge: Lightweight JWT without Spring Security**
	- Solution: Implemented a focused `JwtProvider` using JJWT and a `JwtFilter` (OncePerRequestFilter) registered via `FilterRegistrationBean` for reservation endpoints. This avoids pulling in full Spring Security while achieving bearer-token protection.

- **Challenge: Token parsing/signing API changes (JJWT versions)**
	- Solution: Chose a stable JJWT composition and added explicit parsing/validation with clear error handling; secrets are configured in `application.properties` so tokens remain valid across runs when secret unchanged.

- **Challenge: Mapping authenticated principal to domain Customer**
	- Solution: Reservation creation reads `userEmail` set by `JwtFilter` and resolves a `Customer` by email; this avoids letting callers create reservations on behalf of other emails.

- **Challenge: Reproducible tests for grading**
	- Solution: Added `test-scripts/jwt-flow.sh` to automate the full happy-path and an `api-tests.http` REST Client file for interactive debugging. `.vscode/rest-client.env.json.example` is provided to avoid committing secrets.


## Troubleshooting

- Application will not start / port 8080 in use:
	- Check running Java processes: `ps aux | grep reservation-api`.
	- Kill previous process, or change port via `application.properties`.
	- Check logs: `tail -n 200 reservation-api/target/app.log` (we write logs to `target/app.log` when running jar with `nohup`).

- `Email already exists` (409) when registering or creating customer:
	- This means the email is already in DB (H2 memory persists only for the process). Use a different email or restart the app to clear in-memory DB.

- 401 Unauthorized when calling protected endpoint:
	- Ensure `Authorization` header is present and starts with `Bearer ` followed by full token.
	- Verify token is not expired and that `jwt.secret` matches (configured in `application.properties`).

- Token validation failures or `Invalid signature`:
	- Make sure `application.properties` `jwt.secret` is consistent across runs. If you changed the secret, previous tokens become invalid.

- Date/time format / parsing issues:
	- Use `yyyy-MM-dd HH:mm:ss` for `LocalDateTime` strings in requests (REST Client examples use this format).

- Running tests / build failures:
	- Run `./mvnw clean package -DskipTests` to build. For test failures, run `./mvnw test` and inspect failing tests under `target/surefire-reports`.


## Design Decisions

- Layered architecture: Controller → Service → Repository, using DTOs for inbound/outbound payloads.
- Availability checking: `AvailabilityService` filters out tables with overlapping *active* reservations and uses a greedy table-selection algorithm to satisfy party size.
- Reservation status flow: `PENDING` → `CONFIRMED` → `COMPLETED` / `NO_SHOW`; `PENDING` / `CONFIRMED` can be `CANCELLED`. Business rules are implemented in `Reservation` model and enforced by services.
