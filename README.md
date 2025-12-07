# Restaurant Reservation API 🍽️

## 👤 Author

* **Name:** LEO 周逸朗  
* **Student ID:** 2023905934 
*  **Course:** Java Programming (OOP) - Spring Boot

---

## 📋 Project Description

This is a comprehensive RESTful API for a Restaurant Reservation System built with **Spring Boot 3.x** and **Java 21**.

The system allows customers to browse restaurants, register accounts, and make table reservations while enforcing strict business rules (capacity checks, operating hours, and conflict prevention). It also includes a review system for completed reservations.

## ✨ Key Features & Highlights

This project implements **all core requirements** and **all 4 bonus objectives**.

### Core Features
* **🍽️ Restaurant & Table Management:** Full CRUD with cascade operations.
* **📅 Reservation Lifecycle:** Finite State Machine (PENDING → CONFIRMED → COMPLETED/CANCELLED).
* **🛡️ Strict Business Rules:**
    * **No Double-Booking:** Custom JPQL query detection.
    * **Capacity Validation:** Guests must fit table capacity.
    * **Opening Hours:** Validation against restaurant schedule.
* **👤 Customer Portal:** Registration, profile management, and booking history.

### 🌟 Advanced & Bonus Implementation
* **🔐 Bonus 2: JWT Authentication:** * Stateless security with `BCrypt` password encoding.
    * Role-Based Access Control (RBAC): Admin-only endpoints protected.
    * **Security Best Practice:** Configuration separation (sensitive keys in `application.properties` that stored in your local pc).
* **🧠 Bonus 4: Smart Algorithms:**
    * **"Best Fit" Table Allocation:** Automatically selects the smallest available table that fits the party size to optimize resource usage.
    * **Smart Suggestions:** Returns available time slots across the entire day if the requested time is fully booked.
* **⭐ Bonus 3: Review System:**
    * Closed-loop system: Only `COMPLETED` reservations can be reviewed.
    * Prevents duplicate reviews and calculates real-time average ratings.
* **🧪 Bonus 1: Comprehensive Testing:**
    * **Integration Tests:** `api-tests.http` covering happy paths, error scenarios, and security flows.
    * **Unit Tests:** JUnit 5 & Mockito achieving high coverage for Service layer logic (Success & Error cases).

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
    git clone https://gitee.com/professor_baptiste/java-final-project.git

    cd java-final-project/reservation_api
    ```
    *(Note: Make sure you navigate into the `reservation_api` folder where the `pom.xml` is located)*

### ⚠️ Important Configuration Step

**Due to security reasons, the configuration file containing sensitive credentials (passwords) is NOT included directly.** Instead, I have provided an example file named `application.properties.example`.

**Before building the project, you MUST:**
1.  Navigate to `src/main/resources/`.
2.  **Rename** `application.properties.example` to `application.properties`.
3.  **Open** the file and update the database password (and username if necessary) to match your local environment.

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

## 🔌 API Endpoints

### 1. Restaurants

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/restaurants` | Get a list of all restaurants |
| `POST` | `/api/restaurants` | Create a new restaurant with tables |
| `GET` | `/api/restaurants/{id}` | Get details of a specific restaurant |
| `GET` | `/api/restaurants/{id}/availability` | Check available time slots for a specific date |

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
| `PUT` | `/api/reservations/{id}/confirm` | **Merchant confirms** the reservation (PENDING → CONFIRMED) |
| `PUT` | `/api/reservations/{id}/complete` | Mark a reservation as COMPLETED (CONFIRMED → COMPLETED) |

### 4. Reviews (Bonus Feature)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/reviews` | Submit a review (Only for COMPLETED reservations) |
| `GET` | `/api/reviews/average/{id}` | Get average rating for a restaurant |

---

## 🏗️ Design Decisions & Architecture

### 1. Security & Encapsulation (Clean Code)
* **Strict DTO Pattern:** I implemented a strictly separated DTO layer (`RequestDTO` and `ResponseDTO`).
    * **Why:** To prevent **Mass Assignment Vulnerabilities** and avoid exposing sensitive data (like password hashes) or internal database structure in API responses.
    * **Result:** Entities are never returned directly to the controller.

### 2. Intelligent Availability Logic
* Instead of simple slot checking, I implemented a **Best Fit Algorithm**:
    * The system filters tables by capacity (`>= guests`) and sorts them by capacity (`ASC`).
    * It then iterates to find the first table without time conflicts.
    * **Benefit:** This prevents a group of 2 blocking a table of 6, maximizing restaurant revenue.

### 3. Resilience & User Experience
* **Global Exception Handling:** Used `@RestControllerAdvice` to map internal exceptions (`BusinessException`, `OptimisticLockingFailure`) to meaningful HTTP 400/404/409 responses with clear JSON error messages.
* **Smart Suggestions:** When a booking fails due to capacity, the system proactively scans the day's schedule to suggest alternative times, improving UX.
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