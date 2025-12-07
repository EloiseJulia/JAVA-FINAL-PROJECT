# Restaurant Reservation System API 🍽️

A professional RESTful API built with Spring Boot 3 for managing restaurant reservations. This system handles restaurant capacity, customer management, conflict-free table booking, and customer reviews, secured by JWT authentication.

---

## 👤 Author

- **Name:** Victor  
- **Student ID:** 2023905933    
---

## 🛠️ Tech Stack

This project was built using the following technologies and architectural patterns:

- **Core Framework:** Spring Boot 3.x
- **Language:** Java 21 (LTS)
- **Database:** H2 In-Memory Database (for development/testing)
- **Persistence:** Spring Data JPA (Hibernate)
- **Security:** Spring Security 6 + JWT (JSON Web Tokens)
- **Documentation:** SpringDoc OpenAPI (Swagger UI)
- **Validation:** Hibernate Validator (Bean Validation)
- **Testing:** JUnit 5 + Mockito
- **Tools:** Maven, VSCode REST Client

---

## 📝 Project Description

This project allows customers to browse restaurants, check real-time table availability, and make reservations. It enforces strict business rules such as capacity limits, operating hours, and preventing double-bookings.

**Key Features:**
- **Core:** CRUD for Restaurants, Customers, and Reservations.
- **Security:** JWT-based Authentication & Authorization (Bonus Feature).
- **Business Logic:** Smart availability checking preventing time slot conflicts.
- **Reviews:** Verified customer review system (Bonus Feature).
- **Testing:** Comprehensive API integration tests included.

---

## 💻 How to Run

1. **Clone the repository:**
   ```bash
   git clone git@gitee.com:professor_baptiste/java-final-project.git
   cd java-final-project
   ```

2. **Navigate to the project folder:**
   ```bash
    cd reservation-api
    ```

3. **Run the application:**
    ```bash
    mvn spring-boot:run
    ```

4. **Access the API:**  
- Base URL: http://localhost:8080
- Test Credentials (Pre-loaded data):
- Email: john.doe@example.com
- Password: password123

5. **Run Tests:**  
Open the api-tests.http file in VSCode and use the "Rest Client" extension to test all endpoints interactively.

---

# API Endpoints

## 🔐 Authentication

