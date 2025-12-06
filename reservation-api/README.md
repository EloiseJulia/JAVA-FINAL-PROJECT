# Restaurant Reservation API
## Author
- Name: 柏寒辉cadian
- Student ID: 2023902792

## Project Description
This API manages restaurant reservations, enforcing business rules like no double-booking and capacity checks. Built with Spring Boot, JPA, H2.

## How to Run
1. Clone the repository
2. `cd reservation-api`
3. `mvn spring-boot:run`
4. API at: http://localhost:8080
5. H2 Console: http://localhost:8080/h2-console (JDBC: jdbc:h2:mem:restaurantdb)

## API Endpoints
### Restaurants
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/restaurants | Get all restaurants |
| GET | /api/restaurants/{id} | Get restaurant details |
| GET | /api/restaurants/{id}/tables | Get tables for restaurant |
| POST | /api/restaurants | Create restaurant |

### Customers
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/customers | Register new customer |
| GET | /api/customers/{id} | View customer profile |

### Reservations
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/reservations | Create reservation |
| GET | /api/reservations/{id} | View reservation (with ?customerId=) |
| DELETE | /api/reservations/{id} | Cancel reservation (with ?customerId=) |
| GET | /api/reservations/customer/{customerId} | View history |
| GET | /api/reservations/restaurant/{restaurantId}/availability?date=&startTime= | Check availability |

## Design Decisions
- **Entities**: Restaurant (1:N Table), Table (1:N Reservation), Customer (1:N Reservation). Used LocalDateTime for precise booking.
- **Availability**: Query for conflicting slots (same table/date/startTime, exclude CANCELLED).
- **Status Flow**: PENDING -> CONFIRMED/CANCELLED -> COMPLETED. Only PENDING cancellable.
- **Validation**: Bean Validation + Service checks for rules.
- **DTOs**: Separate request/response to hide entities.

## Challenges & Solutions
- **Double-booking**: Custom JPA query in Repository to detect overlaps.
- **Time Slots**: Fixed 2-hour slots, validated against opening hours.
- **Testing**: Used Mockito for unit tests, REST Client for API.

## Bonus Features
- Unit Tests: 5+ tests in ReservationServiceTest.java covering success/error.