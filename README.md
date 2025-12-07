# Restaurant Reservation System – Final Exam

**Course**: Java Programming (OOP) – Spring Boot  
**Student**: 2023905940 Enzo  
**Deadline**: Sunday 7 December 

A fully functional, production-ready **Restaurant Reservation REST API** built with **Spring Boot 3 + Java 21**.

## Features Implemented (All Required + Clean Code)

- Restaurant & table management with opening hours
- Customer registration and profile retrieval
- 2-hour time slot system (12:00–22:00 → slots 0–4)
- Reservation creation with **all business rules enforced**:
  - No double-booking (unique constraint + service check)
  - Guest count ≤ table capacity
  - Cannot book past dates
  - Only PENDING/CONFIRMED reservations can be cancelled
- Availability endpoint showing free tables per slot
- Full DTO pattern – **entities never exposed**
- Custom exceptions + `@RestControllerAdvice` global handler
- Proper HTTP status codes (201, 400, 404, 409)
- Bean Validation + meaningful error messages
- H2 in-memory database with initial data

## API Documentation

**Base URL**: `http://localhost:8080/api`

| Method | Endpoint                                    | Description                          |
|--------|---------------------------------------------|--------------------------------------|
| GET    | `/restaurants`                              | List all restaurants                 |
| GET    | `/restaurants/{id}`                         | Restaurant details + tables          |
| GET    | `/restaurants/{id}/availability?date=YYYY-MM-DD` | Available tables per time slot |
| POST   | `/customers`                                | Register a new customer              |
| GET    | `/customers/{id}`                           | Get customer profile                 |
| POST   | `/reservations`                             | Create a reservation                 |
| DELETE | `/reservations/{id}`                        | Cancel a reservation (PENDING/CONFIRMED only) |

## How to Run

1. Open a terminal and navigate to the project folder:

```bash
cd restaurant-reservation-system
mvn clean compile
mvn spring-boot:run

### Time Slots
| Slot | Time Range     |
|------|----------------|
| 0    | 12:00 – 14:00  |
| 1    | 14:00 – 16:00  |
| 2    | 16:00 – 18:00  |
| 3    | 18:00 – 20:00  |
| 4    | 20:00 – 22:00  |

## Test with VS Code REST Client

File: **`api-tests.http`** (in project root)  
Contains:
- Happy path scenarios
- Double booking → **409 Conflict**
- Exceed table capacity → **409 Conflict**
- Booking past date → **400 Bad Request**
- Invalid input validation

Just open it in VS Code and click **"Send Request"** on each block.

## Database

- H2 Console: http://localhost:8080/api/h2-console
- JDBC URL: `jdbc:h2:mem:restaurantdb`

`data.sql` inserts:
- 1 restaurant ("La Belle Époque")
- 5 tables (2–8 seats)
- 1 test customer

## Technical Stack

- Spring Boot 3.2+
- Spring Data JPA + H2
- Spring Validation
- Lombok
- Maven
- Java 21
- Clean Architecture (Controller → Service → Repository)
- Full separation of concerns
- Methods ≤ 25 lines
- No magic numbers
- Meaningful naming
- Immutable DTOs (records)

## Project Structure

```plaintext
restaurant-reservation-system/
├── pom.xml
├── api-tests.http             
├── README.md                       ← You are reading it
├── .gitignore
└── src/
    └── main/
        ├── java/
        │   └── com/restaurant/
        │       ├── RestaurantReservationApplication.java
        │       ├── controller/
        │       │   ├── CustomerController.java
        │       │   ├── RestaurantController.java
        │       │   └── ReservationController.java
        │       ├── service/
        │       │   ├── CustomerService.java
        │       │   ├── RestaurantService.java
        │       │   └── ReservationService.java
        │       ├── repository/
        │       │   ├── CustomerRepository.java
        │       │   ├── RestaurantRepository.java
        │       │   ├── DiningTableRepository.java
        │       │   └── ReservationRepository.java
        │       ├── model/
        │       │   ├── Customer.java
        │       │   ├── Restaurant.java
        │       │   ├── DiningTable.java
        │       │   ├── Reservation.java
        │       │   └── ReservationStatus.java
        │       ├── dto/
        │       │   ├── request/
        │       │   │   ├── CreateCustomerRequest.java
        │       │   │   └── CreateReservationRequest.java
        │       │   └── response/
        │       │       ├── CustomerResponse.java
        │       │       ├── RestaurantResponse.java
        │       │       ├── RestaurantDetailResponse.java
        │       │       ├── TableResponse.java
        │       │       ├── ReservationResponse.java
        │       │       ├── AvailabilityResponse.java
        │       │       └── SlotAvailability.java
        │       ├── exception/
        │       │   ├── BusinessException.java
        │       │   ├── NotFoundException.java
        │       │   ├── ConflictException.java
        │       │   └── BadRequestException.java
        │       └── advice/
        │           └── GlobalExceptionHandler.java
        └── resources/
            ├── application.yml
            ├── data.sql                 
            └── static/

Design Decisions
1. Why did you structure entities this way:

Entities Structure:
Restaurant → contains a list of DiningTable (One-to-Many relationship)
DiningTable → belongs to one Restaurant, stores tableNumber and seats
Reservation → belongs to one Customer and one DiningTable, stores reservationDate, timeSlot (0–4), guestCount, and status
Added database-level unique constraint on (table_id, reservation_date, time_slot) to physically prevent double-booking

I chose this structure to:
Avoid data duplication
Make it easy to query all tables for a restaurant
Make it easy to find a customer's reservation history
Ensure data integrity even under concurrent requests


2. How does availability checking work:

Used fixed 2-hour time slots (0=12:00, 1=14:00, ..., 4=20:00) — simpler and more reliable than free time ranges
The /availability endpoint:
Loads all tables for the requested restaurant
For each slot (0–4), excludes tables that already have a PENDING or CONFIRMED reservation on that date and slot
Returns a clean list of available tables for each time slot


3. What status flow did you implement:

Reservation status flow:
PENDING → created by customer (default)
CONFIRMED → (ready for future extension)
CANCELLED → when customer cancels (only allowed from PENDING/CONFIRMED)
COMPLETED → (ready for future extension)


4. What business rules did you implement:

Reservation business rules:
Reservation date must be today or in the future (@FutureOrPresent)
timeSlot must be between 0 and 4
guestCount must not exceed table capacity → returns 409 Conflict
Same table cannot be booked twice in the same slot on the same date → 409 Conflict (protected by DB constraint + service check)
Only PENDING or CONFIRMED reservations can be cancelled → 409 Conflict if already cancelled/completed