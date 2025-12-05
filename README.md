# 🍽️ Restaurant Reservation API

## 👤 Author Information
- **Name**: Mark
- **Student ID**: 2023905418
- **Course**: Java Programming (OOP) - Spring Boot
- **Instructor**: Prof. Baptiste Dupuis

---

## 📋 Project Overview
This project is a production-ready RESTful API for a **Restaurant Reservation System**, built using **Spring Boot 3.x** and **Java 21**. It simulates a real-world booking platform (similar to OpenTable) allowing customers to browse restaurants, check real-time table availability, and make reservations.

The system is designed with **Clean Code** principles, strictly enforcing business logic to prevent double-bookings, ensure capacity constraints, and validate operating hours.

---

## 📂 Project Structure
The project follows a standard Maven directory layout with a strict Layered Architecture (Controller-Service-Repository).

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

## 🛠️ Technical Stack

  - **Language**: Java 21
  - **Framework**: Spring Boot 3.5.8
  - **Database**: H2 In-Memory Database 
  - **Persistence**: Spring Data JPA 
  - **Validation**: Jakarta Bean Validation (Hibernate Validator) 
  - **Build Tool**: Maven
  - **Testing**: REST Client (`api-tests.http`), JUnit 5, Mockito 

-----

## 🚀 How to Run

### Prerequisites

  - Java 21 SDK installed.
  - No manual Maven installation required (Maven Wrapper included).

### Steps

1.  **Clone the repository**

    ```bash
    git clone [repository-url]
    cd java-final-project
    ```

2.  **Build and Run**
    Open your terminal in the project root and run:

    ```bash
    # Windows (Command Prompt or PowerShell)
    .\mvnw.cmd clean spring-boot:run

    # Linux / macOS
    ./mvnw clean spring-boot:run
    ```

3.  **Access the Application**

      - **API Base URL**: `http://localhost:8080/api`
      - **H2 Database Console**: `http://localhost:8080/h2-console`
          - **JDBC URL**: `jdbc:h2:mem:restaurantdb`
          - **User**: `sa`
          - **Password**: (leave empty)

> **Note**: The application pre-loads sample data (Restaurants, Tables, Customers) via `data.sql` on startup.

-----

## 🔌 API Documentation

### 1. Restaurant Management 

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/restaurants` | Retrieve a list of all restaurants. |
| `GET` | `/api/restaurants/{id}` | Retrieve details of a specific restaurant (including tables). |
| `GET` | `/api/restaurants/{id}/availability` | Check available time slots for a specific date and party size. |

### 2. Customer Management 

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/customers` | Register a new customer. |
| `GET` | `/api/customers/{id}` | Retrieve customer profile. |
| `GET` | `/api/customers/{id}/reservations` | Retrieve reservation history for a customer (ordered by time). |

### 3. Reservation Management 

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/reservations` | Create a new reservation (enforces all business rules). |
| `DELETE` | `/api/reservations/{id}` | Cancel an existing reservation. |

-----

## 🎨 Design Decisions & Architecture 

### 1\. Layered Architecture

The project follows a strict separation of concerns:

  - **Controller Layer**: Handles HTTP requests/responses and DTO conversion.
  - **Service Layer**: Contains all business logic and transaction management.
  - **Repository Layer**: Handles data access and custom JPQL queries.
  - **DTO Pattern**: Entities are never exposed directly to the API. Request and Response DTOs are used for all endpoints to ensure security and flexibility.

### 2\. Double-Booking Prevention (Core Logic)

To prevent two customers from booking the same table at the same time, I implemented a custom conflict detection mechanism in `ReservationRepository`:

  - **Strategy**: Calculate the time window of the requested reservation (Start Time to End Time).
  - **Query**: Check if any **active** reservation (Status `PENDING` or `CONFIRMED`) for the target table overlaps with this window.
  - **Implementation**: Uses a custom `@Query` with JPQL to handle time range overlaps efficiently at the database level.

### 3\. Availability Checking Strategy

The `AvailabilityService` avoids the "N+1 Select Problem":

1.  Fetches all active reservations for the restaurant for the specific day in **one query**.
2.  Generates 30-minute time slots in memory.
3.  Checks against the fetched data to determine if a suitable table is free for each slot.

-----

## 🛡️ Business Rules Enforcement 
All business rules are strictly enforced. Violations result in appropriate HTTP error codes via a global exception handler.

| Rule | Implementation | HTTP Status |
| :--- | :--- | :--- |
| **No Double Booking** | Checked via `ReservationRepository.findConflictingReservations`. | `409 Conflict` |
| **Capacity Check** | `partySize` must not exceed `table.capacity`. | `400 Bad Request` |
| **No Past Bookings** | Validation ensures `reservationTime` is in the future. | `400 Bad Request` |
| **Operating Hours** | Reservations must fall within restaurant opening/closing times. | `400 Bad Request` |
| **Cancellation** | Only `PENDING` or `CONFIRMED` reservations can be cancelled. | `409 Conflict` |
| **Unique Email** | Customers cannot register with an existing email. | `409 Conflict` |

-----

## 🧪 Testing

### API Testing (`api-tests.http`)

A comprehensive test suite is located in `api-tests.http`. It includes **16 test scenarios** covering:

  - Happy paths (Successful booking, customer registration).
  - Edge cases (Boundary checks).
  - Error scenarios (Double booking, past dates, capacity violations).

-----

