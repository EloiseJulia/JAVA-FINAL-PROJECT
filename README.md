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
4. H2 Database Console: `http://localhost:8080/h2-console` (URL: `jdbc:h2:mem:restaurantdb`, User: `sa`, No password).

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
1. **No Double Booking**: Checks if table is already reserved at that time.
2. **Capacity Check**: Guest count cannot exceed table capacity.
3. **Opening Hours**: Reservations must be within open/close times.
4. **Validation**: Cannot book in the past; Email must be unique.