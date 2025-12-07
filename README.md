# Restaurant Reservation API 🍽️

## 👥 Author

- **Name:** Bo Liu
- **Student ID:** 2023903115

---

## 📖 Project Description

This is a **Spring Boot 3** RESTful API for a restaurant reservation system. It allows customers to check availability, make table reservations, and manage their bookings. The system enforces strict business rules including operating hours validation, capacity checks, and prevention of double-booking.

### 🎯 Key Features:

- **Fixed Time Slots:** Reservations are organized in 2-hour slots (e.g., 12:00, 14:00) to maximize efficiency.
- **Conflict Detection:** Robust logic to prevent overlapping bookings.
- **DTO Pattern:** Strict separation between internal Database Entities and external API Models.
- **Check restaurant availability for a specific date**

### 🎯 Advanced Features:

- **Automatic table assignment based on party size:** Automatically finds the best-fit table for the party size.
- **Unit Tests (JUnit 5)**
- **Swagger/OpenAPI documentation**

---

## 🚀 How to Run

### Prerequisites

- Java 21
- Maven

### Steps

1. Clone the repository to your local machine.
   ```bash
   git clone https://gitee.com/professor_baptiste/java-final-project.git
   ```
2. Navigate to the project root folder and switch to my branch.
   ```bash
   cd java-final-project
   git checkout 2023903115
   cd reservation-api
   ```
3. Run the application using Maven:
   ```bash
   mvn spring-boot:run
   ```
4. The server will start at: `http://localhost:8080`

## 🧪 Testing

The project includes comprehensive testing:

  - **API Tests (`api-tests.http`):** Covers all functional requirements and edge cases and verifies that bookings in one restaurant do not block tables in another restaurant.
  - **Unit Tests (JUnit 5):** Validates the core business logic in `ReservationService` using Mockito to isolate dependencies.

-----

## 🔗 Quick Link

  - **API Documentation (Swagger UI):** http://localhost:8080/swagger-ui/index.html

-----

## 📂 Project Structure
```
src/
├── main/java/com/restaurant/reservation_api
│   ├── config/           # Configuration classes (e.g., Database data initialization)
│   ├── constant/         # Global constants (e.g., Default slot duration)
│   ├── controller/       # REST API Layer (Handles HTTP requests & validation)
│   ├── dto/              # Data Transfer Objects (Strict separation from Entities)
│   │   ├── request/      # Input payloads with @Valid annotations
│   │   └── response/     # Output JSON structures (including ErrorResponse)
│   ├── exception/        # Global Exception Handling
│   ├── model/            # Domain Layer
│   │   ├── entity/       # JPA Entities mapped to database tables
│   │   └── enums/        # Enumerations (e.g., ReservationStatus)
│   ├── repository/       # Data Access Layer (Spring Data JPA interfaces)
│   └── service/          # Business Logic Layer (complex rules)
└── test/java/com/restaurant/reservation_api/
    └── service/          # JUnit 5 + Mockito
```
-----

## 📡 API Endpoints

### 1\. Restaurants

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/restaurants` | Get all restaurants (with table details) |
| `GET` | `/api/restaurants/{id}` | Get details of a specific restaurant |
| `GET` | `/api/restaurants/{id}/availability` | Check available time slots for a date |

### 2\. Reservations

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/reservations` | Create a new reservation |
| `GET` | `/api/reservations/{id}` | View reservation details |
| `PUT` | `/api/reservations/{id}/cancel` | Cancel a reservation |
| `GET` | `/api/reservations` | View customer's reservation history |

### 3\. Customers

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/customers` | Register a new customer |
| `GET` | `/api/customers/{id}` | View customer profile |

-----

## 🎨 Design Decisions

### 1\. Fixed Time Slots Strategy

Instead of allowing reservations at arbitrary times (e.g., 18:13), the system enforces **2-hour fixed time slots** (e.g., 12:00, 14:00, 16:00).

  - **Why?**  
  This simplifies conflict detection logic (no complex time overlapping calculation needed) and optimizes table turnover rates in a real-world scenario.
  - **Implementation:**  
  Validated in `ReservationService` using modular arithmetic check.

### 2\. Smart Table Assignment (Best-Fit Algorithm)

The system does not require users to select a specific table ID. Instead, it automatically assigns a table based on:

1.  **Capacity Check:**  
Finds tables with `capacity >= partySize`.
2.  **Availability Check:**  
Filters out tables already booked for that slot.
3.  **Sorting:**  
Prioritizes the smallest suitable table to save large tables for larger groups (e.g., assigning a 2-person group to a 2-top instead of a 6-top).

-----

## 🧩 Challenges & Solutions

### Challenge 1: Preventing Double Booking

**Problem:**  
How to ensure a table isn't booked twice for the same time?  

**Solution:**  
Implemented a custom JPQL query `existsByTableIdAndReservationDateAndReservationTimeAndStatusNot`. By combining this with the "Fixed Time Slot" strategy, conflict detection became a simple O(1) equality check rather than a complex O(N) time-range overlap calculation.

### Challenge 2: Local Environment Compatibility (Mockito Agents)
**Problem:**  
Unit tests failed to initialize on the local development environment due to conflicts with the Mockito agent's dynamic loading mechanism (common in newer JDK versions like Java 21).  

**Solution:**  
Created a configuration file `org.mockito.plugins.MockMaker` within the `test/resources` directory. This explicitly forces the use of the correct MockMaker engine (e.g., `mock-maker-inline`), ensuring that the mocking framework can bypass JVM restrictions and run stably on the local device.

-----

**Thank you for reviewing my project\!**
