# Restaurant Reservation API

## Author
- Name: [Your Name]
- Student ID: 2023905325

## Project Description
This is a Restaurant Reservation API built with Spring Boot that allows customers to browse restaurants, check availability, and make reservations online. Restaurant owners can manage their tables and track bookings.

## How to Run
1. Clone the repository
2. Navigate to project folder
3. Run: `mvn spring-boot:run`
4. API available at: http://localhost:8080

## API Endpoints

### Restaurants
| Method | Endpoint | Description |
| ------ | -------- | ----------- |
| GET | /api/restaurants | Get all restaurants |
| GET | /api/restaurants/{id} | Get restaurant by ID |
| GET | /api/restaurants/{id}/tables | Get tables for a restaurant |
| GET | /api/restaurants/{id}/availability | Check availability |

### Reservations
| Method | Endpoint | Description |
| ------ | -------- | ----------- |
| GET | /api/reservations | Get all reservations |
| POST | /api/reservations | Create reservation |
| GET | /api/reservations/{id} | Get reservation by ID |
| PUT | /api/reservations/{id} | Update reservation |
| DELETE | /api/reservations/{id} | Cancel reservation |

## Design Decisions
- **Architecture**: Clean architecture with Controller-Service-Repository layers
- **Validation**: Bean Validation for input validation with custom error handling
- **Business Rules**: Prevents double-booking, validates capacity, respects opening hours
- **Data Model**: JPA entities with proper relationships and constraints

## Technologies Used
- Spring Boot 3.x with Java 21
- Spring Data JPA for persistence
- H2 Database (in-memory for development)
- Spring Validation for input validation