| Method | Endpoint | Description |
|-------|-----------|-----------|
| POST | /auth/login | Authenticate user and retrieve Bearer Token.` |

## 🍝 Restaurants

| Method | Endpoint | Description |
|-------|-----------|-----------|
| GET | /restaurants | Get a list of all restaurants. |
| GET | /restaurants/{id} | Get details of a specific restaurant. |
| GET | /restaurants/{id}/availability | [Smart Check] Check availability. |

## 👥 Customers

| Method | Endpoint | Description |
|-------|-----------|-----------|
| POST | /customers | Register a new customer. |
| GET | /customers/{id} | Get customer profile info. |

## 📅 Reservations (Requires JWT Token)

| Method | Endpoint | Description |
|-------|-----------|-----------|
| POST | /reservations | Create a new reservation. |
| GET | /reservations/{id} | Get details of a specific reservation. |
| GET | /reservations/customer/{id} | Get booking history for a customer. |
| DELETE| /reservations/{id} | Cancel a pending or confirmed reservation. |

## ⭐ Reviews (Bonus Feature)

| Method | Endpoint | Description |
|-------|-----------|-----------|
| POST | /reviews | Submit a review (Only for confirmed visits). |
| GET | /reviews/restaurant/{id} | Get all reviews for a restaurant. |

## 📢 Error Handling Strategy  
The API implements a Global Exception Handler (@RestControllerAdvice) to return consistent JSON errors.

| Status Code | Meaning | Scenario Example |
|-------|-----------|-----------|
| 200 OK | /Success | Request processed successfully. |
| 201 Created | Created | Reservation or Review created. |
| 204 No Content | Success | Reservation cancelled successfully. |
| 400 Bad Request | Validation Error | Booking in the past, or invalid email format. |
| 403 Forbidden | Access Denied | Invalid or missing JWT Token. |
| 404 Not Found | Not Found | Reservation ID does not exist. |
| 409 Conflict| Business Rule Violation | Double-booking attempted, or capacity exceeded. |

## 🎨 Design Decisions

1. **Architecture: Layered & Clean Code**  
I adopted a strict Controller-Service-Repository pattern to ensure separation of concerns.

- DTOs (Data Transfer Objects) are used for all API inputs and outputs to encapsulate the internal Entity structure and ensure security.

- Global Exception Handling (@RestControllerAdvice) provides consistent and meaningful JSON error responses.

2. **Availability Checking Logic**  
To prevent Double-Booking, I implemented a custom conflict detection algorithm in ReservationService. Instead of fixed time slots, I check for time overlaps dynamically:  
A table is occupied if: (newStart < existingEnd) AND (newEnd > existingStart)

3. **Security Architecture (Bonus)**  
I moved security configurations to a dedicated security package.

- Implemented JwtAuthenticationFilter to intercept requests.

- Used BCryptPasswordEncoder for password hashing.

- Stateless Session: The server does not hold session state; every request is authenticated via the Token.

4. **Database Design**  
- Relationships:

  - Restaurant One-to-Many RestaurantTable

  - Customer One-to-Many Reservation

  - Reservation Many-to-One RestaurantTable

- Constraints: Enforced at both the Database level (`@Column(nullable = false)`) and Application level (`@NotNull`, `@FutureOrPresent` with custom time validation).

## ⚔️ Challenges & Solutions

Challenge 1: Handling "Double-Booking"  
- Problem: Preventing two customers from booking the same table at overlapping times. 
- Solution: I implemented a specific query findActiveReservationsByTableDate and a logic check in the Service layer to compare the requested time window against existing bookings for that specific table.

Challenge 2: Validating Reviews  
- Problem: Preventing random users from reviewing restaurants they haven't visited. 
- Solution: I added a check in ReviewService that queries the reservation history. A review is only allowed if the user has a reservation with status CONFIRMED at that restaurant.

Challenge 3: Security Configuration Deprecation  
- Problem: The DaoAuthenticationProvider constructor usage was deprecated in newer Spring Security versions. 
- Solution: I refactored the SecurityConfig to use constructor injection for UserDetailsService, ensuring the code is modern and warning-free.

## 🏆 Bonus Features & Achievements

I have successfully implemented **3 major bonus categories**, demonstrating professional-grade development practices including security, testing, and business logic enforcement.

| Bonus Category | Status | Implementation Details |
| :--- | :--- | :--- |
| **Bonus 1: Unit Tests (JUnit 5)** | ✅ Done | • **Service Layer Testing:** Implemented comprehensive tests for `ReservationService`.<br>• **Mockito:** Used Mockito to isolate dependencies and mock Repository behaviors.<br>• **Scenarios:** Covered 5+ test cases including success paths, capacity limit errors, and double-booking conflicts. |
| **Bonus 2: JWT Authentication** | ✅ Done | • **Security Architecture:** Integrated **Spring Security 6** with stateless **JWT** (JSON Web Token) authentication.<br>• **Stateless Session:** Server does not hold session state; every request is authenticated via the Token.<br>• **Protection:** Secured critical endpoints using a custom `JwtAuthenticationFilter` pipeline. |
| **Bonus 3: Review System** | ✅ Done | • **Verified Reviews:** Implemented logic to ensure only customers with a **CONFIRMED** reservation can leave a review (preventing fake reviews).<br>• **Rating Logic:** Enforced rating constraints (1-5 stars) via Bean Validation.<br>• **History Integration:** Complex query bridging the `Review` and `Reservation` entities. |
| **Bonus 4: Advanced Features** | ✅ Done | • **Smart Table Allocation:** Implemented a "Best-Fit" algorithm. The system automatically sorts available tables by capacity and assigns the smallest sufficient table (e.g., a party of 4 gets a 4-top, not a 6-top), optimizing restaurant yield.<br>• **Swagger UI:** Integrated interactive API documentation with JWT support. Call endpoints directly from the browser at `/swagger-ui/index.html`. |