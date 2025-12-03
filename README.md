# Restaurant Reservation API

## Author
- Name: [Your Name]
- Student ID: 2023905325

## Project Description
This is a Restaurant Reservation API built with Spring Boot that allows customers to browse restaurants, check availability, and make reservations online.

## How to Run
1. Clone the repository
2. Navigate to project folder
3. Run: `mvn spring-boot:run`
4. API available at: http://localhost:8080

## API Endpoints

### Restaurants

| Method | Endpoint         | Description         |
| ------ | ---------------- | ------------------- |
| GET    | /api/restaurants | Get all restaurants |
| POST   | /api/restaurants | Create restaurant   |
| GET    | /api/restaurants/{id} | Get restaurant by ID |
| PUT    | /api/restaurants/{id} | Update restaurant |
| DELETE | /api/restaurants/{id} | Delete restaurant |

### Reservations

| Method | Endpoint          | Description        |
| ------ | ----------------- | ------------------ |
| GET    | /api/reservations | Get all reservations |
| POST   | /api/reservations | Create reservation |
| GET    | /api/reservations/{id} | Get reservation by ID |
| PUT    | /api/reservations/{id} | Update reservation |
| DELETE | /api/reservations/{id} | Delete reservation |
| GET    | /api/reservations/availability | Check table availability |

## Project Structure
- `src/main/java/` - Source code
- `src/test/java/` - Test files
- `src/main/resources/` - Configuration files

## Features
- Restaurant management
- Table availability checking
- Reservation system
- Business rule enforcement

## Technologies Used
- Spring Boot 3.x
- Java 21
- Spring Data JPA
- H2 Database
- Spring Validation

## Design Decisions

Explain your key architectural choices:

- **Entity Structure**: Using JPA entities with proper relationships between Restaurant, Table, and Reservation entities to maintain data integrity
- **Availability Checking**: Implementing a service layer that checks table availability based on time slots and party size
- **Status Flow**: Reservation status flow from PENDING → CONFIRMED → COMPLETED/CANCELLED with appropriate business rules
- **API Design**: RESTful API design following REST principles with proper HTTP status codes and error handling
- **Validation**: Using Spring Validation for request validation and custom business rule validation

## Challenges & Solutions

What problems did you encounter and how did you solve them?

- **Challenge**: Handling concurrent reservations for the same time slot
  - **Solution**: Implement optimistic locking or database constraints to prevent double-booking

- **Challenge**: Managing complex business rules for reservation availability
  - **Solution**: Create a dedicated availability service with clear business logic separation

- **Challenge**: Data validation and error handling
  - **Solution**: Use Spring Validation annotations and custom exception handlers for consistent error responses
