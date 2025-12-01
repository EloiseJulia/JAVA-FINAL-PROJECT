# Phase 1 – System Design Foundations (Data Model & API Plan)

> This document answers the core design questions from `subject.md`, `hints.md`, and `grade.md` before coding. It is the reference for later implementation and for checking rubric coverage (including bonus features).

---

## 1. Entities & Relationships

### 1.1 Core Entities

#### 1.1.1 `Restaurant`
- **Fields (examples)**  
  - `id : Long` – primary key  
  - `name : String` – required, unique per city  
  - `address : String` – required  
  - `phone : String` – required, basic pattern validation  
  - `city : String` – required (for filtering)  
  - `openingTime : LocalTime` – required  
  - `closingTime : LocalTime` – required  
  - `tables : List<DiningTable>` – `@OneToMany(mappedBy="restaurant")`
  - `averageRating : Double` – derived from reviews (bonus Review system)
- **Constraints**  
  - `openingTime` < `closingTime`  
  - At least one table for a restaurant to be “bookable”.

#### 1.1.2 `DiningTable`
- **Fields**  
  - `id : Long` – primary key  
  - `tableNumber : String` – required, unique within a restaurant  
  - `capacity : int` – required, `capacity >= 1`  
  - `restaurant : Restaurant` – `@ManyToOne` (owning side has `restaurant_id` FK)  
  - `reservations : List<Reservation>` – optional bidirectional mapping
- **Cardinality**  
  - `Restaurant 1 ─── * DiningTable`

#### 1.1.3 `Customer`
- **Fields**  
  - `id : Long` – primary key  
  - `fullName : String` – required  
  - `email : String` – required, unique, `@Email`  
  - `phone : String` – optional but validated when present  
  - `reservations : List<Reservation>` – history of bookings  
  - *(Bonus JWT)*: may be linked to `UserAccount` (see 1.2.1)
- **Cardinality**  
  - `Customer 1 ─── * Reservation`

#### 1.1.4 `Reservation`
- **Fields**  
  - `id : Long` – primary key  
  - `restaurant : Restaurant` – redundancy for querying, `@ManyToOne`  
  - `table : DiningTable` – required, `@ManyToOne`  
  - `customer : Customer` – required, `@ManyToOne`  
  - `reservationDate : LocalDate` – required  
  - `startTime : LocalTime` – required  
  - `durationMinutes : int` – usually 120, but configurable constant  
  - `guestCount : int` – required, `>= 1`  
  - `status : ReservationStatus` – `PENDING`, `CONFIRMED`, `CANCELLED`, `COMPLETED`  
  - `createdAt : LocalDateTime` – audit  
  - `updatedAt : LocalDateTime` – audit
- **Key Business Constraints**  
  - `reservationDate` + `startTime` must be **in the future** at creation.  
  - `guestCount <= table.capacity`.  
  - Time window within restaurant opening hours (see 2.2).  
  - No conflicting reservation on the same table (see 2.3).

### 1.2 Bonus Entities

#### 1.2.1 `UserAccount` (for JWT Authentication)
- **Fields**  
  - `id : Long`  
  - `username : String` – unique, required  
  - `passwordHash : String` – required  
  - `role : UserRole` – `ADMIN`, `USER`  
  - `customer : Customer` – optional `@OneToOne` (link business profile)

#### 1.2.2 `Review`
- **Fields**  
  - `id : Long` – primary key  
  - `restaurant : Restaurant` – `@ManyToOne`  
  - `reservation : Reservation` – `@OneToOne` (only completed reservations can review)  
  - `rating : int` – 1–5  
  - `comment : String` – optional, max length limit  
  - `createdAt : LocalDateTime`
- **Business Rules**  
  - Only reservations with `status = COMPLETED` can create a review.  
  - One reservation → at most one review.  
  - `averageRating` on `Restaurant` computed from all reviews.

---

## 2. Reservation Status & Time/Availability Design

### 2.1 Status Flow (`ReservationStatus`)
- **States**  
  - `PENDING` – just created, not confirmed (optional, depending on flow)  
  - `CONFIRMED` – approved booking  
  - `CANCELLED` – cancelled by customer/restaurant  
  - `COMPLETED` – reservation occurred successfully
- **Allowed Transitions**  
  - `PENDING → CONFIRMED`  
  - `PENDING → CANCELLED`  
  - `CONFIRMED → CANCELLED`  
  - `CONFIRMED → COMPLETED`
- **Forbidden Transitions (examples)**  
  - From `CANCELLED` or `COMPLETED` back to any active state.  
  - Cancel when already `COMPLETED`.
- **Cancellation Rule**  
  - Only `PENDING` or `CONFIRMED` can be cancelled (per subject).

### 2.2 Time Representation
- **At entity level**  
  - `reservationDate : LocalDate`  
  - `startTime : LocalTime`  
  - `durationMinutes : int` (typical default: 120; defined via constant to avoid magic numbers).
- **Conflict Interval**  
  - Effective interval: `[startTime, startTime + duration)`  
  - Conflict when **same table**, **same date**, and **overlapping intervals**.

### 2.3 Availability Checking Strategy
- For a given `restaurantId`, `date`, and `partySize`:
  1. Load restaurant + tables.
  2. Filter tables with `capacity >= partySize`.
  3. Query existing reservations on that date for those tables.
  4. For each potential slot (e.g., every 30 or 60 minutes within opening time):  
     - Check if any reservation overlaps this slot for each table.  
     - If at least one table is free, slot is “available”.
