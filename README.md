# Restaurant Reservation API

## Author

- **Name:** Jim
- **Student ID:** 2023901704

## Project Description

A RESTful API for managing restaurant reservations built with Spring Boot 3.x. This system allows restaurants to manage tables, customers to make reservations, and ensures business rules like no double-booking are enforced.

## How to Run

1. Clone the repository
2. Navigate to project folder: `cd reservation-api`
3. Run: `mvn spring-boot:run`
4. API available at: http://localhost:8080
5. H2 Console: http://localhost:8080/h2-console

## API Endpoints

### Restaurants

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/restaurants | Get all restaurants |
| GET | /api/restaurants/{id} | Get restaurant by ID |
| POST | /api/restaurants | Create a restaurant |
| PUT | /api/restaurants/{id} | Update a restaurant |
| DELETE | /api/restaurants/{id} | Delete a restaurant |
| GET | /api/restaurants/{id}/tables | Get tables of a restaurant |
| GET | /api/restaurants/{id}/availability | Check availability |

### Tables

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/tables | Get all tables |
| GET | /api/tables/{id} | Get table by ID |
| POST | /api/tables | Create a table |
| PUT | /api/tables/{id} | Update a table |
| DELETE | /api/tables/{id} | Delete a table |

### Reservations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/reservations | Get all reservations |
| GET | /api/reservations/{id} | Get reservation by ID |
| POST | /api/reservations | Create a reservation |
| PUT | /api/reservations/{id} | Update a reservation |
| DELETE | /api/reservations/{id} | Cancel a reservation |
| PUT | /api/reservations/{id}/confirm | Confirm a reservation |
| PUT | /api/reservations/{id}/cancel | Cancel a reservation |
| PUT | /api/reservations/{id}/complete | Complete a reservation |

### Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/customers | Get all customers |
| GET | /api/customers/{id} | Get customer by ID |
| POST | /api/customers | Register a customer |
| PUT | /api/customers/{id} | Update customer info |
| DELETE | /api/customers/{id} | Delete a customer |
| GET | /api/customers/{id}/reservations | Get customer's reservations |

## Design Decisions

### Entity Relationships

*(To be completed as development progresses)*

```
Restaurant (1) ──── (N) Table (1) ──── (N) Reservation (N) ──── (1) Customer
```

### Business Rules

- **No double-booking:** Same table cannot be reserved for overlapping time slots
- **Capacity validation:** Number of guests must not exceed table capacity
- **Operating hours:** Reservations only allowed during restaurant opening hours
- **No past reservations:** Cannot book for dates/times in the past
- **Status flow:** PENDING → CONFIRMED → COMPLETED (or CANCELLED at any stage)

### Architecture

- **Controller Layer:** HTTP request handling, input validation
- **Service Layer:** Business logic implementation
- **Repository Layer:** Data access using Spring Data JPA
- **DTO Pattern:** Separate request/response objects from entities

## Challenges & Solutions

*(To be documented during development)*

## Tech Stack

- Java 21
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database (in-memory)
- Bean Validation
- Maven

---

*This project is developed as a final exam for Java course.*

