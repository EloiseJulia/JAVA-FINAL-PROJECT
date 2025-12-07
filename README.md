# Restaurant Reservation System API

## Author

- **Name**: Wade
- **ID**:2023903989

## Project Overview

This is a complete Restaurant Reservation System built with Spring Boot, implementing a real-world scenario similar to OpenTable or TheFork. The system allows customers to browse restaurants, check table availability, make reservations, and manage their booking history.

Unlike a simple CRUD application, this system enforces strict **business logic** to ensure data integrity, such as preventing double-bookings, validating table capacities, and respecting restaurant opening hours.

## Technologies Used

- **Java 21**
- **Spring Boot 3.x** (Web, Data JPA, Validation)
- **H2 Database** (In-memory for development)
- **Maven** for build automation
- **Jakarta Bean Validation** (Input validation)
- **VSCode REST Client** (For API testing)

## Key Features Implemented

### ✅ Core Features (Required)

- **Restaurant Management**: View restaurants, manage table configurations, and operating hours.
- **Customer Management**: Register and retrieve customer profiles.
- **Reservation Management**: Full lifecycle management (Create, Read, Cancel).
- **Availability Checking**: Real-time logic to detect conflicts before confirming a booking.

### ✅ Business Rules Enforced

1. **No Double-Booking**: A table cannot be reserved twice for overlapping time slots.
2. **Capacity Validation**: Number of guests must not exceed table capacity.
3. **Opening Hours**: Reservations are only allowed during restaurant operating hours.
4. **No Past Reservations**: Cannot book for dates/times in the past.
5. **Cancellation Rules**: Only strictly managed through API endpoints.

## How to Run the Application

### Prerequisites

- Java 21 or later
- Maven 3.6+

### Steps

1. **Clone the repository**

   ```
   git clone [repository-url]
   cd java-final-project/reservation-api
   ```

2. **Build and run the application**

   ```
   mvn clean spring-boot:run
   ```

3. **Access the application**

   - API Base URL: `http://localhost:8080`
   - H2 Database Console: `http://localhost:8080/h2-console`
     - Driver Class: `org.h2.Driver`
     - JDBC URL: `jdbc:h2:mem:restaurantdb`
     - Username: `sa`
     - Password: (leave empty)

## API Endpoints

### Restaurant Management

| **Method** | **Endpoint**            | **Description**                    | **Status Codes** |
| ---------- | ----------------------- | ---------------------------------- | ---------------- |
| `GET`      | `/api/restaurants`      | Get all restaurants                | 200 OK           |
| `GET`      | `/api/restaurants/{id}` | Get restaurant details with tables | 200, 404         |

### Customer Management

| **Method** | **Endpoint**          | **Description**         | **Status Codes**     |
| ---------- | --------------------- | ----------------------- | -------------------- |
| `POST`     | `/api/customers`      | Register a new customer | **201 Created**, 400 |
| `GET`      | `/api/customers/{id}` | Get customer details    | 200, 404             |

### Reservation Management

| **Method** | **Endpoint**             | **Description**          | **Status Codes**                       |
| ---------- | ------------------------ | ------------------------ | -------------------------------------- |
| `POST`     | `/api/reservations`      | Create a new reservation | **201 Created**, 400, **409 Conflict** |
| `GET`      | `/api/reservations/{id}` | Get reservation details  | 200, 404                               |
| `DELETE`   | `/api/reservations/{id}` | Cancel a reservation     | **204 No Content**, 404                |

## Sample API Requests

### Create a Reservation

```
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "restaurantId": 1,
  "customerId": 1,
  "reservationTime": "2026-12-31 18:00:00",
  "numberOfGuests": 2
}
```

## Project Structure

```
src/main/java/com/restaurant/
├── ReservationApiApplication.java    # Spring Boot entry point
├── controller/                       # REST Controllers (DTO handling)
│   ├── RestaurantController.java
│   ├── ReservationController.java
│   └── CustomerController.java
├── service/                          # Business Logic Layer
│   ├── RestaurantService.java
│   ├── ReservationService.java       # Core conflict logic
│   └── CustomerService.java
├── repository/                       # Data Access Layer (JPA)
│   ├── RestaurantRepository.java
│   ├── ReservationRepository.java
│   └── ...
├── model/                            # JPA Entities
│   ├── Restaurant.java
│   ├── TableEntity.java              # Renamed to avoid SQL conflict
│   ├── Reservation.java
│   └── Customer.java
├── dto/                              # Data Transfer Objects
│   ├── request/
│   └── response/
└── exception/                        # Custom Exception Handling
    ├── GlobalExceptionHandler.java
    ├── BusinessException.java        # For 409 Conflicts
    └── ResourceNotFoundException.java # For 404 Not Found
```