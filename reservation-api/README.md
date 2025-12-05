# Restaurant Reservation API

## Author

- Name: Tom
- Student ID: 2023901699

## Project Description

This project is a RESTful Restaurant Reservation API built with Spring Boot 3 and Java 21. It allows clients to manage restaurants, tables, customers, and reservations, and to check availability for specific dates and time slots. The API enforces core business rules such as avoiding double-booking, respecting restaurant opening hours, checking table capacity, and restricting reservation status transitions.

Main capabilities:
- Manage restaurants and their dining tables
- Register and view customers
- Create, view, search, and cancel reservations
- Check per-table or per-restaurant availability using fixed 2-hour time slots

## How to Run

1. Ensure you have Java 21 and Maven installed.
2. Clone the repository and switch to your student branch.
3. Navigate to the Spring Boot project folder:

```powershell
cd java-final-project\reservation-api\reservation-api
```

4. Start the application:

```powershell
mvnw spring-boot:run
```

5. The API will be available at:

- Base URL: `http://localhost:8080`
- H2 console (database viewer): `http://localhost:8080/h2-console`

To explore the API with VS Code REST Client, use the prepared requests in `reservation-api/api-tests.http`.

## API Endpoints

### Restaurants

| Method | Endpoint                                          | Description                                |
|--------|---------------------------------------------------|--------------------------------------------|
| GET    | `/api/restaurants`                                | Get all restaurants (summary)              |
| GET    | `/api/restaurants/{restaurantId}`                 | Get restaurant details with tables         |
| POST   | `/api/restaurants`                                | Create a restaurant with its tables        |
| PUT    | `/api/restaurants/{restaurantId}`                 | Update restaurant info and opening hours   |
| POST   | `/api/restaurants/{restaurantId}/tables`          | Add a new dining table to a restaurant     |
| DELETE | `/api/restaurants/{restaurantId}/tables/{tableId}`| Remove a table (if no future reservations) |
| GET    | `/api/restaurants/{restaurantId}/availability`    | Get availability for all tables on a date  |
| GET    | `/api/restaurants/{restaurantId}/tables/{tableId}/availability` | Get availability for a single table |

### Customers

| Method | Endpoint                                   | Description                           |
|--------|--------------------------------------------|---------------------------------------|
| POST   | `/api/customers`                           | Register a new customer               |
| GET    | `/api/customers/{customerId}`              | View customer profile                 |
| GET    | `/api/customers/{customerId}/reservations` | View customer's reservation history   |

> Optional query parameter `status` allows filtering reservations by status.

### Reservations

| Method | Endpoint                                   | Description                                         |
|--------|--------------------------------------------|-----------------------------------------------------|
| POST   | `/api/reservations`                        | Create a new reservation                            |
| GET    | `/api/reservations/{reservationId}`        | View reservation details                            |
| GET    | `/api/reservations`                        | Search reservations by restaurant/date/status       |
| PATCH  | `/api/reservations/{reservationId}/status` | Update reservation status (confirm / cancel / complete) |
| POST   | `/api/reservations/{reservationId}/cancel` | Cancel a reservation (shortcut for status change)   |

## Design Decisions

### Entities and Relationships

The core domain entities are:

- `Restaurant`
  - Fields: `id`, `name`, `address`, `phone`, `openingTime`, `closingTime`
  - Relationships: `1..n` `DiningTable`
  - Constraint: unique name per restaurant (business identity).

- `DiningTable`
  - Fields: `id`, `name`, `capacity`, `restaurant`
  - Relationships: `n..1` `Restaurant`, `1..n` `Reservation`
  - Constraint: unique `(restaurant_id, table_name)` to avoid duplicated table names in a restaurant.

- `Customer`
  - Fields: `id`, `firstName`, `lastName`, `email`, `phone`
  - Constraint: unique email, used as logical identity.

- `Reservation`
  - Fields: `id`, `diningTable`, `customer`, `partySize`, `reservationStart`, `reservationEnd`, `status`, `notes`, `createdAt`
  - Relationships: `n..1` `DiningTable`, `n..1` `Customer`
  - Constraint: unique `(table_id, reservation_start)` to prevent simple double-booking on exact slot start.

### Availability and Time Slots

