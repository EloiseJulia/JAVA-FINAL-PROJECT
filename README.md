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

1. **Setup & Launch**
```bash
git clone https://gitee.com/professor_baptiste/java-final-project.git

cd java-final-project

git checkout 2023905933

cd reservation-api

mvn spring-boot:run
```

2. **Access the Application**  
Once the application started, you can access:

- Base URL: http://localhost:8080

- Swagger UI (Interactive Docs): http://localhost:8080/swagger-ui/index.html
(Use this to test API endpoints directly in the browser)

- H2 Database Console: http://localhost:8080/h2-console

  - JDBC URL: jdbc:h2:mem:restaurant_db
  - User: sa
  - Password: (leave empty)

3. **Test Credentials (Pre-loaded)**  
The system initializes with sample data. Use this account for testing:

- Role: Customer

- Email: john.doe@example.com

- Password: password123

## 🧪 How to Test
A. Run Automated Unit Tests (Bonus 1)  
To verify the strict business logic (Service Layer) without database dependencies:  

```bash
mvn test
```
This executes the JUnit 5 + Mockito test suite, covering capacity checks, double-booking logic, and exceptions.

B. Test with Swagger UI & JWT (Bonus 2 & 4)  
Since the API is secured, follow these steps to unlock protected endpoints:  
1. Login: Go to `auth-controller` -> `POST /auth/login`.
2. Execute: Use the credentials above (John Doe).
3. Copy Token: Copy the `token` string from the response body.
4. Authorize:
   - Click the green **Authorize** 🔓 button at the top right.
   - Enter: `Bearer <your_token>` (e.g., `Bearer eyJhbG...`)
   - Click **Authorize** and close.
5. Success: Now you can try protected endpoints like `POST /reservations`!

C. Run Integration Scenarios  
Use the VSCode REST Client extension:  

1.Open the file api-tests.http.  
2.Click "Send Request" on the Login request first.  
3.Update the @authToken variable at the top with your new token.  
4.Run through the scenarios (Happy Path, Error Handling, Reviews).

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

  - Review Many-to-One Customer

  - Review Many-to-One Restaurant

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
| **Bonus 4: Advanced Features** | ✅ Done | • **Smart Table Allocation:** Designed a "Best-Fit" algorithm that automatically selects the most efficient table based on party size (sorting by capacity), preventing small groups from blocking large tables.<br>• **Swagger UI:** Integrated **SpringDoc OpenAPI** to generate interactive API documentation (`/swagger-ui/index.html`), supporting direct JWT authorization in the browser. |