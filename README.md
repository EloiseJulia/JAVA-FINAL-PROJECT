# Restaurant Reservation API

![Java](https://img.shields.io/badge/Java-21-orange.svg) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg) ![Vue.js](https://img.shields.io/badge/Vue.js-3-green.svg) ![License](https://img.shields.io/badge/License-MIT-blue.svg) ![Build Status](https://img.shields.io/badge/Build-Passing-success.svg) ![Tests](https://img.shields.io/badge/Tests-12%20Passed-success.svg)

> A professional-grade RESTful API and modern Frontend for restaurant management, reservation scheduling, and customer engagement. Built with Spring Boot 3, Vue.js 3, and modern software engineering practices.

**Author:** Elvis  
**ID:** 2023905417

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
  - [Core Capabilities](#core-capabilities)
  - [Advanced Features (Frontend & Admin)](#advanced-features-frontend--admin)
  - [Bonus Features](#bonus-features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [One-Click Startup](#one-click-startup-recommended)
  - [Manual Installation](#manual-installation)
- [API Documentation](#api-documentation)
- [Business Rules](#business-rules)
- [Testing](#testing)
- [Compliance & Standards](#compliance--standards)
- [Project Structure](#project-structure)

---

## Overview

The **Restaurant Reservation System** is a comprehensive full-stack solution designed to digitize the dining experience. It serves as the core engine for a restaurant chain, enabling:

- **Customers** to browse restaurants, check real-time availability, book tables, and earn loyalty points.
- **Restaurant Managers** to configure seating layouts, manage bookings, and view analytics.
- **System Administrators** to oversee the entire platform via a dedicated dashboard.

This project demonstrates enterprise-level application development, featuring secure authentication, strict business logic validation, and a clean, layered architecture.

---

## Features

### Core Capabilities

- **Restaurant Management:** Create and manage restaurant profiles, including detailed table configurations (capacity, naming).
- **Intelligent Reservations:**
  - Real-time table availability checking.
  - Conflict-free booking engine (prevents double-booking).
  - Full lifecycle management: `PENDING` -> `CONFIRMED` -> `COMPLETED` / `CANCELLED`.
- **Customer Profile:** Secure registration, login, and history tracking.

### Advanced Features (Frontend & Admin)

- **Modern SPA Frontend:** Built with Vue 3 and Bootstrap, offering a responsive and beautiful user experience.
  - **Hero Banner** and visual restaurant cards.
  - **Step-by-step Booking Wizard** for guests (auto-registration).
- **Admin Dashboard:** A secure portal for administrators.
  - **User Management:** View and delete registered users.
  - **Analytics & Reporting:** Visual bar charts showing monthly reservation statistics per restaurant (using Chart.js).
- **Loyalty System:**
  - Customers earn **10 Loyalty Points** for every completed reservation.
  - Points are tracked and visible in the Admin Dashboard.

### Bonus Features

- **JWT Authentication:** Secure stateless authentication using JSON Web Tokens with Role-Based Access Control (RBAC).
- **Review System:** Verified reviews for completed reservations (1-5 Star Rating).
- **Unit Testing:** Comprehensive Service-layer tests using JUnit 5 and Mockito.
- **API Documentation:** Integrated Swagger UI (OpenAPI 3.0).

---

## Technology Stack

- **Backend:** Java 21, Spring Boot 3.3.5, Spring Data JPA, Spring Security 6
- **Database:** H2 (File-based persistence for development)
- **Frontend:** Vue.js 3, Vite, Bootstrap 5, Axios, Chart.js
- **Security:** JWT (JSON Web Tokens)
- **Documentation:** SpringDoc OpenAPI 2.6.0
- **Build Tool:** Maven & npm

---

## Architecture（Backend Structure)

The application follows a strict **N-Tier Architecture** to ensure separation of concerns and maintainability.

<img src="file:///C:/Users/ELVIS/Desktop/java-final-project/docs/image.png" title="" alt="" data-align="left">

### Key Design Patterns

- **DTO Pattern:** Strict separation between internal Entities and external API models.
- **Repository Pattern:** Abstracted data access.
- **Global Exception Handling:** Unified error responses via `@RestControllerAdvice`.
- **Dependency Injection:** Loose coupling managed by Spring Context.

---

## Getting Started

### Prerequisites

- JDK 21 installed (`java -version`)
- Maven installed (or use wrapper)
- Node.js & npm installed (`node -v`)

### One-Click Startup (Recommended)

We provide a PowerShell script to automate the entire startup process, including cleaning old data, seeding fresh restaurant data, and launching both servers.

1. Open PowerShell in the project root.

2. Run the script:
   
   ```powershell
   ./start_project.ps1
   ```

3. The script will:
   
   - Reset the database.
   - Start the Backend (Spring Boot).
   - Seed initial data (3 Restaurants, Admin Account).
   - Start the Frontend (Vue).
   - Automatically open your browser to `http://localhost:5173`.

### Manual Installation

1. **Start Backend:**
   
   ```bash
   cd reservation-api
   mvn spring-boot:run
   ```
   
   *To seed data manually: Run `./reservation-api/init_data.ps1` in a separate terminal.*

2. **Start Frontend:**
   
   ```bash
   cd reservation-frontend
   npm install  # (First time only)
   npm run dev
   ```

### Admin Access

- **URL:** Click "Admin Login" on the frontend.
- **Email:** `admin@example.com`
- **Password:** `admin123`

---

## API Documentation

Once the backend is running, access the interactive documentation:

👉 **[Swagger UI: http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

### Quick Reference

| Method | Endpoint                             | Description            | Access    |
|:------ |:------------------------------------ |:---------------------- |:--------- |
| `POST` | `/api/auth/login`                    | Authenticate & get JWT | Public    |
| `GET`  | `/api/restaurants`                   | List all restaurants   | Public    |
| `GET`  | `/api/restaurants/{id}/availability` | Check availability     | Public    |
| `POST` | `/api/reservations`                  | Book a table           | User      |
| `GET`  | `/api/reports/monthly`               | Get monthly stats      | **Admin** |

---

## Business Rules

The system strictly enforces the following logic:

1. **No Double Booking:** A table cannot be reserved if it overlaps with an existing `PENDING` or `CONFIRMED` reservation.
2. **Capacity Checks:** Party size must be $\le$ Table Capacity.
3. **Operating Hours:** Reservations must fall strictly within the restaurant's `openingTime` and `closingTime`.
4. **Date Logic:** Reservations must be in the future. Start and End times must be on the same calendar day.
5. **Status Workflow:** `PENDING` -> `CONFIRMED` -> `COMPLETED` (Points Awarded) or `CANCELLED`.

---

## Testing

### Automated Tests

Run the full suite of unit tests:

```bash
cd reservation-api
mvn test
```

*Includes 12 tests verifying Service logic (conflicts, capacity, timing) and Context loading.*

### Manual Verification

An `api-tests.http` file is provided for use with the **VS Code REST Client** extension. It contains a complete scripted scenario.

---

## Compliance & Standards

This project adheres to the strict academic and clean code standards set forth in the requirements:

- **Clean Code:**
  - No methods > 25-35 lines.
  - No magic numbers (constants used).
  - Clear `PascalCase` (Classes) and `camelCase` (Methods) naming.
- **Best Practices:**
  - Fields are `private`.
  - Entities are never exposed directly (DTOs used everywhere).
  - `Transactional` annotations ensure data integrity.
- **Git Workflow:**
  - 10+ meaningful commits with clear English messages.
  - Logical progression of development.

---

## Project Structure

```
java-final-project/
├── reservation-api/             # Backend (Spring Boot)
│   ├── src/main/java/com/restaurant/
│   │   ├── config/              # Security & OpenAPI Config
│   │   ├── controller/          # REST API Endpoints
│   │   ├── dto/                 # Data Transfer Objects
│   │   ├── model/               # JPA Entities
│   │   ├── repository/          # Database Interfaces
│   │   ├── security/            # JWT Auth
│   │   └── service/             # Business Logic
│   └── src/test/java/           # JUnit Tests
├── reservation-frontend/        # Frontend (Vue 3)
│   ├── src/
│   │   ├── views/               # Page Components (Login, Dashboard, Booking)
│   │   ├── services/            # API Client (Axios)
│   │   └── router/              # Vue Router
└── start_project.ps1            # One-click startup script
```

---