- Optimization and exact slot step (30/60 mins) can be defined in service-level constants.

---

## 3. REST API Design (Endpoints)

Base path: `/api`

### 3.1 Restaurant API
- `GET /api/restaurants`  
  - List restaurants (optional filters: `city`, `name`).
- `GET /api/restaurants/{id}`  
  - Get restaurant details including tables (DTO, not entities).
- `GET /api/restaurants/{id}/tables`  
  - List tables of a restaurant.
- `GET /api/restaurants/{id}/availability`  
  - Query availability for a given `date` (and optionally `partySize`, `fromTime`, `toTime`).  
  - Returns list of available slots or tables per slot.

### 3.2 Customer API
- `POST /api/customers`  
  - Register a new customer.
- `GET /api/customers/{id}`  
  - View customer profile.
- `GET /api/customers/{id}/reservations`  
  - View reservation history for a customer.

### 3.3 Reservation API
- `POST /api/reservations`  
  - Create reservation (with restaurantId, tableId, customerId or customer info, date, time, guests).
- `GET /api/reservations/{id}`  
  - View reservation details.
- `POST /api/reservations/{id}/cancel`  
  - Cancel reservation (only if `PENDING` or `CONFIRMED`).
- (Optional) `POST /api/reservations/{id}/confirm`  
  - For flows where confirmation is separate from creation (ADMIN or system).

### 3.4 Bonus APIs – JWT Authentication
- `POST /api/auth/register`  
  - Create `UserAccount` + `Customer` profile.
- `POST /api/auth/login`  
  - Return JWT token.
- Protected endpoints (example)  
  - `POST /api/reservations` – only authenticated `USER` can create their own reservation.  
  - `GET /api/customers/me/reservations` – current user history.  
  - `ADMIN`-only operations: creating restaurants/tables, viewing all reservations.

### 3.5 Bonus APIs – Review System
- `POST /api/restaurants/{id}/reviews`  
  - Body includes `reservationId`, `rating`, `comment`.  
  - Checks: reservation belongs to caller; status is `COMPLETED`; no existing review.
- `GET /api/restaurants/{id}/reviews`  
  - List reviews for a restaurant.

### 3.6 Bonus APIs – Documentation / Advanced
- Swagger/OpenAPI available at `/swagger-ui.html` or `/swagger-ui/index.html`  
  (via Springdoc/OpenAPI starter).

---

## 4. DTOs & Validation Rules (Overview)

### 4.1 Examples of Request DTOs
- `CreateRestaurantRequest`  
  - `name` – `@NotBlank`  
  - `address` – `@NotBlank`  
  - `phone` – `@NotBlank` + pattern  
  - `city` – `@NotBlank`  
  - `openingTime`, `closingTime` – `@NotNull`

- `CreateDiningTableRequest`  
  - `tableNumber` – `@NotBlank`  
  - `capacity` – `@Min(1)`

- `CreateCustomerRequest`  
  - `fullName` – `@NotBlank`  
  - `email` – `@NotBlank @Email`

- `CreateReservationRequest`  
  - `restaurantId`, `tableId`, `customerId` – `@NotNull`  
  - `reservationDate` – `@NotNull`  
  - `startTime` – `@NotNull`  
  - `guestCount` – `@Min(1)`

- `CreateReviewRequest` (bonus)  
  - `reservationId` – `@NotNull`  
  - `rating` – `@Min(1) @Max(5)`  
  - `comment` – optional, `@Size(max = 500)`

### 4.2 Business Rule Validation (Service Layer)
- **Double booking**: check existing reservations for same `tableId` and `reservationDate` with overlapping time window; throw `ConflictException` (HTTP 409).  
- **Capacity**: if `guestCount > table.capacity` → throw `ValidationException` (HTTP 400).  
- **Opening hours**: compute endTime; ensure interval within `[openingTime, closingTime]`; violations → HTTP 400.  
- **Past reservation**: compare `reservationDate`/`startTime` with `now`; if in the past → HTTP 400.  
- **Status transitions**: enforce allowed graph; illegal transitions → HTTP 409.  
- **Review rules** (bonus): enforce completed status and one-review-per-reservation.

---

## 5. Exception & Error Handling Plan

- Custom base exception: `BusinessException extends RuntimeException`.  
- Specific ones:  
  - `ResourceNotFoundException` → 404  
  - `ValidationException` → 400  
  - `ConflictException` → 409  
  - `AuthenticationException` / `AuthorizationException` (for JWT) → 401/403
- `GlobalExceptionHandler` with `@RestControllerAdvice` mapping exceptions to `ErrorResponse` DTO:  
  - `timestamp`, `status`, `error`, `message`, `path`.

---

## 6. Bonus Scope Decision (Phase 1)

Planned bonus features to implement (time permitting, but included in design now):
- **Bonus 1 – Unit Tests**:  
  - Service-layer tests for reservation rules (double-booking, capacity, opening hours, past date, status transitions).  
  - Use JUnit 5 + Mockito.
- **Bonus 2 – JWT Authentication**:  
  - `UserAccount`, login/register, securing reservation/customer endpoints.  
  - Role-based access (`ADMIN` vs `USER`).
- **Bonus 3 – Review System**:  
  - Reviews tied to completed reservations, aggregated restaurant rating.
- **Bonus 4 – Swagger/OpenAPI**:  
  - Auto-generated docs for all REST endpoints.

This completes Phase 1 design so later phases can implement directly against this specification.


