# Restaurant Reservation API

## 👤 Author
- **Name:** Joker
- **Student ID:** 2023905496

---

## 🏆 Key Features & Highlights
This project is a professional-grade Spring Boot 3 REST API designed for a real-world restaurant reservation scenario. It goes beyond basic CRUD operations by implementing strict business rules and advanced features:

- 🔐 **Enterprise-Grade Security**: Full **JWT Authentication** with **RBAC** (Role-Based Access Control) for ADMIN and USER roles.
- 🧠 **Intelligent Business Logic**:
    - **Smart Conflict Detection**: Prevents double-booking by checking time slot overlaps (not just exact matches).
    - **Capacity Management**: Automatically finds the best-fitting table for a party size.
    - **Strict Validation**: Enforces opening hours, prevents past bookings, and manages reservation status transitions.
- 💡 **Smart Suggestions**: An advanced algorithm that suggests alternative reservation times sorted by proximity to the user's preferred time when their desired slot is taken.
- ⭐ **Review System Loop**: A closed-loop review system that ensures only customers with **completed** reservations can leave reviews.

---

## 🛠️ Technology Stack
- **Language**: Java 21
- **Framework**: Spring Boot 3.4.0
- **Security**: Spring Security + JJWT (0.11.5)
- **Database**: H2 In-Memory Database (for development/testing)
- **Persistence**: Spring Data JPA
- **Validation**: Jakarta Bean Validation
- **Testing**: JUnit 5, Mockito, Spring Boot Test
- **Build Tool**: Maven

---

## 🚀 Quick Start

### 1. Run the Application
Open a terminal in the project root and run:
```bash
./mvnw spring-boot:run
```
*Base URL: `http://localhost:8080`*

### 2. Default Credentials (Seeded Data)
The system automatically seeds initial data for immediate testing:

| Role | Email | Password | Permissions |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin@test.com` | `password` | Manage restaurants, tables |
| **USER** | `user@test.com` | `password` | Make reservations, write reviews |

*Default Restaurant: "Professor's Choice Bistro" (Open 09:00 - 22:00)*

### 3. How to Test
A complete testing script is provided in `api-tests.http` (located in the project root).
- **Tool**: Use VS Code with the "REST Client" extension (or IntelliJ IDEA).
- **Instructions**: Run the requests in order (1-18). The script automatically captures the JWT token from the login response and uses it for subsequent authenticated requests.

---

## 🔗 API Documentation

### 🔐 Authentication (Auth)
| Method | Endpoint | Description | Access |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Register a new user account | Public |
| `POST` | `/api/auth/login` | Login to receive a JWT Bearer token | Public |

### 🍽️ Restaurants
| Method | Endpoint | Description | Access |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/restaurants` | List all restaurants | Public |
| `GET` | `/api/restaurants/{id}` | Get details and table list | Public |
| `POST` | `/api/restaurants` | Create a new restaurant | **ADMIN** |
| `GET` | `/api/restaurants/{id}/availability` | Check available slots for a date | Public |
| `GET` | `/api/restaurants/{id}/suggestions` | Get smart time suggestions | Public |
| `GET` | `/api/restaurants/{id}/reviews` | Get reviews and average rating | Public |

### 📅 Reservations
| Method | Endpoint | Description | Access |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/reservations` | Create a reservation | **USER/ADMIN** |
| `GET` | `/api/reservations/{id}` | View reservation details | **USER/ADMIN** |
| `GET` | `/api/reservations/customer/{id}` | View customer history | **USER/ADMIN** |
| `DELETE` | `/api/reservations/{id}` | Cancel a reservation | **USER/ADMIN** |
| `PUT` | `/api/reservations/{id}/status` | Update status (e.g., CONFIRMED -> COMPLETED) | **USER/ADMIN** |

### ⭐ Reviews
| Method | Endpoint | Description | Access |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/reviews` | Submit a review for a completed reservation | **USER/ADMIN** |

---

## 📐 Architecture & Design Decisions

