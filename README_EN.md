# Restaurant Reservation System API

## Project Overview

This is a REST API for a restaurant reservation system built with Spring Boot. It supports restaurant management, reservation management, customer management, and a review system. The system implements complete business rule validation, JWT authentication and authorization, and Swagger API documentation.

## Tech Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database (for development)
- **Spring Security** - Security framework
- **JWT** - JSON Web Token authentication
- **Swagger/OpenAPI** - API documentation
- **JUnit 5 + Mockito** - Unit testing

## Features

### Core Features

1. **Restaurant Management**
   - View all restaurants
   - View restaurant details (including table information)
   - Check restaurant availability (intelligent time slot suggestions)

2. **Reservation Management**
   - Create reservations (automatic table assignment)
   - View reservation details
   - Cancel reservations
   - View customer reservation history

3. **Customer Management**
   - Register new customers
   - View customer profiles

### Business Rules

The system strictly enforces the following business rules:

1. **No Double-Booking** - A table cannot be reserved twice at the same time
2. **Capacity Check** - Number of guests cannot exceed table capacity
3. **Opening Hours Validation** - Reservation time must be within restaurant opening hours
4. **Time Validation** - Cannot make reservations in the past
5. **Cancellation Rules** - Only PENDING or CONFIRMED reservations can be cancelled

### Bonus Features

1. **JWT Authentication & Authorization** ✅
   - User registration and login
   - Role-based access control (USER/ADMIN)
   - Protected endpoints

2. **Review System** ✅
   - Customers can review restaurants (1-5 stars)
   - Only customers who have completed reservations can review
   - View all restaurant reviews

3. **Advanced Features** ✅
   - Intelligent time slot suggestions (2-hour time blocks)
   - Automatic table assignment (based on party size and availability)
   - Complete Swagger/OpenAPI documentation

4. **Unit Tests** ✅
   - 5+ meaningful unit tests
   - Coverage of success and error scenarios
   - Uses Mockito for dependency mocking

## Project Structure

```
src/main/java/com/restaurant/reservation_api/
├── config/              # Configuration classes (Security, OpenAPI)
├── controller/         # REST controllers
├── dto/                # Data Transfer Objects
├── entity/             # JPA entities
├── exception/          # Custom exceptions and global exception handling
├── filter/             # JWT authentication filter
├── repository/         # Data access layer
└── service/            # Business logic layer
```

## API Endpoints

### Authentication Endpoints (Public)

- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login

### Restaurant Endpoints (Public)

- `GET /api/restaurants` - Get all restaurants
- `GET /api/restaurants/{id}` - Get restaurant details
- `GET /api/restaurants/{id}/availability?date={date}` - Check availability

### Customer Endpoints

- `POST /api/customers` - Register new customer
- `GET /api/customers/{id}` - Get customer profile

### Reservation Endpoints (Authentication Required)

- `POST /api/reservations` - Create reservation
- `GET /api/reservations/{id}` - Get reservation details
- `PUT /api/reservations/{id}/cancel` - Cancel reservation
- `GET /api/reservations/customer/{customerId}` - Get customer reservation history

### Review Endpoints

- `POST /api/reviews/customer/{customerId}` - Create review (authentication required)
- `GET /api/reviews/restaurant/{restaurantId}` - Get restaurant reviews

## Running the Project

### Prerequisites

- Java 21+
- Maven 3.6+

### Setup Steps

1. Clone the project
```bash
git clone <repository-url>
cd reservation-api/reservation-api
```

2. Build the project
```bash
mvn clean install
```

3. Run the application
```bash
mvn spring-boot:run
```

4. Access the application
   - API Base URL: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - H2 Console: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:reservationdb`
     - Username: `sa`
     - Password: (empty)

## Testing

### Using REST Client

The project includes an `api-tests.http` file that can be run using the REST Client extension in VSCode.

### Running Unit Tests

```bash
mvn test
```

### Test Coverage Scenarios

1. **Success Scenarios**
   - Create reservation
   - Check restaurant availability
   - Cancel reservation
   - Create review

2. **Error Scenarios**
   - Duplicate reservation
   - Past time reservation
   - Outside opening hours
   - Exceeding table capacity
   - Invalid input validation

## Design Decisions

### Data Model

- **Restaurant** - Restaurant entity with opening hours
- **RestaurantTable** - Table entity belonging to a restaurant with capacity limits
- **Customer** - Customer entity
- **Reservation** - Reservation entity linking customers and tables
- **Review** - Review entity linking customers and restaurants
- **User** - User entity for authentication

### Reservation Status

- `PENDING` - Awaiting confirmation
- `CONFIRMED` - Confirmed
- `CANCELLED` - Cancelled
- `COMPLETED` - Completed

### Time Slot Design

- Each time slot is 2 hours
- System automatically calculates available time slots
- Considers opening hours and existing reservations

### Security Design

- JWT Token authentication
- Password encryption using BCrypt
- Role-based access control
- Public endpoints: Restaurant queries, authentication
- Protected endpoints: Reservations, reviews

## Code Quality

- ✅ Method length controlled within 25 lines (maximum 35 lines for complex methods)
- ✅ No magic numbers, uses constants
- ✅ Follows DRY principle
- ✅ Meaningful naming
- ✅ Single Responsibility Principle
- ✅ Proper encapsulation
- ✅ Complete exception handling
- ✅ Input validation

## Development Process

The project was developed following these steps:

1. ✅ Update dependency configuration
2. ✅ Create entity classes and enums
3. ✅ Create Repository layer
4. ✅ Create DTO classes
5. ✅ Create exception handling
6. ✅ Create Service layer (business logic)
7. ✅ Create Controller layer
8. ✅ Implement JWT authentication
9. ✅ Implement review system
10. ✅ Implement advanced features
11. ✅ Create unit tests
12. ✅ Create API test files
13. ✅ Configuration and documentation

## Author

Student ID: 2023901700

## License

This project is a course assignment project.

