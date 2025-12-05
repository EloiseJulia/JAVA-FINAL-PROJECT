# Restaurant Reservation System

## Project Overview

This project is a **Restaurant Reservation API** built using Spring Boot, designed to handle restaurant management, reservation management, and customer management. It enforces business rules such as no double-booking, capacity checks, and reservation within opening hours.

## Table of Contents

1. [Project Structure](#project-structure)
2. [Entities and Relationships](#entities-and-relationships)
3. [API Endpoints](#api-endpoints)
4. [How to Run](#how-to-run)

---

## Project Structure

The project follows the Clean Code principles with a clear separation of concerns:

- **Controller Layer:** Handles HTTP requests and responses.
- **Service Layer:** Business logic implementation.
- **Repository Layer:** Data access layer using Spring Data JPA.
- **DTOs:** Data Transfer Objects for request and response.
- **Entities:** Database models.
- **Exceptions:** Custom exceptions for business errors.
- **Utils:** Utility classes for common functionalities.

---

## Entities and Relationships

### Entities

1. **Restaurant**
   - Fields: `id`, `name`, `address`, `phone`, `openingTime`, `closingTime`
   - Relationships: One restaurant has multiple tables.

2. **DiningTable**
   - Fields: `id`, `capacity`, `table_number`, `restaurant`
   - Relationships: One table belongs to one restaurant.

3. **Reservation**
   - Fields: `id`, `createdAt`, `reservedDate`, `reservedTime`, `durationMinutes`, `numberOfGuests`, `status`, `customer`, `table`
   - Relationships: One reservation is for one table and belongs to one customer.

4. **Customer**
   - Fields: `id`, `name`, `email`, `phone`
   - Relationships: One customer can have multiple reservations.

### Relationships

- **Restaurant** (1) ——> **Table** (n)
- **Table** (1) ——> **Reservation** (n)
- **Customer** (1) ——> **Reservation** (n)

---

## API Endpoints

### Restaurant Management

- **GET /api/restaurants**  
  - View all restaurants.
- **GET /api/restaurants/{id}**  
  - View restaurant details (including tables).
- **GET /api/restaurants/{id}/availability**  
  - Check restaurant availability for a specific date.

### Reservation Management

- **POST /api/reservations**  
  - Create a new reservation.
- **GET /api/reservations/{id}**  
  - View reservation details.
- **DELETE /api/reservations/{id}**  
  - Cancel a reservation.
- **GET /api/customers/{id}/reservations/availability?date={{date}}&time={{time}}**  
  - View customer's reservation history.

### Customer Management

- **POST /api/customers**  
  - Register a new customer.
- **GET /api/customers/{id}**  
  - View customer profile.

## How to Run

1. Clone the repository:
    ```bash
   git clone https://gitee.com/professor_baptiste/java-final-project.git
   git checkout 2023905315
2. Navigate to the project directory:
    ```bash
    cd restaurant-reservation-system
3. Build and run the project:
    ```bash
    mvn spring-boot:run