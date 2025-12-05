# 🍽️ Restaurant Reservation API

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.8-green?style=for-the-badge&logo=springboot)
![Build](https://img.shields.io/badge/Build-Maven-blue?style=for-the-badge&logo=apachemaven)
![Database](https://img.shields.io/badge/Database-H2-purple?style=for-the-badge)

## 👨‍🎓 Author Information

| Field | Details |
| :--- | :--- |
| **Name** | **Mark** |
| **Student ID** | **2023905418** |
| **Course** | Java Programming (OOP) - Spring Boot |
| **Instructor** | Prof. Baptiste Dupuis |
| **Project Deadline** | Sunday, 7 December 11:42 PM |

---

## 📋 Project Overview

This project implements a **production-grade Restaurant Reservation API** using Spring Boot 3.5.8 and Java 21. It is designed to power real-world reservation systems similar to *OpenTable* or *TheFork*.

The API enables customers to browse restaurants, check real-time table availability, and manage reservations, while allowing restaurant owners to manage tables and track bookings. The system is built with **Clean Code principles** and strictly enforces core business rules (conflict detection, capacity limits, operating hours) to ensure data integrity and usability.

---

## 🛠️ Tech Stack

| Component | Technology | Purpose |
| :--- | :--- | :--- |
| **Core Framework** | Spring Boot 3.5.8 | Application logic & Dependency Injection |
| **Language** | Java 21 | Core programming language |
| **Persistence** | Spring Data JPA | ORM & Database abstraction |
| **Database** | H2 In-Memory | Development database (auto-configured) |
| **Validation** | Jakarta Bean Validation | Input constraints (`@NotNull`, `@Future`, etc.) |
| **Testing** | JUnit 5 + Mockito | Unit testing for Service layer |
| **Build Tool** | Maven | Dependency management & Build lifecycle |
| **Client Testing** | REST Client (`.http`) | End-to-end API scenario testing |

---

## 🏗️ Project Structure

The project follows a strict **Layered Architecture** (Controller → Service → Repository) with clear separation of concerns:

```text
java-final-project/  (or reservation-api)
├─ .mvn/
│   └─ wrapper/
│       └─ maven-wrapper.properties
├─ src/
│   ├─ main/
│   │   ├─ java/
│   │   │   └─ com.restaurant/
│   │   │       ├─ ReservationApiApplication.java          ← Main Entry Point
│   │   │       ├─ config/
│   │   │       │   └─ GlobalExceptionHandler.java         ← Global Error Handling
│   │   │       ├─ controller/                             ← API Layer
│   │   │       │   ├─ CustomerController.java
│   │   │       │   ├─ RestaurantController.java
│   │   │       │   └─ ReservationController.java
│   │   │       ├─ dto/                                    ← Data Transfer Objects
│   │   │       │   ├─ request/
│   │   │       │   │   ├─ CreateCustomerRequest.java
│   │   │       │   │   ├─ CreateReservationRequest.java
│   │   │       │   │   └─ CancelReservationRequest.java
│   │   │       │   └─ response/
│   │   │       │       ├─ CustomerResponse.java
│   │   │       │       ├─ RestaurantResponse.java
│   │   │       │       ├─ DiningTableResponse.java
│   │   │       │       ├─ ReservationResponse.java
│   │   │       │       ├─ AvailabilityResponse.java
│   │   │       │       └─ ErrorResponse.java
│   │   │       ├─ entity/                                 ← Database Entities
│   │   │       │   ├─ Customer.java
│   │   │       │   ├─ Restaurant.java
│   │   │       │   ├─ DiningTable.java
│   │   │       │   ├─ Reservation.java
│   │   │       │   └─ ReservationStatus.java
│   │   │       ├─ exception/                              ← Custom Exceptions
│   │   │       │   ├─ BusinessException.java
│   │   │       │   ├─ ResourceNotFoundException.java
│   │   │       │   ├─ ConflictException.java
│   │   │       │   └─ BadRequestException.java
│   │   │       ├─ repository/                             ← Data Access Layer
│   │   │       │   ├─ CustomerRepository.java
│   │   │       │   ├─ RestaurantRepository.java
│   │   │       │   ├─ DiningTableRepository.java
│   │   │       │   └─ ReservationRepository.java
│   │   │       ├─ service/                                ← Business Logic Layer
│   │   │       │   ├─ AvailabilityService.java
│   │   │       │   ├─ CustomerService.java
│   │   │       │   ├─ RestaurantService.java
│   │   │       │   └─ ReservationService.java
│   │   │       └─ util/                                   ← Utilities
│   │   │           ├─ DateTimeConstants.java
│   │   │           └─ TimeSlotUtils.java
│   │   └─ resources/
│   │       ├─ application.properties                      ← Configuration
│   │       └─ data.sql                                    ← Initial Data Seed
│   └─ test/                                               ← Unit Tests
│       └─ java/
│           └─ com.restaurant/
│               └─ service/
│                   ├─ ReservationServiceTest.java
│                   └─ AvailabilityServiceTest.java
├─ api-tests.http                                          ← REST Client Tests (Required)
├─ README.md                                               ← Documentation
├─ mvnw
├─ mvnw.cmd
├─ pom.xml
└─ .gitignore
````

-----

## ✨ Core Features & Business Rules

### 1\. Functional Modules

  * **Restaurant Management**: Browse restaurants, view details, and manage dining tables.
  * **Customer Management**: Register customers with unique emails and view reservation history.
  * **Smart Availability**: Query time slots for a specific date and party size (returns available/unavailable slots in 30-minute intervals).
  * **Reservation Lifecycle**: Create, View, and Cancel reservations with strict status transitions.

### 2\. Enforced Business Rules (Strict Validation)

All critical business constraints are validated in the Service Layer:

1.  ⛔ **No Double-Booking**: A table cannot be reserved for overlapping 2-hour dining windows. Implemented using custom JPQL.
2.  👥 **Capacity Limit**: Party size cannot exceed the table's maximum capacity.
3.  🕒 **Opening Hours**: Reservations are only allowed during restaurant operating hours.
4.  📅 **No Past Reservations**: Cannot book times before the current timestamp.
5.  🔄 **Status Transitions**: Only `PENDING` or `CONFIRMED` reservations can be cancelled. Completed bookings are immutable.

-----

## 📚 API Documentation

### Restaurant Endpoints

| Method | Endpoint | Description | Success |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/restaurants` | Retrieve all restaurants | `200 OK` |
| `GET` | `/api/restaurants/{id}` | Get details (with tables) | `200 OK` |
| `GET` | `/api/restaurants/{id}/availability` | Check available time slots | `200 OK` |

### Customer Endpoints

| Method | Endpoint | Description | Success |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/customers` | Register a new customer | `201 Created` |
| `GET` | `/api/customers/{id}` | Get customer profile | `200 OK` |
| `GET` | `/api/customers/{id}/reservations` | Get booking history | `200 OK` |

### Reservation Endpoints

| Method | Endpoint | Description | Success |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/reservations` | Create a reservation | `201 Created` |
| `DELETE` | `/api/reservations/{id}` | Cancel a reservation | `204 No Content` |

-----

## 🚀 Getting Started

### Prerequisites

  * Java 21 SDK
  * Git

### Installation & Running

1.  **Clone the repository**

    ```bash
    git clone [repository-url]
    cd java-final-project
    ```

2.  **Build and Run** (Using Maven Wrapper)

    ```bash
    # Windows
    .\mvnw.cmd clean spring-boot:run

    # Mac/Linux
    ./mvnw clean spring-boot:run
    ```

3.  **Access the Application**

      * **API Base URL**: `http://localhost:8080/api`
      * **H2 Database Console**: `http://localhost:8080/h2-console`
          * **JDBC URL**: `jdbc:h2:mem:restaurantdb`
          * **User**: `sa`
          * **Password**: (leave empty)

> **Note**: The application pre-loads sample data (Restaurants, Tables, Customers) via `data.sql` on startup.

-----

## 🎨 Architecture & Design Decisions

### 1\. Conflict Detection Strategy

To strictly enforce the **"No Double Booking"** rule, I implemented a custom algorithm in `ReservationRepository`:

  * **Logic:** A conflict exists if `(start1 < end2) && (end1 > start2)`.
  * **Implementation:** A custom `@Query` checks for active reservations overlapping with the requested 2-hour window.

### 2\. Smart Availability Calculation

The `AvailabilityService` avoids the N+1 Select Problem:

  * It fetches **all** reservations for a specific date in a single query.
  * It generates 30-minute time slots in memory.
  * It filters suitable tables based on capacity and existing bookings.

### 3\. DTO Pattern & Exception Handling

  * **DTOs**: Strict separation between internal Entities and external API representation.
  * **Global Exception Handler**: Catches `ConflictException`, `BadRequestException`, etc., and returns a standardized JSON error response.

-----

## 🧪 Testing Strategy

### 1\. API Integration Tests (`api-tests.http`)

The project includes **12 comprehensive test scenarios** covering:

  * Happy paths (Successful booking, customer registration).
  * Error scenarios (Double booking, past dates, capacity violations).
  * Input validation failures.

### 2\. Unit Tests (Bonus)

Located in `src/test/java`, using **JUnit 5** and **Mockito**:

  * Validates business logic in `ReservationService` in isolation.
  * Mocks repository responses to test edge cases without a database.

-----

## 💡 Challenges & Solutions

| Challenge | Solution |
| :--- | :--- |
| **Double-booking prevention** | Implemented a custom JPQL query to check for active reservations in the target 2-hour window; returns `409 Conflict` if overlaps exist. |
| **Dynamic availability** | Pre-fetches daily reservations and calculates slots in-memory to optimize performance. |
| **Strict status transitions** | Enforced validation in the service layer to block invalid state changes (e.g., cancelling a completed reservation). |

-----
