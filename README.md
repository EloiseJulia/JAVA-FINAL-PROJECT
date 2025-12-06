# Restaurant Reservation API

## Author
- **Student NAME:** Leo
- **Student ID:** 2023905932

## Project Description
A professional-grade Spring Boot REST API for a restaurant reservation system. This system allows customers to browse restaurants, check availability in real-time, and make reservations. It features secure JWT authentication, a review system, and strict business rule enforcement (capacity, operating hours, and conflict detection).

## How to Run
1. Clone the repository.
2. Run `mvn spring-boot:run` in the terminal.
3. The server starts at `http://localhost:8080`.
4. **Test Data**: The system pre-loads an Admin user (`john@test.com` / `password123`) and a sample Restaurant.
5. **API Documentation**: Swagger UI is available at `http://localhost:8080/swagger-ui/index.html`

## Implemented Bonus Features 🌟
- **JWT Authentication**: Secure login/registration with Role-Based Access Control (Admin/User).
- **Review System**: Customers can rate restaurants (1-5 stars) after completing a reservation.
- **Unit Tests**: Comprehensive JUnit 5 tests with Mockito for the Service layer.

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login to receive JWT Bearer token |

### Restaurants
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants` | List all restaurants (with average ratings) |
| GET | `/api/restaurants/{id}` | Get specific restaurant details |
| POST | `/api/restaurants` | Create restaurant (Admin only) |
| GET | `/api/restaurants/{id}/availability` | Check available tables for a specific slot |

### Reservations
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reservations` | Create a new reservation |
| GET | `/api/reservations/{id}` | View reservation details |
| PUT | `/api/reservations/{id}/status` | Update status (PENDING -> CONFIRMED -> COMPLETED) |
| DELETE | `/api/reservations/{id}` | Cancel a reservation |
| GET | `/api/reservations/customer/{id}` | View customer history |

### Reviews
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reviews` | Submit a review (Only for COMPLETED reservations) |

## Design Decisions 📝

### 1. Architecture & DTO Pattern
I followed a strict layered architecture (Controller -> Service -> Repository). Entities are never exposed directly to the API clients. Instead, I used Java `Records` for DTOs (Data Transfer Objects) to ensure immutability and precise control over the JSON structure.

### 2. Denormalization in Review Entity (Performance Optimization) [Important]
In the `Review` entity, I explicitly added a direct relationship to `Restaurant`, even though it could technically be derived via `Review -> Reservation -> Table -> Restaurant`. 
**Reasoning:** This is a deliberate denormalization choice. Calculating the average rating for a restaurant list (`/api/restaurants`) happens frequently. By storing the `restaurant_id` directly on the `Review`, I can execute a simple `GROUP BY` query without performing expensive three-level joins for every request, significantly improving read performance.

### 3. Availability Logic
Instead of fixed time slots, I implemented a flexible availability check. The system calculates a time window (Reservation Time ± 2 hours) and queries the database for any overlapping bookings using custom JPQL. This prevents double-booking regardless of when the reservation starts.

## Challenges & Solutions

**Challenge:** Handling Status Transitions safely.
**Solution:** I implemented a State Machine logic in `ReservationService`. The system validates transitions (e.g., you cannot go from `CANCELLED` back to `PENDING`). I used strict Enums (`ReservationStatus`) to prevent invalid states.

**Challenge:** Preventing "Time Squeeze" bookings.
**Solution:** A common edge case is booking a table 1 hour before closing time when the dining duration is 2 hours. I added a validation rule in the Service layer that checks if `Reservation Time + Duration` exceeds the restaurant's `Closing Time`.

**Challenge:** Security & Role Management.
**Solution:** I implemented Spring Security with a JWT filter. I created a custom `UserRole` enum to manage permissions, ensuring only Admins can create restaurants while Customers can only manage their own data.