# Restaurant Reservation API

## Author
- Name: daniels
- Student ID: 2023902045

## Project Description
A RESTful API for restaurant reservation management built with Spring Boot 3.x. Supports customer registration, restaurant management, table booking, and availability checking.

## Technology Stack
- Java 21
- Spring Boot 3.x
- Spring Data JPA
- H2 Database
- Maven

## How to Run

### 1. Clone and Navigate
```bash
git clone [your-repository-url]
cd java-final-project/reservation-api
2. Build and Run
bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
3. Access URLs
API Base URL: http://localhost:8080/api

H2 Console: http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:restaurantdb

Username: sa

Password: (empty)

API Endpoints
Restaurants
Method	Endpoint	Description
GET	/api/restaurants	Get all restaurants
GET	/api/restaurants/{id}	Get restaurant by ID
POST	/api/restaurants	Create new restaurant
PUT	/api/restaurants/{id}	Update restaurant
DELETE	/api/restaurants/{id}	Delete restaurant
Customers
Method	Endpoint	Description
GET	/api/customers	Get all customers
GET	/api/customers/{id}	Get customer by ID
POST	/api/customers	Create new customer
DELETE	/api/customers/{id}	Delete customer
Tables
Method	Endpoint	Description
GET	/api/restaurants/{restaurantId}/tables	Get restaurant tables
POST	/api/restaurants/{restaurantId}/tables	Add table to restaurant
PUT	/api/restaurants/{restaurantId}/tables/{tableId}	Update table
DELETE	/api/restaurants/{restaurantId}/tables/{tableId}	Delete table
Reservations
Method	Endpoint	Description
POST	/api/reservations	Create reservation
GET	/api/reservations/{id}	Get reservation by ID
PUT	/api/reservations/{id}	Update reservation
POST	/api/reservations/{id}/confirm	Confirm reservation
POST	/api/reservations/{id}/cancel	Cancel reservation
POST	/api/reservations/{id}/complete	Complete reservation
GET	/api/reservations/availability/{restaurantId}	Check availability
Testing the API
Using api-tests.http
The project includes api-tests.http file with 20+ test cases. Use IntelliJ IDEA HTTP Client or VSCODE REST Client to run them.

Sample Test Commands
bash
# Create a customer
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","email":"john@example.com"}'

# Get all restaurants
curl http://localhost:8080/api/restaurants

# Create a reservation
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{"reservationTime":"2024-12-25T19:00:00","numberOfGuests":4,"customerId":1,"restaurantId":1}'
Project Structure
text
src/main/java/com/restaurant/
├── controller/     # REST controllers
├── service/        # Business logic
├── repository/     # Data access
├── model/          # Entity classes
├── dto/            # Data transfer objects
├── exception/      # Custom exceptions
└── Application.java
Business Rules Implemented
✅ No double-booking (same table, same time)

✅ Capacity validation (guests ≤ table capacity)

✅ Opening hours respected

✅ No past reservations

✅ Valid status transitions (PENDING → CONFIRMED → COMPLETED)

Error Handling
400 Bad Request: Validation errors

404 Not Found: Resource not found

409 Conflict: Business rule violations (e.g., double-booking)

500 Internal Server Error: Server errors

Git Commits
Project developed with incremental commits:

Initial Spring Boot setup

Entity classes with JPA

Repository layer

Service layer with business logic

REST controllers

Exception handling

API testing

Documentation

Dependencies (pom.xml)
Spring Boot Starter Web

Spring Boot Starter Data JPA

H2 Database

Validation API

Spring Boot Starter Test