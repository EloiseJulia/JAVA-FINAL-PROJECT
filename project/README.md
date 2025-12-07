# Restaurant Reservation System API

## Author Information
- Name: 
- Student ID: 

## Project Description
This is a Spring Boot-based restaurant reservation system API that provides restaurant management, reservation management, and customer management functionalities.

## How to Run
1. Clone the project
2. Install Java 21 and Maven
3. Run command: `mvn spring-boot:run`
4. Access API: http://localhost:8080
5. H2 Console: http://localhost:8080/h2-console

## API Endpoints

### Restaurant Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/restaurants | Get all restaurants |
| GET | /api/restaurants/{id} | Get restaurant details |
| GET | /api/restaurants/{id}/availability | Check available times |

### Customer Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/customers/register | Register customer |
| GET | /api/customers/{id} | Get customer information |

### Reservation Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/reservations | Create reservation |
| GET | /api/reservations | Get all reservations |
| GET | /api/reservations/{id} | Get reservation details |
| GET | /api/reservations/customer/{customerId} | Get customer reservation history |
| PUT | /api/reservations/{id}/cancel | Cancel reservation |

## Technology Stack
- Java 21
- Spring Boot 3.x
- Spring Data JPA
- H2 Database
- Maven
- Lombok

## Business Rules
1. No double booking (same table, same time)
2. Number of guests cannot exceed table capacity
3. Cannot book past dates/times
4. Reservations only during restaurant opening hours
5. Can only cancel PENDING or CONFIRMED reservations

## Design Decisions
- Simple entity relationships: Restaurant → Table → Reservation ← Customer
- Time handling using LocalDate and LocalTime
- Reservation status enum: PENDING, CONFIRMED, CANCELLED, COMPLETED
- DTO pattern to isolate entities from API
- Global exception handling for consistent error responses

## Entity Diagram