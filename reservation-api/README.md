# Restaurant Reservation API

## Author

- Name: [Your Name]
- Student ID: [Your ID]

## Project Description

A Spring Boot 3 REST API for managing restaurants, tables, customers, and reservations. It enforces core business rules: no double-booking, capacity limits, opening hours, and no past reservations.

## How to Run

1. Install Java 21 and Maven.
2. From the `reservation-api` folder run:

```bash
mvn spring-boot:run
```

3. The API will be available at `http://localhost:8080`.
4. You can use `api-tests.http` to exercise the endpoints.

## API Endpoints

### Restaurants

| Method | Endpoint                                      | Description                          |
|--------|-----------------------------------------------|--------------------------------------|
| POST   | `/api/restaurants`                            | Create a restaurant                  |
| GET    | `/api/restaurants`                            | Get all restaurants (summary)        |
| GET    | `/api/restaurants/{id}`                       | Get restaurant details (with tables) |
| GET    | `/api/restaurants/{id}/availability?date=...` | Get availability for a given date    |

### Tables

| Method | Endpoint                                 | Description                        |
|--------|------------------------------------------|------------------------------------|
| POST   | `/api/restaurants/{restaurantId}/tables` | Create table under restaurant      |
| GET    | `/api/restaurants/{restaurantId}/tables` | List tables of a restaurant        |
| GET    | `/api/tables/{id}`                       | Get single table                   |

### Customers

| Method | Endpoint                           | Description                     |
|--------|------------------------------------|---------------------------------|
| POST   | `/api/customers`                   | Register a customer             |
| GET    | `/api/customers/{id}`              | Get customer profile            |
| GET    | `/api/customers/{id}/reservations` | Get customer's reservation list |

### Reservations

| Method | Endpoint                         | Description             |
|--------|----------------------------------|-------------------------|
| POST   | `/api/reservations`             | Create a reservation    |
| GET    | `/api/reservations/{id}`        | Get reservation details |
| POST   | `/api/reservations/{id}/cancel` | Cancel a reservation    |

## Design Decisions

- **Entities**: `Restaurant`, `Table`, `Customer`, `Reservation`, `ReservationStatus` enum.
- **Relationships**:
  - A restaurant has many tables; a table belongs to one restaurant.
  - A reservation is for one table and one customer.
  - A customer can have many reservations.
- **Business Rules Enforcement**:
  - Capacity check: reservation guest count must not exceed table capacity.
  - No past reservations: service validates reservation time is in the future.
  - Opening hours: reservation time must fall within restaurant opening hours and leave room for a 2-hour slot.
  - No double-booking: overlapping reservations on the same table and slot are rejected.
  - Cancellation: only non-cancelled and non-completed reservations can be cancelled.

## Challenges & Solutions

- **Time slot conflicts**: solved by using 2-hour slots and querying overlapping reservations for the same table.
- **Consistent error handling**: implemented `BusinessException` hierarchy and `GlobalExceptionHandler` with clear JSON error responses.
- **Clean code**: applied short methods, meaningful names, and DTO pattern so controllers stay thin and services hold business logic.

{
  "cells": [],
  "metadata": {
    "language_info": {
      "name": "python"
    }
  },
  "nbformat": 4,
  "nbformat_minor": 2
}