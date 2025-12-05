# 🍽️ Restaurant Reservation API

   

## 👤 Author Information

  * **Name:** [YOUR NAME]
  * **Student ID:** [YOUR STUDENT ID]
  * **Course:** Java Programming (OOP) - Spring Boot
  * **Instructor:** Prof. Baptiste Dupuis

-----

## 📖 Project Overview

This project is a production-ready RESTful API designed to manage restaurant reservations. [cite_start]It simulates a real-world scenario similar to platforms like *OpenTable* or *TheFork*[cite: 4]. The system allows customers to browse restaurants, check real-time table availability, register accounts, and manage bookings.

[cite_start]The architecture strictly adheres to **Clean Code principles**[cite: 17], ensuring separation of concerns, strict input validation, and robust exception handling.

-----

## 🏗️ Project Structure

[cite_start]The project follows a standard Maven directory layout with a strict Layered Architecture (Controller → Service → Repository)[cite: 17].

```text
java-final-project/
├─ src/main/java/com/restaurant/
│   ├─ ReservationApiApplication.java          ← Main Entry Point
│   ├─ config/
[cite_start]│   │   └─ GlobalExceptionHandler.java         ← Centralized Error Handling [cite: 63]
│   ├─ controller/                             ← API Layer (HTTP handling)
│   │   ├─ CustomerController.java
│   │   ├─ RestaurantController.java
│   │   └─ ReservationController.java
[cite_start]│   ├─ dto/                                    ← Data Transfer Objects [cite: 62]
│   │   ├─ request/  (CreateReservationRequest, etc.)
│   │   └─ response/ (ReservationResponse, etc.)
[cite_start]│   ├─ entity/                                 ← JPA Entities [cite: 12]
│   │   ├─ Customer.java
│   │   ├─ Restaurant.java
│   │   ├─ DiningTable.java
│   │   └─ Reservation.java
[cite_start]│   ├─ exception/                              ← Custom Business Exceptions [cite: 58]
│   ├─ repository/                             ← Data Access Layer (Spring Data JPA)
│   ├─ service/                                ← Business Logic Layer
│   │   ├─ AvailabilityService.java            ← Smart Slot Calculation
│   │   └─ ReservationService.java             ← Conflict Detection Logic
│   └─ util/
│       └─ TimeSlotUtils.java                  ← Time manipulation utilities
├─ src/main/resources/
[cite_start]│   ├─ application.properties                  ← H2 & Server Config [cite: 76]
│   └─ data.sql                                ← Initial Data Seeding
[cite_start]├─ api-tests.http                              ← Comprehensive REST Client Tests [cite: 20]
└─ README.md
```

-----

## 🎨 Architecture & Design Decisions

### 1\. Layered Architecture

  * **Controller Layer:** Handles HTTP requests and converts DTOs. No business logic exists here.
  * **Service Layer:** Contains the core business logic, including transaction management (`@Transactional`) and validation rules.
  * **Repository Layer:** Handles database interactions using Spring Data JPA.
  * **DTO Pattern:** Entities (`@Entity`) are never exposed directly to the client. [cite_start]Request and Response DTOs are used to decouple the API contract from the database schema[cite: 16, 27].

### 2\. Conflict Detection Strategy (No Double-Booking)

[cite_start]To strictly enforce the **"No Double Booking"** rule [cite: 10][cite_start], I implemented a custom conflict detection algorithm in `ReservationRepository` using JPQL[cite: 60].

  * **Logic:** A table is considered "booked" if an active reservation (Status: `PENDING` or `CONFIRMED`) exists where the time intervals overlap.
  * **Query logic:** `(start1 < end2) && (end1 > start2)`.

### 3\. Availability Checking

The `AvailabilityService` calculates open time slots dynamically to avoid the "N+1 Select Problem":

1.  Fetches **all** reservations for a specific restaurant/date in a single query.
2.  Generates 30-minute time slots in memory.
3.  Filters out tables that do not have enough capacity or are blocked by existing reservations.

### 4\. Global Error Handling

