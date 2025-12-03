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

### Customers
| Method | Endpoint | Description |
| ------ | -------- | ----------- |
| GET | /api/customers | Get all customers |
| POST | /api/customers | Create customer |
| GET | /api/customers/{id} | Get customer by ID |
| GET | /api/customers/{id}/reservations | Get customer's reservations |

## Design Decisions
- **Layered Architecture**: Clear separation between Controller, Service, and Repository layers
- **DTO Pattern**: Entities are never exposed directly to the API
- **Business Rules**: Enforced at Service layer with custom exceptions
- **Validation**: Comprehensive input validation using Bean Validation

## Business Rules
- No double-booking (same table, same time)
- Capacity validation (guests ≤ table capacity)
- Opening hours respected
- No past reservations allowed
- Proper status transitions

## Technologies Used
- Spring Boot 3.x with Java 21
- Spring Data JPA for persistence
- H2 Database (in-memory for development)
- Spring Validation for input validation
- Maven for dependency management
