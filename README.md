# Restaurant Reservation API 🍽️

## Author
- **Name:** Rock
- **Student ID:** 2023905330

## Project Description
A Spring Boot REST API for managing restaurant reservations. It allows customers to book tables, prevents double-booking, and respects restaurant capacity and opening hours.

## How to Run 🚀
1. Clone the repository.
2. Navigate to the project folder.
3. Run: `mvn spring-boot:run`
4. The API will start at: `http://localhost:8080`
5. **Test Data:** The application automatically loads a sample restaurant ("Pasta Paradise") with 2 tables on startup.

## API Endpoints 📡

### Customers
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Register a new customer |
| GET | `/api/customers/{id}` | Get customer details |

### Restaurants
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants` | List all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant details |

### Reservations
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reservations` | Create a new reservation |
| GET | `/api/reservations/{id}` | Get reservation details |

## Design Decisions 🧠
1. **Layered Architecture:** Used Controller-Service-Repository pattern for separation of concerns.
2. **DTO Pattern:** Implemented `CreateReservationRequest` and `ReservationResponse` to hide Entity internals and prevent infinite recursion in JSON.
3. **Exception Handling:** Created a `GlobalExceptionHandler` to return meaningful JSON errors (404, 409, 400) instead of stack traces.
4. **Validation:** Used `@Valid` and custom business logic checks in the Service layer to ensure data integrity.
5. **Advanced Conflict Detection:** Instead of checking for exact time matches, implemented a time-window overlap check (assuming 2-hour duration) using custom JPQL queries. This prevents overlapping reservations (e.g., booking at 19:00 when someone booked at 18:00).

## Challenges & Solutions 💡
- **Challenge:** Handling time conflict detection.
- **Solution:** Implemented a custom check in `ReservationService` to query the repository for existing bookings at the same table and time.