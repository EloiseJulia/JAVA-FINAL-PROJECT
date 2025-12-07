# Restaurant Reservation API

## Author

- **Name:** Jim
- **Student ID:** 2023901704

## Project Description

A RESTful API for managing restaurant reservations built with Spring Boot 3.x. This system allows restaurants to manage tables, customers to make reservations, and ensures business rules like no double-booking are enforced. The API includes JWT authentication, review system, and comprehensive Swagger documentation.

## How to Run

1. Clone the repository
2. Navigate to project folder: `cd reservation-api`
3. Run: `mvn spring-boot:run`
4. API available at: http://localhost:8080
5. Swagger UI: http://localhost:8080/swagger-ui.html
6. H2 Console: http://localhost:8080/h2-console

## API Endpoints

### Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | /api/auth/register | Register a new user | No |
| POST | /api/auth/login | Login and get JWT token | No |

### Restaurants

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/restaurants | Get all restaurants | No |
| GET | /api/restaurants/{id} | Get restaurant by ID | No |
| POST | /api/restaurants | Create a restaurant | No |
| PUT | /api/restaurants/{id} | Update a restaurant | No |
| DELETE | /api/restaurants/{id} | Delete a restaurant | No |
| GET | /api/restaurants/{id}/tables | Get tables of a restaurant | No |
| GET | /api/restaurants/{id}/availability | Check availability | No |

### Tables

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/tables | Get all tables | No |
| GET | /api/tables/{id} | Get table by ID | No |
| POST | /api/tables | Create a table | No |
| PUT | /api/tables/{id} | Update a table | No |
| DELETE | /api/tables/{id} | Delete a table | No |

### Reservations

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/reservations | Get all reservations | Yes |
| GET | /api/reservations/{id} | Get reservation by ID | Yes |
| POST | /api/reservations | Create a reservation | Yes |
| PUT | /api/reservations/{id} | Update a reservation | Yes |
| DELETE | /api/reservations/{id} | Cancel a reservation | Yes |
| PUT | /api/reservations/{id}/confirm | Confirm a reservation | Yes |
| PUT | /api/reservations/{id}/complete | Complete a reservation | Yes |

### Customers

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/customers | Get all customers | No |
| GET | /api/customers/{id} | Get customer by ID | No |
| POST | /api/customers | Register a customer | No |
| PUT | /api/customers/{id} | Update customer info | No |
| DELETE | /api/customers/{id} | Delete a customer | No |
| GET | /api/customers/{id}/reservations | Get customer's reservations | No |

### Reviews

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/reviews | Get all reviews | Yes |
| GET | /api/reviews/{id} | Get review by ID | Yes |
| POST | /api/reviews | Create a review | Yes |
| GET | /api/reviews/restaurants/{restaurantId} | Get reviews by restaurant | Yes |
| GET | /api/reviews/customers/{customerId} | Get reviews by customer | Yes |
| GET | /api/reviews/restaurants/{restaurantId}/average-rating | Get average rating | Yes |

## Authentication

The API uses JWT (JSON Web Token) for authentication. To access protected endpoints:

1. Register a new user via `POST /api/auth/register`
2. Login via `POST /api/auth/login` to receive a JWT token
3. Include the token in the `Authorization` header: `Bearer <token>`

Protected endpoints require a valid JWT token in the request header.

## Design Decisions

### Entity Relationships

```
Restaurant (1) ──── (N) Table (1) ──── (N) Reservation (N) ──── (1) Customer
                                                                    │
                                                                    │
                                                              (1) ──── (1) User
                                                                    │
                                                                    │
                                                              (1) ──── (1) Review
```

- **Restaurant** has many **Tables**
- **Table** belongs to one **Restaurant** and can have many **Reservations**
- **Reservation** belongs to one **Customer** and one **Table**
- **Customer** has one **User** (for authentication) and can have many **Reservations**
- **Review** has a one-to-one relationship with **Reservation** (only COMPLETED reservations can be reviewed)

### Business Rules

- **No double-booking:** Same table cannot be reserved for overlapping time slots
- **Capacity validation:** Number of guests must not exceed table capacity
- **Operating hours:** Reservations only allowed during restaurant opening hours
- **No past reservations:** Cannot book for dates/times in the past
- **Status flow:** PENDING → CONFIRMED → COMPLETED (or CANCELLED at any stage)
- **Review restriction:** Only COMPLETED reservations can have reviews
- **One review per reservation:** Each reservation can only have one review

### Architecture

- **Controller Layer:** HTTP request handling, input validation, Swagger documentation
- **Service Layer:** Business logic implementation, transaction management
- **Repository Layer:** Data access using Spring Data JPA
- **DTO Pattern:** Separate request/response objects from entities
- **Exception Handling:** Global exception handler with proper HTTP status codes
- **Security:** JWT-based authentication with Spring Security

## Tech Stack

- Java 21
- Spring Boot 3.2.0
- Spring Data JPA
- Spring Security
- H2 Database (in-memory)
- JWT (jjwt 0.12.3)
- Bean Validation
- SpringDoc OpenAPI (Swagger)
- Maven
- JUnit 5 & Mockito (for testing)

## Features

### Core Features
- Restaurant and table management
- Reservation management with business rule validation
- Customer management
- Availability checking

### Bonus Features
- **JWT Authentication:** User registration, login, and protected endpoints
- **Review System:** Rating and comment system for completed reservations
- **Swagger Documentation:** Interactive API documentation
- **Unit Tests:** Comprehensive test coverage for service layer

## Testing

API tests are available in `api-tests.http` file. The project includes unit tests for the service layer using JUnit 5 and Mockito.

---

*This project is developed as a final exam for Java course.*