[cite_start]A `@RestControllerAdvice` component (`GlobalExceptionHandler`) intercepts all exceptions to ensure a consistent JSON error response format[cite: 63].

  * **400 Bad Request:** Validation errors or Logic violations (e.g., Past Date).
  * **404 Not Found:** Resources (ID) not found.
  * **409 Conflict:** Double booking attempts or Unique constraint violations.

-----

## 🛡️ Business Rules Enforced

[cite_start]The API strictly enforces the following rules as required by the specifications[cite: 10]:

1.  ✅ **No Double Booking:** A table cannot be reserved twice for the same time slot.
2.  ✅ **Capacity Check:** The number of guests (`partySize`) must not exceed the table's capacity.
3.  ✅ **Opening Hours:** Reservations are rejected if they fall outside the restaurant's opening/closing times.
4.  ✅ **No Past Reservations:** Bookings cannot be made for past dates or times.
5.  ✅ **Cancellation Policy:** Only `PENDING` or `CONFIRMED` reservations can be cancelled.
6.  [cite_start]✅ **Unique Email:** Customers cannot register with an email that is already in use[cite: 56].

-----

## 🔌 API Endpoints

### 🍽️ Restaurant Management

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/restaurants` | [cite_start]Retrieve a list of all restaurants[cite: 8]. |
| `GET` | `/api/restaurants/{id}` | [cite_start]Get details of a restaurant including its tables[cite: 8]. |
| `GET` | `/api/restaurants/{id}/availability` | [cite_start]Check available slots for a date & party size[cite: 8]. |

### 👤 Customer Management

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/customers` | [cite_start]Register a new customer profile[cite: 10]. |
| `GET` | `/api/customers/{id}` | [cite_start]Retrieve customer details[cite: 10]. |
| `GET` | `/api/customers/{id}/reservations` | [cite_start]View a customer's reservation history[cite: 9]. |

### 📅 Reservation Management

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/reservations` | [cite_start]Create a new reservation (triggers validation)[cite: 9]. |
| `DELETE` | `/api/reservations/{id}` | [cite_start]Cancel an existing reservation[cite: 9]. |

-----

## 🚀 How to Run

### Prerequisites

  * **Java 21** installed.
  * **Git** installed.

### Steps

1.  **Clone the Repository:**

    ```bash
    git clone [your-repo-url]
    cd java-final-project
    ```

2.  **Run the Application:**
    Use the included Maven Wrapper (no manual Maven installation needed):

      * **Windows:**
        ```powershell
        .\mvnw.cmd spring-boot:run
        ```
      * **Mac/Linux:**
        ```bash
        ./mvnw spring-boot:run
        ```

3.  **Access the System:**

      * **API Base URL:** `http://localhost:8080/api`
      * [cite_start]**H2 Database Console:** `http://localhost:8080/h2-console` [cite: 76]
          * **JDBC URL:** `jdbc:h2:mem:restaurantdb`
          * **User:** `sa`
          * **Password:** (leave empty)

-----

## 🧪 Testing

[cite_start]The project includes a comprehensive `api-tests.http` file for testing via VS Code REST Client[cite: 20].

**Scenarios Covered:**

  * **Happy Path:** Successful Customer Registration, Restaurant Listing, Reservation Creation.
  * **Edge Cases:** Boundary testing for capacity.
  * **Error Scenarios:**
      * Attempting to book a table that is already taken (**409 Conflict**).
      * Attempting to book a date in the past (**400 Bad Request**).
      * Attempting to book outside operating hours (**400 Bad Request**).
      * Input validation failures (Missing fields, negative numbers) (**400 Bad Request**).

-----

## 📋 Technical Stack

  * [cite_start]**Language:** Java 21 [cite: 17]
  * [cite_start]**Framework:** Spring Boot 3.5.8 [cite: 17]
  * [cite_start]**Database:** H2 In-Memory Database [cite: 17]
  * [cite_start]**Persistence:** Spring Data JPA [cite: 17]
  * [cite_start]**Validation:** Jakarta Bean Validation [cite: 17]
  * **Tools:** Maven, Lombok

-----

