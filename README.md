# Restaurant Reservation API 🍽️

## 👤 Author

* **Name:** [LEO 周逸朗]  
* **Student ID:** [2023905934] 
*  **Course:** Java Programming (OOP) - Spring Boot

---

## 📋 Project Description

This is a comprehensive RESTful API for a Restaurant Reservation System built with **Spring Boot 3.x** and **Java 21**.

The system allows customers to browse restaurants, register accounts, and make table reservations while enforcing strict business rules (capacity checks, operating hours, and conflict prevention). It also includes a review system for completed reservations.

### Key Features
* **Restaurant Management:** Manage restaurant details and table configurations.
* **Customer Management:** User registration and profile retrieval.
* **Reservation System:** Full booking lifecycle (Create → Pending → Completed/Cancelled).
* **Business Logic Enforcement:**
    * ✅ No double-booking (Time slot conflict detection).
    * ✅ Capacity validation (Guest count ≤ Table capacity).
    * ✅ Operating hours validation.
* **Bonus Features:**
    * ⭐ **Review System:** Customers can rate and review restaurants after completing a reservation.
    * 🧪 **Unit Tests:** Comprehensive JUnit 5 tests for the Service layer.

---

## 🛠️ Tech Stack

* **Java:** 21
* **Framework:** Spring Boot 3.2.5
* **Database:** H2 In-Memory Database
* **Persistence:** Spring Data JPA
* **Validation:** Spring Boot Starter Validation
* **Build Tool:** Maven

---

## 🚀 How to Run

1.  **Clone the repository:**
    ```bash
    git clone [your-repository-url]
    cd [your-project-folder]
    ```

2.  **Build the project:**
    ```bash
    mvn clean install
    ```

3.  **Run the application:**
    ```bash
    mvn spring-boot:run
    ```

4.  **Access the application:**
    * **API Base URL:** `http://localhost:8080/api`
    * **Swagger UI (Interactive Docs):** `http://localhost:8080/swagger-ui/index.html`
    * **H2 Database Console:** `http://localhost:8080/h2-console`
        * *JDBC URL:* `jdbc:h2:mem:restaurantdb`
        * *User:* `sa`
        * *Password:* (leave empty)
---

## 🔌 API Endpoints

### 1. Restaurants

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/restaurants` | Get a list of all restaurants |
| `POST` | `/api/restaurants` | Create a new restaurant with tables |
| `GET` | `/api/restaurants/{id}` | Get details of a specific restaurant |

### 2. Customers

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/customers` | Register a new customer |
| `GET` | `/api/customers/{id}` | Get customer profile |
| `GET` | `/api/customers/{id}/reservations`| Get booking history for a customer |

### 3. Reservations

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/reservations` | Create a new reservation (Status: PENDING) |
| `GET` | `/api/reservations/{id}` | Get reservation details |
| `DELETE` | `/api/reservations/{id}` | Cancel a reservation |
| `PUT` | `/api/reservations/{id}/complete` | Mark a reservation as COMPLETED (For testing flows) |

### 4. Reviews (Bonus Feature)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/reviews` | Submit a review (Only for COMPLETED reservations) |
| `GET` | `/api/reviews/average/{id}` | Get average rating for a restaurant |

---

## 🏗️ Design Decisions

### Architecture
I followed a strict Layered Architecture (**Controller → Service → Repository**) to ensure Separation of Concerns.
* **Entities:** Mapped to the database using JPA.
* **DTOs:** Used `ReservationRequestDTO` and `ReviewRequestDTO` to transfer data safely, preventing direct exposure of internal Entity structures to the API client.
* **Global Exception Handling:** Implemented `@RestControllerAdvice` to capture `BusinessException` and `ValidationException`, returning clean JSON error responses (400, 404, 409) instead of stack traces.

### Availability Checking Logic
To prevent **Double Booking**, I implemented a custom JPQL query in `ReservationRepository`.
* Before creating a reservation, the system checks if there are any existing bookings for the same table at the specific start time.
* If a conflict is found, a `409 Conflict` exception is thrown immediately.

### Status Flow
The reservation system follows this state machine:
1.  **PENDING:** Default state upon creation.
2.  **CANCELLED:** User cancels the booking (only allowed if currently PENDING).
3.  **COMPLETED:** Customer fulfilled the reservation (Prerequisite for leaving a Review).

---

## 🧪 Testing

### API Testing
An `api-tests.http` file is included in the project root. It contains predefined requests to test:
* Happy paths (Creation, Retrieval).
* Business rule violations (Double booking, Capacity exceeded, Past dates).

### Unit Testing
Unit tests are located in `src/test/java/.../service`.
* Used **JUnit 5** and **Mockito**.
* Covered `ReservationService` logic, mocking Repository dependencies to verify business rules without starting the full application context.

---

## 🛠️ Challenges & Solutions

### 1. JSON Infinite Recursion
* **Problem:** When fetching a `Restaurant`, it tried to fetch `Tables`, which tried to fetch the `Restaurant` again, causing a stack overflow.
* **Solution:** I added `@JsonIgnore` to the child side of the relationship (e.g., inside `RestaurantTable` and `Review` entities) to break the serialization loop.

### 2. H2 Database & Hibernate 6 Compatibility
* **Problem:** The application failed to start because the JPQL query used `FUNCTION('DATEADD', ...)` which caused syntax errors with the newer Hibernate version used in Spring Boot 3.
* **Solution:** Refactored the `findConflictingReservations` query in `ReservationRepository` to use standard JPQL comparison logic, making it compatible with the JPA provider.

---