### 1. Layered Architecture (Clean Code)
The project strictly follows a layered architecture to ensure separation of concerns:
- **Controller Layer**: Handles HTTP requests, input validation (`@Valid`), and returns DTOs. **No business logic here.**
- **Service Layer**: Contains all business logic (validation, conflict checks, transaction management `@Transactional`).
- **Repository Layer**: Interface for data access using Spring Data JPA.

### 2. DTO Pattern (Data Transfer Objects)
Entities (`Reservation`, `Restaurant`) are **never** exposed directly to the API client.
- **Why?** Enhances security (hides internal IDs/structure), decouples the internal model from the external API contract, and allows specific validation per request type.
- **Implementation**: Java `record` classes are used for immutable DTOs (e.g., `ReservationRequest`, `ReservationResponse`).

### 3. Business Rules Engine
The `ReservationService` implements a robust engine to enforce rules:
- **Overlap Guard**: A custom algorithm checks `(StartA < EndB) && (EndA > StartB)` to detect time conflicts on specific tables.
- **Fixed Time Slots**: Reservations are standardized to a constant duration (e.g., 2 hours) to simplify scheduling logic.
- **Strict Transitions**: Status changes are validated (e.g., cannot cancel a `COMPLETED` reservation; cannot complete a `CANCELLED` one).

### 4. Exception Handling
A centralized `GlobalExceptionHandler` (using `@RestControllerAdvice`) maps custom runtime exceptions to standard HTTP status codes:
- `ResourceNotFoundException` -> **404 Not Found**
- `ConflictException` (Business rule violations) -> **409 Conflict**
- `BadRequestException` -> **400 Bad Request**

---

## ⚔️ Challenges & Solutions

### 🔴 Challenge 1: Handling "Double-Booking" Correctly
*Problem:* Simply checking if a table has a reservation at the exact same start time is insufficient. A 18:00 reservation conflicts with an existing 17:30 reservation (assuming 2-hour duration).
*Solution:* Implemented an `overlaps()` method in the service layer that compares time ranges. The query checks if any existing reservation for the table overlaps with the requested [Start, End] window.

### 🔴 Challenge 2: Smart Suggestions Algorithm
*Problem:* When a user's desired time is taken, how do we suggest the "best" alternative?
*Solution:* Instead of just returning the next available slot, I implemented a sorting algorithm using `ChronoUnit.MINUTES`. It calculates the absolute time difference between every available slot and the user's `preferredTime`, sorting the results to show the closest matches first.

### 🔴 Challenge 3: Ensuring Review Authenticity
*Problem:* Users shouldn't be able to review restaurants they haven't visited.
*Solution:* The `ReviewService` enforces strict preconditions:
1. The reservation ID must exist.
2. The authenticated user's email must match the reservation's customer email.
3. The reservation status must be `COMPLETED`.
4. A reservation can only be reviewed once.

---

## 🧪 Testing Strategy

### ✅ Unit Tests (JUnit 5 + Mockito)
Located in `src/test/java`. These tests verify core logic in isolation without starting the server.
- **Coverage**: `ReservationService` (conflict detection, capacity checks), `ReviewService` (ownership validation), and `RestaurantService` (suggestion sorting).
- **Mocking**: Repositories are mocked (`@Mock`) to simulate database states (e.g., simulating a "table full" scenario).

### ✅ API Integration Tests (`api-tests.http`)
A comprehensive script covering **18 distinct scenarios**:
- **Happy Path**: Full flow from Login -> Book -> Eat -> Review.
- **Edge Cases**:
    - Booking in the past.
    - Exceeding table capacity.
    - Booking outside opening hours.
    - Double-booking (Conflict verification).
    - Accessing protected endpoints without a Token.

---

## 📁 Project Structure
```
src/main/java/com/restaurant/
├── controller/      # API Endpoints (REST)
├── service/         # Business Logic
├── repository/      # Data Access Interfaces
├── entity/          # Database Models (JPA)
├── dto/             # Data Transfer Objects (Records)
├── exception/       # Custom Exceptions & Handlers
├── security/        # JWT & Spring Security Config
└── DataInitializer.java  # Seed Data for H2
```
