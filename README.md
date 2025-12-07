# ReserveEats - Enterprise Restaurant Reservation System

![Java](https://img.shields.io/badge/Java-21-orange.svg?style=flat-square) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg?style=flat-square) ![Vuejs](https://img.shields.io/badge/Vue.js-3-4FC08D.svg?style=flat-square) ![Bootstrap](https://img.shields.io/badge/Bootstrap-5-7952B3.svg?style=flat-square) ![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square) ![Build](https://img.shields.io/badge/Build-Passing-success.svg?style=flat-square)

**Student ID:** 2023905417  
**Author:** Elvis

---

## 1. Project Overview

**ReserveEats** is a comprehensive, full-stack enterprise web application designed to streamline restaurant operations and enhance the customer dining experience. It serves as a centralized platform for managing reservations, tracking table availability in real-time, and analyzing business performance.

This project demonstrates a complete implementation of a modern distributed system using **Java 21** and **Spring Boot 3** for the robust backend API, and **Vue.js 3** for the responsive, interactive frontend client. The system is engineered to meet strict academic and industrial standards, emphasizing clean code, secure architecture, and scalable design patterns.

### Key Capabilities

* **For Customers:** A seamless booking experience with real-time availability checks, instant confirmation, and a personal dashboard to manage history and loyalty points.
* **For Administrators:** A powerful dashboard providing insights into monthly reservation trends, user management, and restaurant configuration.
* **For Developers:** A modular, testable, and documented codebase following the N-Tier architecture and RESTful principles.

---

## 2. Architecture & System Design

The application follows a strict **N-Tier Architecture** to ensure separation of concerns, maintainability, and scalability. This design decouples the presentation layer from the business logic and data access layers.

<div align="center">
  <h3>System Architecture Diagram</h3>
  <img src="./docs/images/image1.png" alt="Architecture Diagram" width="800" style="border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1);" />
  <p><i>Figure 1: High-level architectural overview of the ReserveEats system.</i></p>
</div>

### 2.1 Backend Core (`reservation-api`)

Built on **Spring Boot 3.3.5**, the backend serves as the authoritative source of truth.

* **Security First**: Implements stateless authentication using **JSON Web Tokens (JWT)**. A custom `JwtAuthenticationFilter` intercepts requests to enforce strict **Role-Based Access Control (RBAC)**, ensuring only authorized users can access sensitive endpoints.
* **Data Persistence**: Uses **H2 Database** in file mode (`jdbc:h2:file:./data/restaurantdb`) for reliable data storage that survives application restarts. A custom TCP Server configuration (port 9092) allows external tools to connect for debugging.
* **Business Logic Engine**: Encapsulates complex rules such as conflict detection, capacity planning, and operating hour validation within the Service layer, ensuring data integrity.

### 2.2 Frontend Client (`reservation-frontend`)

A modern Single Page Application (SPA) built with **Vue.js 3** and **Vite**.

* **Reactive UI**: Leverages the **Composition API** for managing complex state, such as multi-step reservation forms and live user sessions.
* **Visual Analytics**: Integrates **Chart.js** to render dynamic bar charts for administrative reporting.
* **Seamless Integration**: Uses **Axios** with global interceptors to automatically handle JWT injection and standardized error responses.

---

## 3. Compliance with Grading Criteria

This project has been meticulously developed to meet or exceed all course requirements.

### 3.1 API Design & Functionality

* **Domain Modeling**: Full lifecycle management of `Restaurant`, `Customer`, `Reservation`, and `Review` entities.
* **RESTful Compliance**:
  * Resource-oriented URLs (e.g., `/api/restaurants`, `/api/reservations`).
  * Semantic HTTP methods (GET, POST, DELETE, PUT).
  * Precise HTTP status codes (201 Created, 409 Conflict, 403 Forbidden).
* **Business Rules Implementation**:
  * **No Double Booking**: Advanced JPQL queries prevent overlapping reservations for the same table.
  * **Capacity Enforcement**: Automatically validates party size against table capacity.
  * **Operational Validity**: Rejects reservations outside of defined opening/closing hours or in the past.
  * **State Machine**: Strictly enforces valid status transitions (`PENDING` → `CONFIRMED` → `COMPLETED` / `CANCELLED`).

### 3.2 Clean Code & Quality Standards

* **Code Structure**: Service methods are refactored to be concise (< 25 lines), promoting readability and Single Responsibility Principle (SRP).
* **Naming Conventions**: Strict adherence to Java standards (PascalCase for classes, camelCase for methods/variables).
* **DTO Pattern**: Entities (`@Entity`) are isolated from the API layer. Data Transfer Objects (DTOs) are used exclusively for all requests and responses to prevent over-posting and information leakage.

### 3.3 System Architecture

* **Layered Separation**:
  * **Controller**: Handles HTTP, validation (`@Valid`), and DTO mapping.
  * **Service**: Executes business logic and transaction management (`@Transactional`).
  * **Repository**: Manages data access via Spring Data JPA.
* **Global Error Handling**: A centralized `GlobalExceptionHandler` (`@RestControllerAdvice`) captures exceptions and returns standardized JSON error responses.

### 3.4 Verification & Testing

* **Unit Testing**: Comprehensive **JUnit 5** tests with **Mockito** cover critical Service layer logic (12+ tests).
* **Integration Testing**: Validates the complete Spring Context loading and database interactions.

---

## 4. Advanced Features (Bonus)

The following advanced features have been implemented to enhance the system's value and technical depth:

1. **Loyalty Point System**:
   
   * **Mechanism**: A transactional process automatically awards loyalty points to customers upon the successful completion of a reservation.
   * **Visibility**: Points are tracked in the database and displayed prominently on the Customer Dashboard and Admin User Management screen.

2. **Admin Analytics Dashboard**:
   
   * **Feature**: A visual reporting tool replacing raw data tables.
   * **Tech**: Backend aggregates data using efficient SQL `GROUP BY` queries; Frontend renders interactive bar charts using Chart.js.

3. **Full-Stack Security Architecture**:
   
   * Implementation of a production-grade, stateless security model using Spring Security and JWT, protecting the API from unauthorized access.

4. **Review & Rating System**:
   
   * Allows verified customers to rate and review their dining experience after a completed reservation.

---

## 5. Getting Started

### One-Click Startup (Recommended)

A PowerShell automation script (`start_project.ps1`) is provided for rapid deployment.

1. Open PowerShell in the project root (`java-final-project`).
2. Run the script:
   
   ```powershell
   .\start_project.ps1
   ```

**Script Actions:**

1. **Clean**: Removes old database files to ensure a fresh state.
2. **Backend**: Builds and starts the Spring Boot API (Port 8080).
3. **Seed**: Automatically populates the database with sample Restaurants and an Admin account.
4. **Frontend**: Starts the Vite development server (Port 5173).
5. **Launch**: Opens the application in your default web browser.

### Manual Startup Guide

If you prefer granular control:

**1. Backend (Spring Boot)**

```bash
cd reservation-api
./mvnw spring-boot:run
# Server runs at http://localhost:8080
```

*To seed data manually, run: `.\reservation-api\init_data.ps1`*

**2. Frontend (Vue.js)**

```bash
cd reservation-frontend
npm install
npm run dev
# Client runs at http://localhost:5173
```

### Credentials

* **Administrator**:
  * Email: `admin@example.com`
  * Password: `admin123`
* **Customer**:
  * Register a new account via the "Book Now" wizard on the homepage.

---

## 6. Project Structure

```text
java-final-project/
├── docs/                        # Documentation & Architecture Assets
│   └── images/                  # Diagrams and Screenshots
├── reservation-api/             # [Backend] Spring Boot Application
│   ├── src/main/java/com/restaurant/
│   │   ├── config/              # Security, OpenAPI, & DB Configuration
│   │   ├── controller/          # REST API Controllers
│   │   ├── dto/                 # Data Transfer Objects (Request/Response)
│   │   ├── model/               # JPA Entities
│   │   ├── repository/          # Spring Data JPA Repositories
│   │   ├── security/            # JWT Filters & Auth Logic
│   │   └── service/             # Business Logic & Transactions
│   └── src/test/java/           # Unit & Integration Tests
├── reservation-frontend/        # [Frontend] Vue 3 + Vite Application
│   ├── src/
│   │   ├── views/               # Page Components (Admin, Customer, Login)
│   │   ├── services/            # Axios API Client Modules
│   │   └── components/          # Reusable UI Widgets
├── start_project.ps1            # Automated Deployment Script
├── api-tests.http               # Manual API Test Scenarios (VS Code)
└── README.md                    # Project Documentation
```

---

## 7. API Documentation

Interactive API documentation is generated automatically by **OpenAPI 3 (Swagger)**.

* **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
* **Usage**:
  1. Call `/api/auth/login` to obtain a JWT.
  2. Click "Authorize" and paste the token.
  3. Test any protected endpoint directly from the browser.