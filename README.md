# Restaurant Reservation System API

Final Exam Project
Course: Java Programming (OOP) - Spring Boot

---

## Author

* Name: [John]
* Student ID: [2023902040]

---

## Technical Stack

* Language: Java 21
* Framework: Spring Boot 3.5.9
* Database: H2 In-Memory Database (Development)
* Persistence: Spring Data JPA
* Validation: Hibernate Validator
* Build Tool: Maven

---
## Project Structure

restaurant-api
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── restaurant
│   │   │           └── restaurant_api
│   │   │               ├── controller               # API controller (REST Endpoints)
│   │   │               │   ├── CustomerController.java
│   │   │               │   ├── ReservationController.java
│   │   │               │   ├── RestaurantController.java
│   │   │               │   └── TableController.java
│   │   │               ├── dto                      # data transfer object
│   │   │               │   ├── request              # request parameter encapsulation
│   │   │               │   │   ├── CreateCustomerRequest.java
│   │   │               │   │   ├── CreateReservationRequest.java
│   │   │               │   │   ├── CreateRestaurantRequest.java
│   │   │               │   │   └── CreateTableRequest.java
│   │   │               │   └── response             # response data encapsulation
│   │   │               │       ├── CustomerResponse.java
│   │   │               │       ├── ReservationResponse.java
│   │   │               │       ├── RestaurantResponse.java
│   │   │               │       └── TableResponse.java
│   │   │               ├── exception                # global error deal
│   │   │               │   ├── BusinessException.java
│   │   │               │   ├── ConflictException.java
│   │   │               │   ├── GlobalExceptionHandler.java
│   │   │               │   └── NotFoundException.java
│   │   │               ├── model                    # JPA entity (Database Entities)
│   │   │               │   ├── Customer.java
│   │   │               │   ├── DiningTable.java
│   │   │               │   ├── Reservation.java
│   │   │               │   ├── ReservationStatus.java
│   │   │               │   └── Restaurant.java
│   │   │               ├── repository               # (DAO)
│   │   │               │   ├── CustomerRepository.java
│   │   │               │   ├── ReservationRepository.java
│   │   │               │   ├── RestaurantRepository.java
│   │   │               │   └── TableRepository.java
│   │   │               ├── service                  # business logic layer
│   │   │               │   ├── CustomerService.java
│   │   │               │   ├── ReservationService.java
│   │   │               │   ├── RestaurantService.java
│   │   │               │   └── TableService.java
│   │   │               └── RestaurantApiApplication.java  # start
│   │   └── resources
│   │       ├── application.properties       
│   │       └── data.sql                     # H2 database
│   └── test                                 
│       └── java
│           └── com
│               └── restaurant
│                   └── restaurant_api
│                       └── RestaurantApiApplicationTests.java
├── api-test.http                            # IntelliJ HTTP Client test script**
├── RestaurantAPI.postman_collection.json    # Postman test gathering
├── HELP.md
├── mvnw
├── mvnw.cmd
└── pom.xml                                  # Maven configuration

## Project Description

This project implements a RESTful API for a restaurant reservation system. It allows users to manage restaurants, customers, tables, and reservations. The system enforces strict business rules to prevent double-booking, over-capacity bookings, and invalid reservation times (e.g., past dates or outside opening hours).

## Key Features

1. Restaurant Management: Supports opening and closing times, including cross-midnight operations (e.g., 18:00 to 03:00).
2. Conflict Detection: Utilizes custom JPQL queries to detect time-slot conflicts at the database level, ensuring data consistency.
3. Capacity Validation: Automatically checks if the party size exceeds the table capacity.
4. Customer Registration: Ensures email uniqueness for all customers.
5. Error Handling: Centralized exception handling returning standardized HTTP 400, 404, and 409 responses.

---

## How to Run

1. Clone the repository:

2. Navigate to the project directory:
   cd restaurant-api

3. Run the application using the Maven wrapper:
   mvn spring-boot:run

The API will start at: http://localhost:8080/api

---

## Database Access (H2 Console)

This project uses an in-memory H2 database. You can access the database console directly from your browser to verify data or execute SQL queries.

* Console URL: http://localhost:8080/h2-console
* Driver Class: org.h2.Driver
* JDBC URL: jdbc:h2:mem:restaurantdb
* User Name: sa
* Password: (leave empty)

Note: The database is re-initialized with sample data (from data.sql) every time the application restarts.

---

## Testing

A generic HTTP test file is included in the project for easy testing with the VSCode REST Client extension.

* File: api-tests.http
* Usage: Open the file and click "Send Request" above each test case.


Alternatively, you can use the provided Postman collection: `RestaurantAPI.postman_collection.json`.

---

## API Endpoints

### 1. Restaurants
* GET /api/restaurants - List all restaurants
* GET /api/restaurants/{id} - Get restaurant details
* GET /api/restaurants/{id}/tables - Get all tables for a specific restaurant

### 2. Reservations
* GET /api/reservations - List all reservations
* GET /api/reservations/{id} - Get reservation details
* POST /api/reservations - Create a new reservation
* PUT /api/reservations/{id}/cancel - Cancel a reservation

Example Payload for Creating Reservation:
{
  "customerId": 1,
  "tableId": 1,
  "reservationTime": "2026-12-10T19:00:00",
  "numberOfGuests": 2
}

### 3. Customers
* GET /api/customers - List all customers
* POST /api/customers - Register a new customer

---

## Design Decisions

### Architecture
The project follows a standard layered architecture (Controller -> Service -> Repository) to maintain separation of concerns. Data Transfer Objects (DTOs) are used for all API inputs and outputs to decouple the internal database entities from the external API contract.

### Conflict Detection Strategy
To handle concurrency and improve performance, reservation conflict checks are performed directly in the database using a custom JPQL query in `ReservationRepository`. This avoids fetching all reservation records into memory and prevents race conditions better than application-level checks.

### Cross-Midnight Logic
The `ReservationService` includes specific logic to handle restaurants that close after midnight (e.g., closing at 03:00). It validates reservation times by splitting the allowable window into two segments (Opening to 23:59 and 00:00 to Closing).

---

## Challenges and Solutions

1. N+1 Select Problem:
   Fetching reservations initially caused excessive database queries for associated Customer and Table entities. This was mitigated by optimizing the entity relationships and loading strategies.

2. Concurrency Control:
   Preventing double-booking required more than just Java logic. Implementing the conflict check at the database query level ensures that overlapping reservations are detected efficiently even under load.

3. Input Validation:
   Standard 400 Bad Request errors are often vague. A GlobalExceptionHandler was implemented to capture validation errors and return precise messages to the client (e.g., identifying exactly which field failed validation).