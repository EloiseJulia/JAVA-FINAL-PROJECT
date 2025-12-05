
# 🍽️ Restaurant Reservation System API

> **Course:** Java Programming (OOP) - Spring Boot
>
> **Instructor:** Prof. Baptiste Dupuis
>
> **Student ID:** [2023905335]
>
> **Deadline:** December 6, 2025

------

## 📖 Project Overview

This project implements a production-ready **RESTful API** for a multi-restaurant reservation platform (similar to *OpenTable* or *TheFork*).

It allows customers to search for available tables, make reservations within operating hours, and manage their booking history. The system is built with a strong focus on **Clean Code principles**, **robust error handling**, and **strict business rule enforcement** to prevent issues like double-booking or capacity overruns.

------

## 🏗️ Technical Architecture

The application follows a strict **Layered Architecture** to ensure Separation of Concerns (SoC):



```
graph LR
    A[Client / REST Client] --> B(Controller Layer)
    B --> C(Service Layer)
    C --> D(Repository Layer)
    D --> E[(H2 Database)]
```

### 📂 Directory Structure

Plaintext

```
com.restaurant.reservationapi
├── controller/          # Handles HTTP requests & input validation (@Valid)
├── service/             # Business logic, transactions & DTO mapping
├── repository/          # Data access with Spring Data JPA
├── model/               # JPA Entities (Restaurant, Table, Reservation, Customer)
├── dto/                 # Data Transfer Objects (Request/Response)
├── enums/               # ReservationStatus (PENDING, CONFIRMED, CANCELLED)
└── exception/           # Custom exceptions & GlobalExceptionHandler
```

------

## ✨ Key Features & Business Rules

### 1. Advanced Availability Logic 🕒

The system calculates availability dynamically. A table is considered "available" only if:

- The requested time is within the restaurant's **opening/closing hours**.
- The table is **not already booked** for the requested time slot (checked via custom JPQL query).
- The table's **capacity** is sufficient for the party size.

### 2. Reservation Lifecycle Management 🔄

Reservations follow a strict state machine:

- `PENDING` ➝ Initial state upon creation.
- `CANCELLED` ➝ Only allowed if the current status is PENDING or CONFIRMED.
- **Rule:** Completed or already cancelled reservations cannot be modified.

### 3. Data Integrity & Validation 🛡️

- **Input Validation:** Using `@NotNull`, `@Future`, `@Email`, etc.
- **Error Handling:** A `GlobalExceptionHandler` captures `ConflictException` (409) and `ResourceNotFoundException` (404) to return clean JSON error messages, avoiding stack trace exposure.

------

## 🔌 API Documentation (Examples)

### 1. Create a Reservation

**POST** `/api/reservations`

Request Body:

JSON

```
{
  "customerId": 1,
  "tableId": 2,
  "startTime": "2026-12-01T18:00:00",
  "partySize": 4
}
```

Response (201 Created):

JSON

```
{
  "reservationId": 15,
  "customerId": 1,
  "tableId": 2,
  "startTime": "2026-12-01T18:00:00",
  "endTime": "2026-12-01T20:00:00",
  "status": "PENDING",
  "restaurantName": "The Golden Fork"
}
```

### 2. Check Availability

**GET** `/api/restaurants/{id}/availability?date=2026-12-01`

Response (200 OK):

JSON

```
[
  {
    "timeSlot": "2026-12-01T18:00:00",
    "availableTables": [
      "Table 1 (Cap: 4)",
      "Table 3 (Cap: 2)"
    ]
  },
  ...
]
```

------

## 🧪 Testing Strategy

A comprehensive testing suite is provided in **`manual-tests.http`** (for VS Code REST Client).

| **Type**            | **Coverage**                                                 |
| ------------------- | ------------------------------------------------------------ |
| **Setup**           | Initialization of Restaurants, Tables, and Customers.        |
| **Happy Path**      | Successful creation, retrieval, and cancellation of bookings. |
| **Error Scenarios** | 1. **Double Booking:** Attempting to book an occupied table. 2. **Capacity:** Booking 5 people on a 4-person table. 3. **Timing:** Booking in the past or outside opening hours. 4. **404:** Accessing non-existent resources. |

------

## 🚀 How to Run

### Prerequisites

- Java 21
- Maven

### Step-by-Step

1. **Clone the repository:**

   Bash

   ```
   git clone <repo-url>
   ```

2. **Build the project:**

   Bash

   ```
   mvn clean install
   ```

3. **Run the application:**

   Bash

   ```
   mvn spring-boot:run
   ```

4. Execute Tests:

   Open manual-tests.http in VS Code and click "Send Request" sequentially.

> **⚠️ Note on Database:** This project uses **H2 In-Memory Database**. All data is lost when the application stops. Please restart the server before running the full test suite to reset IDs to 1.

------

## ✅ Self-Assessment (Grading Rubric)

- [x] **Core Features:** Restaurants, Customers, and Reservations management implemented.
- [x] **Business Rules:** Double-booking, capacity, and time checks enforced.
- [x] **Clean Code:** - Service methods are short (<30 lines).
  - Meaningful naming conventions (PascalCase, camelCase).
  - DTO pattern used strictly (Entities never exposed).
- [x] **Exception Handling:** Custom exceptions with correct HTTP status codes (400, 404, 409).
- [x] **Git History:** Incremental commits showing development progress.

------

*Thank you for reviewing my project!* ☕