- The service uses a fixed **2-hour time slot** policy implemented in `ReservationTimePolicy`.
- For a given date and restaurant, the system:
  - Takes `openingTime` and `closingTime`.
  - Generates consecutive `[start, start + 2h)` slots within that range.
  - For each table, marks a slot as **available** if there is **no overlapping reservation** with status `PENDING` or `CONFIRMED`.
- Availability is exposed as:
  - Per-restaurant view (`/api/restaurants/{id}/availability`): list of tables, each with its list of available slots.
  - Per-table view (`/api/restaurants/{id}/tables/{tableId}/availability`).

### Business Rules Enforcement

Business rules are handled mainly in the **Service layer** (`RestaurantService`, `ReservationService`, `CustomerService`):

1. **No double-booking**
   - `ReservationRepository.findConflicts(...)` checks for overlapping reservations on the same table, considering active statuses.
   - If any conflict exists, `ReservationService.ensureNoConflicts(...)` throws `ConflictException`.

2. **Capacity check**
   - `ReservationService.validatePartySize(...)` compares `partySize` with `DiningTable.capacity` and throws `ValidationException` if exceeded.

3. **Opening hours**
   - `ReservationTimePolicy.isWithinOperatingHours(...)` verifies that the calculated `reservationStart` and `reservationEnd` stay within `[openingTime, closingTime]` for the restaurant.
   - If not, a `ValidationException` is raised.

4. **No past reservations**
   - `ReservationService.validateReservationWindow(...)` rejects requests where `reservationStart` is before `LocalDateTime.now()`.

5. **Cancellation rules / status flow**
   - `ReservationService.validateStatusTransition(...)` defines allowed transitions:
     - `PENDING` → `CONFIRMED` or `CANCELLED`
     - `CONFIRMED` → `COMPLETED` or `CANCELLED`
     - `CANCELLED` / `COMPLETED` are final; further changes are rejected.
   - `cancelReservation` only works for `PENDING` or `CONFIRMED` reservations.

### DTO and Layering

- **Entities** under `model` are never exposed directly.
- **Request DTOs** (`dto.request`) capture and validate input:
  - `CreateRestaurantRequest`, `UpdateRestaurantRequest`, `CreateDiningTableRequest`
  - `CreateCustomerRequest`
  - `CreateReservationRequest`, `UpdateReservationStatusRequest`
- **Response DTOs** (`dto.response`) shape output:
  - `RestaurantResponse`, `RestaurantSummaryResponse`, `DiningTableResponse`
  - `CustomerResponse`
  - `ReservationResponse` (including nested customer/table/restaurant info)
  - `TimeSlotResponse`, `TableAvailabilityResponse`
- **Mappers** (`mapper` package) convert between entities and DTOs to keep controllers thin and respect separation of concerns.

### Exception Handling

- Custom business exceptions:
  - `ResourceNotFoundException` (404)
  - `ValidationException` (400)
  - `ConflictException` (409)
- `GlobalExceptionHandler` is annotated with `@RestControllerAdvice` and maps exceptions and validation errors to a consistent `ErrorResponse` structure:
  - `timestamp`, `status`, `error`, `message`, `details` (validation field messages when applicable).

## Challenges & Solutions

- **Designing a clean availability algorithm**
  - Challenge: represent time slots in a simple but robust way.
  - Solution: fixed 2-hour slots computed from restaurant opening to closing, and a generic overlap check `start < existingEnd && end > existingStart` against active reservations.

- **Enforcing multiple business rules without bloating controllers**
  - Challenge: avoid complex validation logic directly in controllers.
  - Solution: push all business logic into service classes; controllers mainly handle HTTP mapping, DTO binding, and status codes.

- **Keeping methods short and readable**
  - Challenge: some service methods (especially availability) tend to grow long.
  - Solution: extract helper methods (`computeAvailableSlots`, `isSlotFree`, `validateReservationWindow`, etc.) to respect the line limit and single-responsibility guidelines.

- **Consistent error responses**
  - Challenge: different failure modes (validation, 404, 409) must still return a unified JSON format.
  - Solution: centralize in `GlobalExceptionHandler` and use `ErrorResponse` DTO for all handled errors.

If you want, I can further customize this README with your real name or adjust sections (for example, adding a diagram link or more detailed examples of request/response payloads).