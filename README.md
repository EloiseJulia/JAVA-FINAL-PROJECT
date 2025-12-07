# Restaurant Reservation System API 🍽️

> **Final Project for Java Programming (OOP)**
>
>   - **Student Name:** Leo
>   - **Student ID:** 2023905932

A professional-grade RESTful API built with Spring Boot 3 and Java 21. This system manages restaurant tables, handles reservations with strict conflict detection, and allows customers to review their dining experiences.

-----

## 🌟 Achieved Bonus Features (Extra Credit)

I have implemented **ALL** suggested bonus features and advanced architectural patterns:

### 1\. ✅ JWT Authentication & Security

  - **Stateless Authentication:** Implemented using JWT (JSON Web Tokens).
  - **Role-Based Access Control (RBAC):**
      - **ADMIN:** Can create restaurants, manage tables, and update reservation statuses.
      - **USER:** Can register, login, make reservations, and write reviews.
  - **Security Chain:** Custom `JwtRequestFilter` and `AuthenticationEntryPoint` handling 401/403 errors correctly.

### 2\. ✅ Review System

  - Customers can rate restaurants (1-5 stars) and leave comments.
  - **Strict Logic:** Reviews are only allowed for reservations with `COMPLETED` status.
  - **Performance Optimization:** The `Review` entity creates a direct link to `Restaurant` (denormalization) to allow efficient average rating calculation without complex joins.

### 3\. ✅ Advanced Unit Testing (JUnit 5 + Mockito)

  - Comprehensive unit tests for the Service layer.
  - Uses `Mockito` to isolate dependencies.
  - Covers success scenarios, business exceptions, and edge cases.

### 4\. ✅ Swagger / OpenAPI Documentation

  - Fully integrated API documentation available at `/swagger-ui/index.html`.

### 5\. 🚀 Advanced Concurrency Control (Custom Feature)

  - Implemented **Pessimistic Locking** (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) in the Repository layer.
  - This prevents **Race Conditions** (Double Booking) when two users try to book the same table at the exact same millisecond.

-----

## 🛠️ Tech Stack

  - **Language:** Java 21
  - **Framework:** Spring Boot 3.x
  - **Database:** H2 In-Memory Database
  - **Persistence:** Spring Data JPA
  - **Security:** Spring Security + JWT
  - **Validation:** Hibernate Validator (Bean Validation)
  - **Documentation:** SpringDoc OpenAPI (Swagger UI)

-----

## 🚀 How to Run

1.  **Clone the repository**

    ```bash
    git clone -b 2023905932 [https://gitee.com/professor_baptiste/java-final-project.git](https://gitee.com/professor_baptiste/java-final-project.git)
    cd java-final-project
    ```

2.  **Run the Application**
    Make sure you have JDK 21 and Maven installed.
    ```bash
    mvn spring-boot:run
    ```

3.  **Access the System**

      - Server runs on: `http://localhost:8080`
      - Swagger UI: `http://localhost:8080/swagger-ui/index.html`

4.  **Pre-loaded Data (DataLoader)**
    The system automatically creates a default restaurant and an admin user on startup:

      - **Admin Email:** `john@test.com`
      - **Password:** `password123`

-----

## 📡 API Endpoints Overview

### 🔐 Authentication

| Method | Endpoint | Description | Access |
|:---|:---|:---|:---|
| `POST` | `/api/auth/login` | Login to receive JWT Token | Public |

### 👤 Customers

| Method | Endpoint | Description | Access |
|:---|:---|:---|:---|
| `POST` | `/api/customers` | Register a new customer | Public |
| `GET` | `/api/customers/{id}` | Get customer profile | User/Admin |
| `GET` | `/api/customers/{id}/reservations` | Get customer booking history | User/Admin |

### 🍽️ Restaurants

| Method | Endpoint | Description | Access |
|:---|:---|:---|:---|
| `GET` | `/api/restaurants` | List all restaurants (with ratings) | Public |
| `GET` | `/api/restaurants/{id}` | Get details & tables | Public |
| `GET` | `/api/restaurants/{id}/availability` | Check available tables | Public |
| `POST` | `/api/restaurants` | Create a new restaurant | **Admin Only** |

### 📅 Reservations

| Method | Endpoint | Description | Access |
|:---|:---|:---|:---|
| `POST` | `/api/reservations` | Make a new reservation | User |
| `GET` | `/api/reservations/{id}` | View reservation details | User/Admin |
| `DELETE`| `/api/reservations/{id}` | Cancel a reservation | User/Admin |
| `PUT` | `/api/reservations/{id}/status` | Update status (PENDING -\> CONFIRMED...) | **Admin Only** |

### ⭐ Reviews

| Method | Endpoint | Description | Access |
|:---|:---|:---|:---|
| `POST` | `/api/reviews` | Submit a review (Completed bookings only) | User |
| `GET` | `/api/reviews/restaurant/{id}` | Get reviews for a restaurant | Public |

-----

## 🏗️ Architecture & Design Decisions

### 1\. Clean Architecture

I strictly followed the **Controller -\> Service -\> Repository** pattern.

  - **Entities** are never exposed to the client.
  - **DTOs (Java Records)** are used for all Inputs (Requests) and Outputs (Responses) to ensure data immutability and API stability.

### 2\. Business Rules Enforcement

The `ReservationService` enforces strict rules:

  - **No Double Booking:** Checks strict time overlaps using JPQL.
  - **Capacity Check:** Guests count cannot exceed table capacity (Returns `400 Bad Request`).
  - **Operating Hours:** Reservations must fit within the restaurant's opening/closing times.
  - **State Machine:** Validates status transitions (e.g., cannot cancel an already completed reservation).

### 3\. Availability Logic

Availability is checked dynamically. When a user queries availability:

1.  System calculates the requested time window (`Start Time` to `Start Time + Dining Duration`).
2.  It queries the database for any reservations overlapping this specific window.
3.  It filters out booked tables and returns only the free ones.

### 4\. Error Handling

A `GlobalExceptionHandler` manages all exceptions, returning clean JSON errors with appropriate HTTP Status Codes:

  - `400 Bad Request`: Validation errors (e.g., past date, capacity exceeded).
  - `401 Unauthorized`: Invalid/Missing JWT token.
  - `403 Forbidden`: Insufficient permissions (e.g., User trying to create Restaurant).
  - `404 Not Found`: Resource does not exist.
  - `409 Conflict`: Business logic violation (e.g., double booking).

### 5. Decoupled Validation Strategy (Entity vs. DTO)

I made a deliberate design decision regarding date validation:

-   **DTO Level (`CreateReservationRequest`):** Uses `@Future` to strictly prevent users from booking dates in the past via the API.
-   **Entity Level (`Reservation`):** Does **NOT** use `@Future`.
    -   *Reason:* This allows the database to store historical data (past reservations). If `@Future` were present on the Entity, the system would throw errors when updating the status of a reservation that was booked yesterday but is now being marked as `COMPLETED`. This decoupling ensures API security while maintaining data integrity for historical records.

-----

## 🧪 Testing

The project includes comprehensive unit testing:

**JUnit 5 Unit Tests:** Located in `src/test/java`, covering Service layer logic with Mockito.