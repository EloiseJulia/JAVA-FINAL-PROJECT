Certainly! Below is the **fully English version** of your enriched `README.md`, with all Chinese content replaced by fluent, professional English while preserving the structure, technical depth, and Markdown formatting.

------

# 🍽️ Restaurant Reservation API

## 👤 Author

- **Name:** [Kale]  
- **Student ID:** [2023905335]  
- **Course:** Java Programming (OOP) – Spring Boot  
- **Instructor:** Prof. Baptiste Dupuis  
- **Deadline:** December 7, 2025

------

## 📖 Project Description

This project implements a robust, production-ready **RESTful API** for managing restaurant reservations. It enables customers to:

- Browse restaurants and their available tables,
- Check real-time availability for future dates,
- Create, view, and cancel reservations,
- View their personal reservation history.

The system enforces strict business rules to prevent double bookings, capacity overruns, past-date bookings, and non-business-hour reservations — all while maintaining clean, maintainable, and testable code.

------

## 🚀 How to Run

### Prerequisites

- Java 21
- Maven

### Steps

1. Clone the repository:

   ```bash
   git clone <your-repo-url>
   ```

2. Navigate into the project folder:

   ```bash
   cd restaurant-reservation-api
   ```

3. Build and run the application:

   ```bash
   mvn spring-boot:run
   ```

