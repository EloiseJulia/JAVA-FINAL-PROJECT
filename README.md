# 🍽️ Restaurant Reservation System API

[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-blue?logo=java)](https://www.java.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 🌟 1. Project Overview

This project delivers a **robust and reliable** RESTful API, built on **Spring Boot 3**, for managing customer reservations, tables, and restaurant information. It implements critical business rules to ensure data integrity and prevent double-booking.

---

## 🎯 2. Core Features & Business Logic

The API provides comprehensive management across the core restaurant domains:

### 👤 Customer & Account Management (`/api/v1/customers`)

* **Registration:** Register new customer profiles.
* **Query:** Retrieve customer details and view their complete reservation history.

### 📅 Reservation Management (`/api/v1/reservations`)

* **Creation (Core):** Create new reservations with strict validation checks.
* **Retrieval:** Fetch reservation details by ID.
* **Cancellation:** Easily cancel existing reservations.

### 🏠 Restaurant & Table Data (`/api/v1/restaurants`)

* **Information:** Retrieve restaurant details and its associated tables.

### 🛡️ Critical Business Rules Enforced

The system validates every reservation request against the following rules:

| Rule | Status Code | Description |
| :--- | :--- | :--- |
| **Conflict Detection** | `409 Conflict` | Prevents **double-booking** the same table during overlapping time slots. |
| **Capacity Check** | `400 Bad Request` | Ensures the number of guests does not exceed the selected table's maximum capacity. |
| **Operating Hours** | `400 Bad Request` | Reservation time must fall strictly within the restaurant's defined operational hours. |

---

## ⚙️ 3. Technical Stack & Architecture

This project adopts a clean **Layered Architecture** (Controller -> Service -> Repository -> Model) for separation of concerns.

| Category | Technology | Purpose |
| :--- | :--- | :--- |
| **Framework** | **Spring Boot 3.x** | Core development framework. |
| **Persistence** | Spring Data JPA | Simplified database access and ORM. |
| **Database** | H2 Database | In-memory database for testing and development. |
| **Testing** | JUnit 5 & Mockito | **(Bonus 1)** Unit testing the Service layer business logic. |
| **Design** | DTO Pattern, Validation | Clean separation of contracts and data integrity checks. |

---

## 🚀 4. Setup and Run

### 4.1 Prerequisites

* Java Development Kit (JDK) 21
* Apache Maven 3.x

### 4.2 Build and Deploy

Navigate to the project's root directory in your terminal and execute:

```bash
# Clean, compile, and package the application
mvn clean install

# Run the Spring Boot application
mvn spring-boot:run


The API will start and be accessible at the default host: http://localhost:8080.

🧪 5. API Endpoints Reference
All primary endpoints are prefixed with /api/v1.
Module      Method   Path                             Description
Customer    POST    /api/v1/customers                 Registers a new customer
Reservation POST    /api/v1/reservations              Creates a new reservation
Reservation GET     /api/v1/reservations/{id}         Retrieves a reservation
Reservation PUT     /api/v1/reservations/{id}/cancel  Cancels a specific reservation
Restaurant  GET     /api/v1/restaurants/{id}          Retrieves restaurant details including tables