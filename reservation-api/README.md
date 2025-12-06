# Restaurant Reservation API

## Author
- Name: Beluga
- Student ID: 2023905419

## Project Description
This API provides a complete restaurant reservation system that allows:
- Managing restaurants and their tables
- Registering customers
- Creating, canceling, and viewing reservations
- Checking table availability by date

The system enforces key business rules including: no double-booking, guest capacity limits, operating hours validation, and prevention of past-date reservations.

## How to Run
1. Clone the repository
2. Navigate to project folder
3. Run: `mvn spring-boot:run`
4. API available at: http://localhost:8080

## API Endpoints

### Restaurants
| Method | Endpoint | Description |
| ------ | ---------------- | ------------------- |
| POST | /api/restaurants | Create a new restaurant |
| GET | /api/restaurants | Get all restaurants |
| GET | /api/restaurants/{id} | Get restaurant by ID |
| POST | /api/restaurants/{id}/tables | Add a table to restaurant |
| GET | /api/restaurants/{id}/availability?date=YYYY-MM-DD | Check available time slots |

### Reservations
| Method | Endpoint | Description |
| ------ | ----------------- | ------------------ |
| POST | /api/reservations | Create reservation |
| PUT | /api/reservations/{id}/cancel | Cancel reservation |
| GET | /api/reservations/customer/{customerId} | Get all reservations for a customer |

### Customers
| Method | Endpoint | Description |
| ------ | ----------------- | ------------------ |
| POST | /api/customers | Create customer |
| GET | /api/customers/{id} | Get customer by ID |

## Design Decisions
- **Entity Structure**: Used JPA with proper `@ManyToOne` relationships between `Reservation`, `Table`, `Restaurant`, and `Customer` to ensure data integrity.
- **Availability Checking**: Scans each 2-hour slot during restaurant hours and checks for overlapping confirmed/pending reservations within ±1–2 hours using `findByTableAndReservationTimeBetween`.
- **Status Flow**: Reservations are created as `CONFIRMED` by default (simplified flow). Cancellation changes status to `CANCELLED`, and canceled/completed reservations cannot be modified.
- **DTO Pattern**: All endpoints use dedicated DTOs (`*Request`, `*Response`) to avoid exposing JPA entities directly and to control API contract.

## Challenges & Solutions
- **Challenge**: Preventing double-booking required checking time overlaps without over-constraining valid adjacent bookings.  
  **Solution**: Defined a 3-hour conflict window (1 hour before to 2 hours after) based on typical dining duration, allowing non-overlapping reservations.

- **Challenge**: Ensuring consistent error responses across validation failures.  
  **Solution**: Created custom exception hierarchy (`ValidationException`, `ConflictException`, `NotFoundException`) handled by a global `@RestControllerAdvice`.

- **Challenge**: Maintaining clean service layer without Spring Data exposure.  
  **Solution**: Repositories only used in services; controllers interact solely with DTOs and service methods.
