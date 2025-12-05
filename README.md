# Restaurant Reservation API

A professional RESTful API built with Spring Boot for managing restaurant tables, customers, and reservations. This system is designed to handle real-world scenarios including capacity checking, double-booking prevention, and operating hour validation.

## Author Information

- **Name:** Charles
- **Student ID:** 2023900902
- **Course:** Java Programming

---

## 🚀 How to Run

### Prerequisites
- Java 21 (JDK)
- Maven 3.x

### Steps

1. **Clone the repository:**
   ```bash
   git clone https://gitee.com/professor_baptiste/java-final-project/blob/2023900902/ressources/grade.md
   git checkout 202390090
   cd reservation-api
   ```

2. **Build and Run:**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the API:**
   - **Base URL:** `http://localhost:8080/api`
   - **H2 Database Console:** `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:restaurantdb`
     - User: `sa`
     - Password: (empty)

---

## 🔌 API Endpoints

### 1. Restaurants

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/restaurants` | Get a list of all restaurants |
| `GET` | `/api/restaurants/{id}` | Get restaurant details (including tables) |
| `GET` | `/api/restaurants/{id}/availability` | Check available tables for a specific date/time |

### 2. Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/customers` | Register a new customer |
| `GET` | `/api/customers/{id}` | Get customer profile details |
| `GET` | `/api/customers/{id}/reservations` | View customer's reservation history |

### 3. Reservations

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/reservations` | Create a new reservation (with validation) |
| `GET` | `/api/reservations/{id}` | Get reservation details |
| `POST` | `/api/reservations/{id}/cancel` | Cancel a PENDING or CONFIRMED reservation |

---

## 🏗️ Design Decisions

### 1. Architecture Pattern
I implemented a **Layered Architecture** strictly following **Clean Code principles**:
- **Controller Layer:** Handles HTTP requests and input validation (`@Valid`). Returns DTOs, never Entities.
- **Service Layer:** Contains all business logic (e.g., checking conflicts, verifying capacity).
- **Repository Layer:** Handles data access using Spring Data JPA.

### 2. Entity Relationships
- **Restaurant 1:N Table:** Configured with `CascadeType.ALL` to manage lifecycle.
- **Customer 1:N Reservation:** Using helper methods (`addReservation`) to ensure bidirectional consistency and prevent FK issues.
- **Reservation N:1 Table:** Linked to ensure a table can be tracked across dates.

### 3. Availability & Conflict Logic
To prevent **Double-Booking**, I implemented a custom algorithm in `ReservationService`:
1. Query all existing reservations for the specific table on the requested date.
2. Filter out `CANCELLED` reservations.
3. Check for time overlaps using the formula:
   > (RequestStart < ExistingEnd) && (RequestEnd > ExistingStart)
   
   If this condition is true, a `ConflictException` (409) is thrown.

---

## 🛡️ Business Rules Implemented

1. **No Double Booking:** A table cannot be reserved if the time slot overlaps with an existing reservation.
2. **Capacity Check:** The number of guests (`numGuests`) must not exceed the table's `capacity`.
3. **Opening Hours:** Reservations are only allowed within the restaurant's `openTime` and `closeTime`.
4. **Future Dates:** Cannot book reservations in the past (validated using `@FutureOrPresent` and custom logic).
5. **Cancellation Policy:** Only `PENDING` or `CONFIRMED` reservations can be cancelled.

---

## 🧩 Challenges & Solutions

### Challenge 1: Handling "LazyInitializationException"
**Problem:** Returning Entities directly from the Controller caused serialization errors due to `FetchType.LAZY`.  
**Solution:** I implemented the **DTO Pattern**. I created separate Request and Response DTOs (e.g., `ReservationResponse`) and manually mapped entities to DTOs in the Service layer.

### Challenge 2: Checking Availability Efficiently
**Problem:** Checking if a restaurant has space requires checking every single table against all reservations.  
**Solution:** I utilized a JPA custom query to fetch table reservations and then used Java Streams to filter and sort tables by capacity, setting an `available` boolean flag for the frontend.

### Challenge 3: H2 Database Initialization
**Problem:** The `data.sql` script was running before Hibernate created the tables, causing startup errors.  
**Solution:** I configured `spring.jpa.defer-datasource-initialization=true` in `application.properties` to ensure tables exist before data insertion.

---

## 🧪 Testing

The project includes an `api-tests.http` file covering:
- ✅ **Happy Paths:** Successful booking, registration, and cancellation.
- ❌ **Error Scenarios:** Double booking (409), Capacity exceeded (400), Past dates (400).

To run tests, use the REST Client extension in VS Code.