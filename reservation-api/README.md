# Restaurant Reservation API 🍽️

A RESTful API for managing restaurant reservations built with Spring Boot.

## Author

- **Name:** Harrison
- **Student ID:** 2023901708

## Project Description

This is a Restaurant Reservation System API that allows customers to browse restaurants, check availability, and make reservations online. Restaurant owners can manage their tables and track bookings.

### Features

- **Restaurant Management** - View restaurants and their tables
- **Reservation System** - Create, view, cancel, confirm, and complete reservations
- **Availability Checking** - Check available time slots for any date
- **Customer Management** - Register and manage customer profiles
- **Business Rules Enforcement** - No double-booking, capacity validation, opening hours check

## Technology Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Spring Validation**
- **JUnit 5 & Mockito** (for testing)

## How to Run

### Prerequisites

- Java 21 or higher
- Maven 3.6+

### Steps

1. Clone the repository
```bash
git clone [repository-url]
cd java-final-project/reservation-api
```

2. Build the project
```bash
mvn clean install
```

3. Run the application
```bash
mvn spring-boot:run
```

4. Access the API at: http://localhost:8080

5. Access H2 Console at: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:restaurantdb`
   - Username: `sa`
   - Password: (empty)

## API Endpoints

### Restaurants

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants` | Get all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant details with tables |
| POST | `/api/restaurants` | Create a new restaurant |
| GET | `/api/restaurants/{id}/tables` | Get all tables for a restaurant |
| POST | `/api/restaurants/{id}/tables` | Add a table to a restaurant |
| GET | `/api/restaurants/{id}/availability?date=YYYY-MM-DD` | Check availability |
| GET | `/api/restaurants/{id}/availability?date=YYYY-MM-DD&partySize=N` | Check availability for party size |

### Reservations

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reservations` | Create a new reservation |
| GET | `/api/reservations/{id}` | Get reservation details |
| POST | `/api/reservations/{id}/cancel` | Cancel a reservation |
| POST | `/api/reservations/{id}/confirm` | Confirm a reservation |
| POST | `/api/reservations/{id}/complete` | Mark reservation as completed |
| GET | `/api/reservations/restaurant/{id}?date=YYYY-MM-DD` | Get reservations by restaurant and date |

### Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/customers` | Get all customers |
| GET | `/api/customers/{id}` | Get customer profile |
| POST | `/api/customers` | Register a new customer |
| GET | `/api/customers/{id}/reservations` | Get customer's reservation history |

## Request/Response Examples

### Create Reservation

**Request:**
```json
POST /api/reservations
{
  "customerId": 1,
  "tableId": 1,
  "reservationDate": "2025-12-10",
  "reservationTime": "18:00",
  "numberOfGuests": 2,
  "specialRequests": "Window seat preferred"
}
```

**Response:**
```json
{
  "id": 1,
  "reservationDate": "2025-12-10",
  "reservationTime": "18:00:00",
  "endTime": "20:00:00",
  "numberOfGuests": 2,
  "status": "PENDING",
  "specialRequests": "Window seat preferred",
  "customerId": 1,
  "customerName": "John Smith",
  "tableId": 1,
  "tableNumber": "T01",
  "restaurantId": 1,
  "restaurantName": "Bella Italia"
}
```

## Business Rules

1. **No Double-Booking** - A table cannot be reserved twice for the same time slot
2. **Capacity Check** - Number of guests must not exceed table capacity
3. **Opening Hours** - Reservations only during restaurant operating hours
4. **No Past Reservations** - Cannot book for dates/times in the past
5. **Cancellation Rules** - Can only cancel PENDING or CONFIRMED reservations

## Reservation Status Flow

```
    ┌─────────────┐
    │   PENDING   │
    └──────┬──────┘
           │
   ┌───────┴───────┐
   ▼               ▼
┌─────────────┐  ┌─────────────┐
│  CONFIRMED  │  │  CANCELLED  │
└──────┬──────┘  └─────────────┘
       │
       ▼
┌─────────────┐
│  COMPLETED  │
└─────────────┘
```

## Design Decisions

### Entity Design

1. **Restaurant** - Core entity with name, address, phone, description, and operating hours
2. **RestaurantTable** - Named to avoid SQL keyword conflict; belongs to one restaurant
3. **Customer** - Stores contact information for reservations
4. **Reservation** - Links customer to table with date, time, and status

### Time Slot System

- Each reservation is for a 2-hour time slot
- Available slots are generated based on restaurant opening/closing hours
- Availability checking filters out already-booked slots

### Architecture

- **Controller Layer** - HTTP request handling only
- **Service Layer** - All business logic and validations
- **Repository Layer** - Data access via Spring Data JPA
- **DTO Pattern** - Entities never exposed directly to API

## Project Structure

```
src/main/java/com/restaurant/
├── controller/
│   ├── RestaurantController.java
│   ├── ReservationController.java
│   └── CustomerController.java
├── service/
│   ├── RestaurantService.java
│   ├── ReservationService.java
│   ├── CustomerService.java
│   └── AvailabilityService.java
├── repository/
│   ├── RestaurantRepository.java
│   ├── RestaurantTableRepository.java
│   ├── CustomerRepository.java
│   └── ReservationRepository.java
├── model/
│   ├── Restaurant.java
│   ├── RestaurantTable.java
│   ├── Customer.java
│   ├── Reservation.java
│   └── ReservationStatus.java
├── dto/
│   ├── request/
│   │   ├── CreateRestaurantRequest.java
│   │   ├── CreateTableRequest.java
│   │   ├── CreateCustomerRequest.java
│   │   └── CreateReservationRequest.java
│   └── response/
│       ├── RestaurantResponse.java
│       ├── TableResponse.java
│       ├── CustomerResponse.java
│       ├── ReservationResponse.java
│       ├── AvailabilityResponse.java
│       └── ErrorResponse.java
├── exception/
│   ├── BusinessException.java
│   ├── ResourceNotFoundException.java
│   ├── ConflictException.java
│   ├── ValidationException.java
│   └── GlobalExceptionHandler.java
├── config/
│   └── DataInitializer.java
└── ReservationApiApplication.java
```

## Running Tests

```bash
# Run all tests
mvn test

# Run with coverage report
mvn test jacoco:report
```

## API Testing

Use the `api-tests.http` file with VS Code REST Client or IntelliJ HTTP Client to test all endpoints.

## Challenges & Solutions

1. **Double-Booking Prevention**
   - Solution: Query for existing active reservations before creating new ones
   - Used custom JPQL queries in repository

2. **Time Slot Availability**
   - Solution: Generate slots based on opening hours and filter out booked ones
   - Separate AvailabilityService for clean separation of concerns

3. **Entity Relationships**
   - Solution: Careful use of JPA annotations (@ManyToOne, @OneToMany)
   - Lazy loading to prevent N+1 queries

## Sample Data

The application initializes with sample data on startup:
- 3 restaurants with multiple tables
- 3 customers

---

**Built for Java Programming (OOP) - Spring Boot Final Exam**
