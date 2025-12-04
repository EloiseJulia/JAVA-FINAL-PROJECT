# Restaurant Reservation API

## Author
- **Student NAME:** Leo
- **Student ID:** 2023905932

## Project Description
A Spring Boot REST API for a restaurant reservation system. It manages restaurants, tables, customers, and bookings, enforcing business rules like capacity checks and opening hours.

## How to Run
1. Clone the repository.
2. Run `mvn spring-boot:run` in the terminal.
3. The server starts at `http://localhost:8080`.
4. H2 Database Console: `http://localhost:8080/h2-console` 
   - JDBC URL: `jdbc:h2:mem:restaurantdb`
   - User: `sa`
   - Password: (blank)

## API Endpoints

### Restaurants
- `GET /api/restaurants` - List all restaurants
- `GET /api/restaurants/{id}` - Get details
- `POST /api/restaurants` - Create restaurant

### Customers
- `POST /api/customers` - Register customer
- `GET /api/customers/{id}` - Get profile

### Reservations
- `POST /api/reservations` - Make a reservation
- `GET /api/reservations/{id}` - View details
- `DELETE /api/reservations/{id}` - Cancel reservation
- `GET /api/reservations/customer/{id}` - View history

## Business Rules Implemented
1. **No Double Booking**: Checks if table is already reserved at that time (overlap check).
2. **Capacity Check**: Guest count cannot exceed table capacity.
3. **Opening Hours**: Reservations (including dining duration) must be within open/close times.
4. **Validation**: Cannot book in the past; Email must be unique.

## Design Decisions
- **Architecture**: Followed the Controller-Service-Repository pattern for strict separation of concerns.
- **DTO Pattern**: Used Java Records for DTOs to ensure immutability and prevent exposing Entity internal structures.
- **Availability Logic**: Implemented a dynamic time-window check (reservation time ± 2 hours) in the Repository layer to detect conflicts efficiently.
- **Clean Code**: All magic numbers and string literals were extracted to constants; methods are kept short.

## Challenges & Solutions
- **Challenge**: preventing bookings that start before closing time but extend beyond it.
- **Solution**: I implemented a check in `checkOpeningHours` that validates if `bookingTime + 2 hours` exceeds the restaurant's `closingTime`.
- **Challenge**: Testing conflicting reservations properly.
- **Solution**: I wrote comprehensive scenarios in `api-tests.http` and unit tests in JUnit to verify that the system rejects overlapping time slots.