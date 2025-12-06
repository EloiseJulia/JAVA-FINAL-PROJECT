# Restaurant Reservation API 🍽️

## Author
- **Name:** Rock
- **Student ID:** 2023905330

## 📖 Project Description
A robust, production-ready REST API for managing restaurant reservations. This system features **JWT-based authentication**, **Role-Based Access Control (RBAC)**, **advanced conflict detection**, and a complete **review system**.

It is designed to handle complex business rules such as table capacity checks, operating hours validation, and preventing overlapping bookings.

---

## ✨ Features Implemented

### Core Features
- **Restaurant Management:** View restaurants and real-time table availability.
- **Smart Availability Check:** Detects available tables based on date, time, and duration.
- **Reservation System:**
  - **No Double-Booking:** Implemented advanced time-window overlap detection (not just exact time matching).
  - **Business Rules:** Validates table capacity and restaurant opening hours.
  - **Lifecycle Management:** Status transitions (PENDING → CONFIRMED → COMPLETED / CANCELLED).
- **Customer Management:** Registration and profile management.

### 🏆 Bonus Features
1. **🔐 JWT Authentication & Security**
   - Secure login and registration with **BCrypt** password encryption.
   - **Stateless Authentication** using JSON Web Tokens (JWT).
   - **Role-Based Access Control (RBAC):**
     - `ADMIN`: Can confirm/complete reservations.
     - `USER`: Can book tables and write reviews.
   - Protected API endpoints using Spring Security.

2. **⭐ Review System**
   - Customers can rate (1-5 stars) and review restaurants.
   - **Logic Enforcement:** Only customers with a `COMPLETED` reservation can write a review.
   - **Anti-Spam:** Prevents duplicate reviews for the same reservation.
   - **Automatic Aggregation:** Calculates average restaurant rating dynamically.

3. **🧪 Unit Testing**
   - Comprehensive Unit Tests for `ReservationService` using **JUnit 5** and **Mockito**.
   - Covers happy paths, edge cases, and exception handling.

---

## 🚀 How to Run

### Prerequisites
- Java 21
- Maven

### Steps
1. Clone the repository.
2. Navigate to the project folder (cd reservation-api).
3. Run: `mvn spring-boot:run`
4. The API will start at: `http://localhost:8080`

### 💾 Test Data (Data Initializer)
On startup, the application automatically loads:
- **1 Restaurant:** "Pasta Paradise" (Open 12:00 - 22:00)
- **6 Tables:** Varying capacities (2-seaters, 4-seaters, 6-seaters)

### 🔑 Test Credentials (Important!)
Use these accounts to obtain a JWT Token via `/api/auth/login`:

| Role | Email | Password |
|------|-------|----------|
| **User** | `user@test.com` | `password123` |
| **Admin** | `admin@test.com` | `admin123` |

*(Note: You can also register new users via `POST /api/customers`)*

### 🗄️ Database Inspection (H2 Console)
You can inspect the in-memory database tables and data directly via the browser:

1. Navigate to: `http://localhost:8080/h2-console`
2. **Driver Class:** `org.h2.Driver`
3. **JDBC URL:** `jdbc:h2:mem:restaurantdb` (⚠️ Important: Change `testdb` to `restaurantdb`)
4. **User Name:** `sa`
5. **Password:** (Leave empty)
6. Click **Connect** to view tables like `RESERVATIONS`, `CUSTOMERS`, etc.
---

## 📡 API Endpoints

### 🔐 Authentication (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Register new user (Email containing "admin" becomes ADMIN) |
| POST | `/api/auth/login` | Login and retrieve **Bearer Token** |

### 🍝 Restaurants & Reviews
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/restaurants` | List all restaurants | Public |
| GET | `/api/restaurants/{id}/availability` | Check table availability | Public |
| POST | `/api/reviews` | Write a review (Completed bookings only) | **User** |
| GET | `/api/reviews/restaurant/{id}` | Get reviews & average rating | Public |

### 📅 Reservations
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/reservations` | Create a reservation | **User** |
| GET | `/api/reservations/customer/{id}` | View my history | **User** |
| PUT | `/api/reservations/{id}/cancel` | Cancel reservation | **User** |
| PUT | `/api/reservations/{id}/confirm` | Confirm reservation | **Admin** |
| PUT | `/api/reservations/{id}/complete` | Mark as completed | **Admin** |

---

## 🧠 Design Decisions

1. **Clean Code & Layered Architecture:**
   - Strict separation of Controller, Service, and Repository layers.
   - **DTO Pattern:** Used specific DTOs (`CreateReservationRequest`, `ReviewResponse`) to decouple API from Database Entities and prevent JSON recursion.
   - **Private Helper Methods:** Complex logic in Services is broken down into small, readable private methods (keeping methods < 25 lines).

2. **Security Strategy:**
   - Used `JwtAuthenticationFilter` to intercept requests.
   - Configured `SecurityFilterChain` to allow public access to registration/viewing but protect business actions.
   - Used `@Value` to inject JWT secrets from `application.properties` (avoiding hardcoding).

3. **Optimized Database Queries:**
   - **Conflict Detection:** Used custom JPQL `@Query` to find time overlaps efficiently in the database rather than loading all records into memory.
   - **Reviews:** Optimized fetching of reviews linked to restaurants via complex relationships.

4. **Defensive Programming:**
   - Implemented `GlobalExceptionHandler` to return standardized JSON errors (400, 401, 403, 404, 409).
   - Added `Objects.requireNonNull` and strict null checks to prevent NPEs.

---

## 🧪 Testing

- **Integration Tests:** A complete `api-tests.http` file is included in the root directory covering all scenarios (Auth, CRUD, Business Rules, Edge Cases).
- **Unit Tests:** Run `mvn test` to execute JUnit tests for the Service layer.

---

## 💡 Challenges & Solutions

- **Challenge:** Preventing "Time Overlap" bookings (e.g., booking 19:00 when 18:00-20:00 is taken).
- **Solution:** Implemented a logic that calculates the start and end time of the *requested* slot and queries the DB for any existing reservation that intersects with this window.

- **Challenge:** Handling JWT Statelessness.
- **Solution:** Created a custom Filter to parse the Bearer token from headers and inject the User/Admin identity into Spring's SecurityContext for each request.