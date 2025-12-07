# Restaurant Reservation API

## Author

- Name: Landy
- Student ID: 2023902038

## Project Description

A comprehensive RESTful API for managing restaurant table reservations. This system allows customers to check table availability, make reservations, and manage their bookings. Restaurants can manage their tables, operating hours, and view reservation schedules.

## Technology Stack

- **Java 21** - Programming language
- **Spring Boot 3.5.8** - Framework
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database (development)
- **Maven** - Build tool
- **JUnit 5** - Testing framework
- **Mockito** - Mocking framework

## Features

- ✅ Customer management (create, retrieve customers)
- ✅ Restaurant and table management
- ✅ Real-time availability checking
- ✅ Reservation creation with conflict detection
- ✅ Reservation cancellation and status management
- ✅ Comprehensive validation and error handling
- ✅ RESTful API design

## Structure
```
reservation-api/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── restaurant/
│   │   │           └── reservationapi/
│   │   │               ├── ReservationApiApplication.java
│   │   │               ├── config/
│   │   │               ├── controller/
│   │   │               ├── dto/
│   │   │               │   ├── request/
│   │   │               │   └── response/
│   │   │               ├── exception/
│   │   │               ├── model/
│   │   │               ├── repository/
│   │   │               ├── service/
│   │   │               │   ├── validator/
│   │   │               │   └── finder/
│   │   │               └── util/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/
│               └── restaurant/
│                   └── reservationapi/
│                       └── service/
├── api-tests.http
├── pom.xml
├── README.md
└── .gitignore
```

## How to Run

### Prerequisites
- Java 21 or higher
- Maven 3.6+

### Steps to Run

1. **Clone the repository**
   ```bash
   git clone https://gitee.com/professor_baptiste/java-final-project.git
   cd reservation-api
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the API**
    - API Base URL: http://localhost:8080
    - H2 Database Console: http://localhost:8080/h2-console
        - JDBC URL: `jdbc:h2:mem:testdb`
        - Username: `sa`
        - Password: (leave empty)

## API Endpoints

### Customers

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/customers` | Create new customer | `CustomerRequest` |
| `GET` | `/api/customers/{id}` | Get customer by ID | - |
| `GET` | `/api/customers` | Get all customers | - |
| `GET` | `/api/customers/email/{email}` | Get customer by email | - |

### Restaurants

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/restaurants` | Get all restaurants |
| `GET` | `/api/restaurants/{id}` | Get restaurant by ID |
| `GET` | `/api/restaurants/{id}/tables` | Get restaurant tables |

### Reservations

| Method | Endpoint                                  | Description               | Request Body |
|--------|-------------------------------------------|---------------------------|--------------|
| `POST` | `/api/reservations`                       | Create reservation        | `CreateReservationRequest` |
| `GET` | `/api/reservations/{id}`                  | Get reservation by ID     | - |
| `GET` | `/api/reservations`                       | Get all reservations      | - |
| `PUT` | `/api/reservations/{id}/confirm`          | Confirm reservation       | - |
| `PUT` | `/api/reservations/{id}/complete`         | Complete reservation      | - |
| `PUT` | `/api/reservations/{id}/cancel`           | Cancel reservation        | - |
| `GET` | `/api/reservations/customer/{customerId}` | Get customer reservations | - |
| `GET` | `/api/reservations/table/{tableId}`       | Get table reservations    | - |

### Availability

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/availability` | Check table availability | `AvailabilityRequest` |

## Example API Usage

### Create a Customer
```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "phoneNumber": "1234567890"
  }'
```

### Check Availability
```bash
curl -X POST http://localhost:8080/api/availability \
  -H "Content-Type: application/json" \
  -d '{
    "restaurantId": 1,
    "date": "2025-12-10T18:00:00"
  }'
```

### Create a Reservation
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "tableId": 1,
    "reservationTime": "2025-12-10T19:00:00",
    "numberOfGuests": 2
  }'
```

## Database Schema

### Entities Relationship
```
Restaurant (1) ←→ (Many) DiningTable (1) ←→ (Many) Reservation (Many) ←→ (1) Customer
```

### Key Tables
- **customers**: Customer information (name, email, phone)
- **restaurants**: Restaurant details (name, address, operating hours)
- **dining_tables**: Table information (table number, capacity, restaurant)
- **reservations**: Reservation records (time, guests, status, customer, table)

## Design Decisions

### Entity Structure
- **Separation of Concerns**: Each entity has a clear responsibility (Customer, Restaurant, DiningTable, Reservation)
- **JPA Relationships**: Proper use of `@OneToMany` and `@ManyToOne` for data integrity
- **Validation Layers**: DTOs handle input validation, entities handle business rules

### Availability Checking
- **Time Slot Based**: Generates 2-hour time slots with 30-minute intervals
- **Conflict Detection**: Uses repository queries to find overlapping reservations
- **Business Rules**: Considers restaurant operating hours and table capacity

### Reservation Status Flow
```
PENDING → CONFIRMED → COMPLETED
        ↘ CANCELLED
```
- **PENDING**: Newly created reservation
- **CONFIRMED**: Restaurant has confirmed the booking
- **CANCELLED**: Reservation was cancelled
- **COMPLETED**: Reservation time has passed

### Error Handling Strategy
- **Custom Exceptions**: Specific exceptions for different error types
- **Global Exception Handler**: Consistent error response format
- **HTTP Status Codes**: Appropriate status codes for different scenarios

## Challenges & Solutions

### Challenge 1: Validation Logic Distribution
**Problem**: Where to place validation logic - entity vs DTO.

**Solution**: Adopted a layered approach:
- **DTO Level**: Input format validation (email format, required fields)
- **Service Level**: Business rule validation (capacity, availability)
- **Entity Level**: Data integrity constraints (database constraints)

### Challenge 2: Circular Dependencies
**Problem**: DTO conversion between entities created circular references.

**Solution**: Used `DtoConverter` utility class to handle all DTO conversions, breaking circular dependencies and centralizing conversion logic.

### Challenge 3: Testing Complex Business Logic
**Problem**: How to test reservation conflicts and availability checking.

**Solution**: Implemented comprehensive unit tests with:
- Mock dependencies using Mockito
- Test various scenarios (conflicts, capacity limits, time validations)
- Integration tests for repository queries

