# Restaurant Reservation API

**Author** Camellia -- 2023902790
**

## Project Overview
This system simulates a real-world reservation process, allowing customers to browse restaurants, check availability, and make real-time reservations.

---

## Architecture & Design Decisions

This project strictly follows the **Layered Architecture** principle to ensure separation of concerns:

### 1. Layered Design
*   **Controller Layer (`controller`)**: Responsible only for handling HTTP requests and responses; contains no business logic.
*   **Service Layer (`service`)**: Core business logic layer. Responsible for rule validation (e.g., preventing double bookings, checking opening hours). All methods follow the Single Responsibility Principle, with code length strictly controlled under 25 lines.
*   **Repository Layer (`repository`)**: Responsible for data persistence. Contains custom JPQL queries to handle complex SQL logic (e.g., time slot conflict detection).

### 2. Key Design Decisions
*   **DTO Pattern (Data Transfer Object)**:
    *   Uses `ReservationRequest` and `ReservationResponse` to isolate internal database entities (`Entity`) from the external API.
    *   Prevents JSON Infinite Recursion issues.
*   **Global Exception Handling**:
    *   Uses `@RestControllerAdvice` and custom exceptions (`BusinessException`, `ConflictException`).
    *   Converts all errors (e.g., validation failures, resource not found) into standardized JSON formats (HTTP 400, 404, 409), providing frontend-friendly error messages.
*   **Data Model Optimization**:
    *   Uses `@JsonIgnore` to handle bidirectional associations (Restaurant<->Tables, Customer<->Reservations) to prevent infinite loops during serialization.

---

## Entity Relationship Diagram (E-R Diagram)

The following diagram illustrates the core data models and their relationships:

```mermaid
erDiagram
    %% 1. Customer
    Customer {
        Long id PK
        String firstName
        String lastName
        String email "Unique"
        String phoneNumber
    }

    %% 2. Restaurant
    Restaurant {
        Long id PK
        String name
        String address
        LocalTime openTime
        LocalTime closeTime
    }

    %% 3. Restaurant Table
    RestaurantTable {
        Long id PK
        Integer tableNumber
        Integer capacity
        Long restaurant_id FK
    }

    %% 4. Reservation
    Reservation {
        Long id PK
        LocalDateTime reservationTime
        Integer guestCount
        Enum status "PENDING, CONFIRMED, CANCELLED"
        Long customer_id FK
        Long table_id FK
    }

    %% Relationships
    Restaurant ||--o{ RestaurantTable : "has"
    Customer ||--o{ Reservation : "makes"
    RestaurantTable ||--o{ Reservation : "hosts"
```

---

## Project Structure

```text
src/main/java/com/restaurant/reservation_api
├── ReservationApiApplication.java    
├── config
│   └── DataSeeder.java               
├── controller                        
│   ├── CustomerController.java
│   ├── ReservationController.java
│   └── RestaurantController.java
├── dto                               
│   ├── ErrorResponse.java
│   ├── ReservationRequest.java
│   └── ReservationResponse.java
├── entity                            
│   ├── Customer.java
│   ├── Reservation.java
│   ├── ReservationStatus.java
│   ├── Restaurant.java
│   └── RestaurantTable.java
├── exception                        
│   ├── BusinessException.java
│   ├── ConflictException.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── repository                       
│   ├── CustomerRepository.java
│   ├── ReservationRepository.java
│   ├── RestaurantRepository.java
│   └── TableRepository.java
└── service                         
    ├── CustomerService.java
    ├── ReservationService.java
    └── RestaurantService.java
```

---

## How to Run

### 1. Start the Server
Run the Maven Wrapper in the project root directory:

```bash
./mvnw clean spring-boot:run
```

The server will start on port `8080`.
Upon startup, `DataSeeder` will automatically insert test data (restaurant, tables, and customer) into the H2 in-memory database.

### 2. API Testing
The project root directory contains the `api-tests.http` file. You can directly run the test cases within this file.

It includes:
*   Create Reservation (Happy Path)
*   Business Rule Validation (Past dates, capacity exceeded, double bookings, etc.)
*   Cancellation Flow

### 3. Database Console
Since an H2 in-memory database is used, you can access the database via browser:

*   **URL**: `http://localhost:8080/h2-console`
*   **JDBC URL**: `jdbc:h2:mem:appdb`
*   **User**: `sa`

---

## Functional Description

### 1. System Feature: Reservation Management (Core Feature)

#### **Feature: Create New Reservation**
*   **Input**: Frontend sends JSON data (including time, guest count, etc.).
*   **Entry Point**: `ReservationController`'s `createReservation()` receives the request and maps it to **`ReservationRequest` (DTO)**.
*   **Logic Processing**:
    1.  Calls `ReservationService.createReservation()`.
    2.  Internally calls `validateReservationTime()` to check opening hours.
    3.  Internally calls `findAvailableTable()` and `isTableFree()` to filter for empty tables.
*   **Conversion**: After a successful reservation, calls the `mapToResponse()` helper method to convert the database entity **`Reservation`** into **`ReservationResponse` (DTO)**.
*   **Output**: Returns HTTP 201 status code and the converted DTO JSON data.

#### **Feature: Cancel Reservation**
*   **Input**: Frontend sends Reservation ID (DELETE request).
*   **Entry Point**: `ReservationController`'s `cancelReservation()`.
*   **Logic Processing**:
    1.  Calls `ReservationService.cancelReservation()`.
    2.  Checks if the time is in the past and checks the current status (cannot cancel if already cancelled).
    3.  Calls `ReservationRepository.save()` to update the status to `CANCELLED`.
*   **Output**: Returns HTTP 204 No Content (returns success status only, no body).

---

### 2. System Feature: Customer Management

#### **Feature: Register New Customer**
*   **Input**: Frontend sends Customer JSON data.
*   **Entry Point**: `CustomerController`'s `register()`.
*   **Logic Processing**: Calls `CustomerService.registerCustomer()` -> Calls `CustomerRepository.save()` to write to the database.
*   **Output**: Returns the saved `Customer` entity JSON directly.

#### **Feature: View Customer Profile**
*   **Input**: Frontend sends Customer ID.
*   **Entry Point**: `CustomerController`'s `getProfile()`.
*   **Logic Processing**: Calls `CustomerService.getCustomer()` -> Calls `CustomerRepository.findById()`.
*   **Filtering**: Uses the **`@JsonIgnore`** annotation in entity classes to automatically cut off the infinite loop nesting with reservation records.
*   **Output**: Returns `Customer` entity JSON.

---

### 3. System Feature: Restaurant Management

#### **Feature: View Restaurant Details**
*   **Input**: Frontend sends Restaurant ID.
*   **Entry Point**: `RestaurantController`'s `getDetails()`.
*   **Logic Processing**: Calls `RestaurantService.getRestaurant()` -> Calls `RestaurantRepository.findById()`.
*   **Cascading Query**: Due to JPA associations, it automatically fetches the belonging `tables` list.
*   **Output**: Returns `Restaurant` entity JSON including table information.