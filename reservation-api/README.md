# Restaurant Reservation API 🍽️

## Author
- Name: Mercury
- Student ID: 2023900906

## Project Description
A RESTful API for restaurant reservation management system that allows customers to browse restaurants, check table availability, and make reservations. Restaurant owners can manage tables and track bookings.

## Features
- ✅ Restaurant management with opening hours
- ✅ Customer registration and profile management
- ✅ Real-time availability checking
- ✅ Reservation creation with business rule enforcement
- ✅ Reservation cancellation and status management
- ✅ Comprehensive validation and error handling

## Business Rules Enforced
1. **No double-booking** - Same table cannot be reserved twice for overlapping time slots
2. **Capacity check** - Number of guests must not exceed table capacity
3. **Opening hours** - Reservations only allowed during restaurant operating hours
4. **No past reservations** - Cannot book for dates/times in the past
5. **Cancellation rules** - Only PENDING or CONFIRMED reservations can be cancelled

## Technologies Used
- Spring Boot 3.9.0
- Java 21
- Spring Data JPA
- H2 Database (in-memory)
- Spring Validation
- RESTful API design

## How to Run

### Prerequisites
- Java 21 or higher
- Maven 3.6 or higher

### Steps
1. Clone the repository
   ```bash
   git clone [repository-url]
   cd restaurant-reservation-api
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
    - API Base URL: http://localhost:8080/api

    - H2 Console: http://localhost:8080/h2-console

        - JDBC URL: jdbc:h2:mem:restaurantdb

        - Username: sa

        - Password: (empty)

## API Endpoints

### Restaurants

| Method | Endpoint                            | Description                    |
|--------|-------------------------------------|--------------------------------|
| GET    | `/api/restaurants`                  | Get all restaurants            |
| GET    | `/api/restaurants/{id}`             | Get restaurant by ID           |
| GET    | `/api/restaurants/{id}/availability`| Check availability for specific time |

### Customers

| Method | Endpoint                    | Description                    |
|--------|-----------------------------|--------------------------------|
| POST   | `/api/customers`            | Register new customer          |
| GET    | `/api/customers`            | Get all customers             |
| GET    | `/api/customers/{id}`       | Get customer by ID            |
| PUT    | `/api/customers/{id}`       | Update customer               |
| DELETE | `/api/customers/{id}`       | Delete customer               |

### Reservations

| Method | Endpoint                            | Description                    |
|--------|-------------------------------------|--------------------------------|
| POST   | `/api/reservations`                 | Create new reservation         |
| GET    | `/api/reservations/{id}`            | Get reservation by ID          |
| GET    | `/api/reservations/customer/{customerId}` | Get customer's reservations |
| DELETE | `/api/reservations/{id}`            | Cancel reservation             |
| PUT    | `/api/reservations/{id}/status`     | Update reservation status      |

## Design Decisions

### Entity Relationships
- Restaurant ↔ Table: One-to-Many (One restaurant has multiple tables)

- Table ↔ Reservation: One-to-Many (One table can have multiple reservations over time)

- Customer ↔ Reservation: One-to-Many (One customer can have multiple reservations)

- Reservation has status enum with valid transitions

### Time Slot Management
- Reservations use 2-hour time slots

- Availability checking considers time slot conflicts

- Opening hours validation at reservation time

### Business Logic
- All business rules enforced in Service layer

- Custom exceptions for different error scenarios

- Comprehensive input validation using Bean Validation

### Testing
- The project includes a comprehensive api-tests.http file with:

- Happy path scenarios

- Business rule violation tests

- Validation error tests

- Edge cases

Run tests using VS Code REST Client extension.

### Database Schema
The application automatically creates tables on startup:

- restaurants - Restaurant information

- restaurant_tables - Table details and capacity

- customers - Customer profiles

- reservations - Booking information

### Sample Data
On application startup, sample data is created:

- 2 restaurants with different opening hours

- 7 tables with varying capacities

- 3 customer profiles

### Error Handling
- Custom exceptions for different error types

- Global exception handler with appropriate HTTP status codes

- Meaningful error messages

- Validation error details

### Future Enhancements
Potential improvements:

- JWT authentication for secure endpoints

- Email notifications for reservations

- Waitlist functionality

- Advanced search and filtering

- Review and rating system


## 📁 acomplete list of documents

1. **pom.xml** - Maven dependency configuration
2. **application.properties** - Application configuration file
3. **model (five)**
   - Restaurant.java
   - RestaurantTable.java  
   - Reservation.java
   - Customer.java
   - ReservationStatus.java
4. **Repository port (four)**
   - RestaurantRepository.java
   - TableRepository.java
   - ReservationRepository.java
   - CustomerRepository.java
5. **DTO (seven)**
   - CreateCustomerRequest.java
   - CreateReservationRequest.java
   - RestaurantResponse.java
   - ReservationResponse.java
   - CustomerResponse.java
   - AvailabilityResponse.java
6. **exception (five)**
   - BusinessException.java
   - ResourceNotFoundException.java
   - ConflictException.java
   - ValidationException.java
   - GlobalExceptionHandler.java
7. **service (three)**
   - RestaurantService.java
   - ReservationService.java
   - CustomerService.java
8. **controller (three)**
   - RestaurantController.java
   - ReservationController.java
   - CustomerController.java
9. **primary application**
   - RestaurantApplication.java
10. **test file**
    - api-tests.http
11. **document**
    - README.md


