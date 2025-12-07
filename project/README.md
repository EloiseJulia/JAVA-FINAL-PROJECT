# Restaurant Reservation System

A simple restaurant reservation management system built with Spring Boot.
It provides basic operations for Restaurants, Tables, Customers, and Reservations, including reservation validation and status management.

## Features

### Customers

* Get all customers
* Get a customer by ID

### Restaurants

* Create a restaurant
* Get restaurant by ID
* Get all restaurants

### Tables

* Create a table (linked to a restaurant)
* Get table by ID
* Get all tables

### Reservations

* Create a reservation with validation:

  * Cannot book in the past
  * Must be within restaurant opening hours
  * Table capacity must be enough
  * Prevent overlapping reservations
* Cancel a reservation
* Confirm a reservation
* Complete a reservation
* Get all reservations of a customer

## Project Structure

```
src/main/java/com/restaurant
 ├── controller        # REST API
 ├── service           # Business logic
 ├── repository        # JPA repositories
 ├── model             # Entities
 ├── dto               # Request/response DTOs
 └── exception         # Global exception handling
```

## How to Run

1. Build & start the service:

```
mvn spring-boot:run
```

2. Default server URL:

```
http://localhost:8080
```

## API Endpoints (summary)

### Restaurants

* `POST /restaurants` — Create a restaurant
  Request JSON: `{ "name": "Name", "address": "Addr", "phone": "123", "openingTime": "10:00", "closingTime": "22:00" }`
* `GET /restaurants` — Get all restaurants
* `GET /restaurants/{id}` — Get restaurant by ID

### Tables

* `POST /tables` — Create a table
  Request JSON: `{ "tableNumber": 1, "capacity": 4, "restaurantId": 1 }`
* `GET /tables` — Get all tables
* `GET /tables/{id}` — Get table by ID

### Customers

* `GET /customers` — Get all customers
* `GET /customers/{id}` — Get customer by ID

> Note: Add `POST /customers` if you need create-customer endpoint.

### Reservations

* `POST /reservations` — Create a reservation
  Request JSON: `{ "customerId": 1, "tableId": 1, "reservationTime": "2025-12-31T18:00:00", "guests": 2 }`
* `POST /reservations/{id}/cancel` — Cancel reservation
* `POST /reservations/{id}/confirm` — Confirm reservation (only PENDING)
* `POST /reservations/{id}/complete` — Complete reservation (only CONFIRMED)
* `GET /reservations/customer/{customerId}` — Get all reservations for a customer

## Validation & Business Rules

* Reservations cannot be created for past times.
* Reservation time must fall within the restaurant's openingTime (inclusive) and before closingTime (exclusive).
* Guests must be a positive integer and not exceed table capacity.
* Overlapping reservations for the same table are prevented (service checks existing reservations in the time window).
* Reservation state machine:

  * PENDING → CONFIRMED → COMPLETED
  * PENDING → CANCELLED
  * CONFIRMED → CANCELLED allowed (unless business rules forbid)
  * COMPLETED cannot be cancelled

## Error Handling

Global exception handler returns structured JSON errors. Example:

```
{
  "error": "BadRequest",
  "message": "Table already booked"
}
```

HTTP status codes used:

* 400 Bad Request — Validation or business rule violation
* 404 Not Found — Resource missing
* 409 Conflict — Business conflict (optional)
* 500 Internal Server Error — Unexpected errors

## Testing

* Use the provided `api-tests.http` (HTTP Client) for integration tests.
* Recommended test cases:

  * Create restaurant, table, customer
  * Create valid reservation
  * Attempt double-booking
  * Attempt booking outside opening hours
  * Attempt booking in the past
  * Attempt booking exceeding capacity
  * Cancel / confirm / complete reservation flows

## Tech Stack

* Spring Boot
* Spring Web
* Spring Data JPA
* H2 (default) or MySQL
* Maven

## Notes

* Controllers map to:

  * `/restaurants`
  * `/tables`
  * `/customers`
  * `/reservations`
* DTOs are used for request/response; entities are not exposed directly when possible.
* Improve: add `POST /customers` endpoint if creation is required by tests or clients.

## Author

Student ID: 2023901565
Name: Yogafire