4. The API will be available at:
   🔗 **[http://localhost:8080](http://localhost:8080/)**

> 💡 **Note:** The app uses an **H2 in-memory database**. All data resets on restart. For reliable testing with fixed IDs (e.g., ID=1), always restart the server before running `manual-tests.http`.

------

## 📁 Project Structure

```
reservation-api/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── src/
│   ├── main/
│   │   └── java/com/restaurant/reservationapi/
│   │       ├── controller/
│   │       │   ├── CustomerController.java
│   │       │   ├── ReservationController.java
│   │       │   └── RestaurantController.java
│   │       ├── dto/
│   │       │   ├── request/
│   │       │   │   ├── CreateCustomerRequest.java
│   │       │   │   ├── CreateReservationRequest.java
│   │       │   │   ├── CreateRestaurantRequest.java
│   │       │   │   └── CreateTableRequest.java
│   │       │   └── response/
│   │       │       ├── CustomerResponse.java
│   │       │       ├── ReservationResponse.java
│   │       │       ├── RestaurantResponse.java
│   │       │       ├── TableAvailabilityResponse.java
│   │       │       └── TableSummaryResponse.java
│   │       ├── enums/
│   │       │   └── ReservationStatus.java
│   │       ├── exception/
│   │       │   ├── ConflictException.java
│   │       │   ├── GlobalExceptionHandler.java
│   │       │   └── ResourceNotFoundException.java
│   │       ├── model/
│   │       │   ├── Customer.java
│   │       │   ├── Reservation.java
│   │       │   ├── Restaurant.java
│   │       │   └── RestaurantTable.java
│   │       ├── repository/
│   │       │   ├── CustomerRepository.java
│   │       │   ├── ReservationRepository.java
│   │       │   ├── RestaurantRepository.java
│   │       │   └── RestaurantTableRepository.java
│   │       ├── service/
│   │       │   ├── CustomerService.java
│   │       │   ├── DtoMapper.java
│   │       │   ├── DtoMapperImpl.java
│   │       │   ├── ReservationService.java
│   │       │   └── RestaurantService.java
│   │       ├── ReservationApiApplication.java
│   │       └── api-tests.http
│   └── resources/
│       ├── static/
│       ├── templates/
│       └── application.properties
├── test/
│   └── java/com/restaurant/reservationapi/
│       └── RestaurantReservationSystemApplication.java
├── target/
├── .gitattributes
├── .gitignore
├── HELP.md
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

> ✅ **Notes:**
>
> - **`controller`**: Handles HTTP requests using `@RestController`.
> - **`dto/request/response`**: Data Transfer Objects ensure entities are never exposed directly via the API.
> - **`model`**: JPA entity classes mapped to database tables.
> - **`repository`**: Spring Data JPA interfaces for data access.
> - **`service`**: Core business logic layer (validation, conflict detection, state management).
> - **`exception`**: Custom exceptions and global error handling.
> - **`api-tests.http`**: Manual test suite for VS Code REST Client.

------

## 🔌 API Endpoints

### 🏪 Restaurants

| Method | Endpoint                                             | Description                                  |
| ------ | ---------------------------------------------------- | -------------------------------------------- |
| GET    | `/api/restaurants`                                   | Get all restaurants                          |
| POST   | `/api/restaurants`                                   | Create a new restaurant                      |
| GET    | `/api/restaurants/{id}`                              | Get restaurant by ID                         |
| GET    | `/api/restaurants/{id}/availability?date=YYYY-MM-DD` | Check table availability for a specific date |

### 🪑 Tables

| Method | Endpoint                       | Description                     |
| ------ | ------------------------------ | ------------------------------- |
| POST   | `/api/restaurants/{id}/tables` | Add a table to a restaurant     |
| GET    | `/api/restaurants/{id}/tables` | List all tables in a restaurant |

### 👤 Customers

| Method | Endpoint                           | Description                        |
| ------ | ---------------------------------- | ---------------------------------- |
| POST   | `/api/customers`                   | Register a new customer            |
| GET    | `/api/customers/{id}`              | Get customer by ID                 |
| GET    | `/api/customers/{id}/reservations` | Get customer’s reservation history |

### 📅 Reservations

| Method | Endpoint                        | Description                  |
| ------ | ------------------------------- | ---------------------------- |
| POST   | `/api/reservations`             | Create a new reservation     |
| GET    | `/api/reservations/{id}`        | Get reservation details      |
| PUT    | `/api/reservations/{id}/cancel` | Cancel a pending reservation |

> ✅ All endpoints return JSON. Error responses include clear messages and appropriate HTTP status codes (400, 404, 409).

------

## 🧠 Design Decisions

### 1. **Entity Structure & Relationships**

- **Restaurant → Table**: One-to-Many (a restaurant has many tables).
- **Customer ↔ Reservation**: One-to-Many (a customer can have many reservations).
- **Table ↔ Reservation**: One-to-Many (a table can be booked multiple times on different dates).
- **Why?** This avoids data duplication and supports future extensions (e.g., multi-day events, recurring bookings).

### 2. **Availability Checking Logic**

Availability is **not precomputed** but calculated on-demand using:

- A custom JPQL query that checks for overlapping reservations (`startTime < requestedEnd AND endTime > requestedStart`);
- Validation against restaurant opening/closing hours;
- Comparison of `partySize` vs. `table.capacity`.

This ensures **accuracy** without storing redundant state.

### 3. **Reservation Status Flow**

We implemented a simple but effective state machine:

```
PENDING → CANCELLED
```

- Only `PENDING` reservations can be cancelled.
- Once cancelled, the status is **immutable**.
- This prevents logical inconsistencies (e.g., “uncancelling” a booking).

> ⚠️ We chose not to implement `CONFIRMED` or `COMPLETED` states to keep scope focused, but the enum is ready for extension.

------

## ⚔️ Challenges & Solutions

| Challenge                               | Solution                                                     |
| --------------------------------------- | ------------------------------------------------------------ |
| **Detecting time conflicts accurately** | Initially used naive equality check (`startTime == requestedTime`). Switched to **interval overlap logic**: `existing.start < requestedEnd && existing.end > requestedStart`. |
| **Returning meaningful error messages** | Created custom exceptions (`ConflictException`, `ValidationException`) and a `GlobalExceptionHandler` to map them to 409/400 with JSON payloads like `{ "error": "Table already booked" }`. |
| **Ensuring test reproducibility**       | Used **fixed manual IDs** (1, 2) in `manual-tests.http` and H2 database. Added explicit instruction to **restart server before testing** to avoid ID drift. |
| **Avoiding entity exposure**            | Strictly used **DTOs** for all request/response bodies. Entities are never serialized directly — improving security and decoupling API from persistence model. |

------

## 🧪 Testing Strategy

A comprehensive manual test suite (`manual-tests.http`) covers:

- ✅ **Happy Path**: Full reservation lifecycle.
- ✅ **Error Cases**: Double booking, capacity overflow, past dates, off-hours, invalid inputs.
- ✅ **Edge Cases**: Cancelling already-cancelled reservation, 404 on missing resources.
- ✅ **Data Integrity**: Customer history reflects cancelled bookings correctly.

All tests are designed for **VS Code REST Client** and use environment variables for dates/times.

------

## ✅ Self-Assessment (Grading Rubric)

-  Core features fully implemented  
-  Business rules strictly enforced  
-  Clean, modular, well-documented code  
-  Proper exception handling with correct HTTP status codes  
-  Comprehensive manual test coverage  
-  Git history shows incremental development

------

*Thank you for reviewing my work!* ☕
*Designed with care, tested with precision.*