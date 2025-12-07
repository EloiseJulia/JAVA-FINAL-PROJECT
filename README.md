# Restaurant Reservation System Backend API
## Author: Eve    Student ID: 2023902043

## Ⅰ. Project Overview
- This project is a RESTful API for a restaurant reservation system backend developed based on Spring Boot. It is mainly used to implement the full-process management of restaurants, customers, and table reservations. The project adopts a layered architecture design, combines JPA for data persistence, and uses the H2 in-memory database to simplify development and testing. Meanwhile, it implements comprehensive parameter verification, exception handling, and transaction management to meet the core needs of daily reservation business in restaurants.

## Ⅱ. Core Functions
### 1. Restaurant Management Module
- Support adding, querying, modifying, and deleting basic restaurant information (name, address, phone number, business hours)
Associate and manage restaurant table information (table number, capacity), ensuring the uniqueness of restaurant names and table numbers in the system
- Provide interfaces for querying single restaurant details and all restaurant lists

### 2. Customer Management Module
- Implement addition, deletion, modification, and query of customer information (name, phone number, email)
- Verify the uniqueness of customer emails and phone numbers to avoid duplicate registration
- Support querying single customer details and all customer lists

### 3. Reservation Management Module (Core)
- Reservation creation: multiple validations to ensure reservation legality
- Reservation time cannot be in the past
- Table capacity must match the number of guests
- Reservation time period must be within the restaurant's business hours
- Only one valid reservation is supported for the same table in the same time period (default reservation duration is 2 hours)
- Reservation query: support query by reservation ID and query all reservations of a specified customer by customer ID
- Reservation status management: support confirming, canceling, and completing reservations, and verify the legality of status transition

### 4. General Functions
- Global exception handling: uniformly handle exceptions such as non-existent resources, data conflicts, and illegal parameters
- Parameter verification: validate the legality of all input parameters
- Transaction management: ensure data consistency of core businesses (such as reservation creation)
- DTO layering: separate data transfer objects from entity objects to reduce coupling

### Ⅲ. Technology Stack
Development Framework: Spring Boot 2.x
Data Persistence: Spring Data JPA
Database: H2 In-memory Database
Interface Style: RESTful API
Exception Handling: Global Exception Handler

## Ⅳ.  Core Class Description and Association Relationships
### 1. Entity Classes
- Restaurant: Restaurant entity, stores basic restaurant information, and is associated with multiple Table (dining tables)
- Table: Dining table entity, includes table number and capacity, with a foreign key associated with the belonging Restaurant
- Customer: Customer entity, stores customer name, phone number, email and other information
- Reservation: Reservation entity, associated with Customer (reserver) and Table (reserved table), including reservation time, number of guests, status and other fields

#### Association Relationships:
- Restaurant One-to-Many Table (one restaurant has multiple dining tables)
- Customer One-to-Many Reservation (one customer can create multiple reservations)
- Table One-to-Many Reservation (one dining table can be reserved multiple times, and business logic is required to avoid time period conflicts)

### 2. Data Transfer Objects (DTO)
RestaurantDTO/TableDTO/CustomerDTO/ReservationDTO: Used for interface input and output parameters, avoiding direct exposure of entity class fields and simplifying data transmission

### 3. Controllers
- RestaurantController: Handles restaurant-related interface requests (GET/POST/PUT/DELETE)
- CustomerController: Handles customer-related interface requests
- ReservationController: Handles reservation-related interface requests
- Responsibility: Receive front-end request parameters, call Service layer methods, and return responses in a unified format

### 4. Service Layer
- RestaurantService/CustomerService/ReservationService: Core business logic implementation layer
- Responsibility: Encapsulate business logic (such as reservation verification, status transition), call Repository layer to operate the database, and handle transactions

### 5. Repository Layer
RestaurantRepository/CustomerRepository/ReservationRepository/TableRepository: Inherit JpaRepository, provide basic CRUD operations, and support custom query methods

### 6. Exception Handling Class
GlobalExceptionHandler: Global exception handler, captures runtime exceptions (such as non-existent resources, failed parameter verification) and returns friendly error information

### 7. Enum Class
ReservationStatus: Reservation status enumeration (Pending Confirmation, Confirmed, Cancelled, Completed), standardizing reservation status transition

## Ⅴ.Usage Instructions
### 1. Environment Preparation
JDK 8, Maven 3.6, IDE

### 2. Project Running
Clone the project to local. Open IDE, import the Maven project, and wait for dependency download to complete. Run the main startup class (RestaurantReservationApplication) directly
H2 database console access address: http://localhost:8080/h2-console (configuration see application.properties)

### 3. Interface Call Examples
(1) Create a Restaurant
Request Method: POST
Request URL: /api/restaurants
Request Body(example):

```json
{
  "name": "Test Restaurant",
  "address": "Test Address",
  "phone": "12345678901",
  "businessHours": "09:00-21:00",
  "tables": [
    {"tableNumber": "01", "capacity": 4},
    {"tableNumber": "02", "capacity": 6}
  ]
}
```

(2) Create a Reservation
Request Method: POST
Request URL: /api/reservations
Request Body(example):

```json
{
  "customerId": 1,
  "tableId": 1,
  "reservationTime": "2025-12-10T18:00:00",
  "guestCount": 4
}
```