# Restaurant Reservation System with Review System
A Spring Boot RESTful API for managing restaurant reservations, built as the final project for Java Programming (OOP) - Spring Boot.

**Author Information:**
- **Name:** divid (高圣煜)
- **Student ID:** 2023901566
- **Course:** Java Programming - Spring Boot

## Project Overview
Simple restaurant reservation system with review feature (bonus).

## How to Run
1. Clone the project
2. Run: `mvn spring-boot:run`
3. Access API: http://localhost:8080/api

## API Endpoints

### Customers
- POST `/api/customers` - Register customer

### Restaurants
- GET `/api/restaurants` - Get all restaurants (with average ratings)

### Reservations
- POST `/api/reservations` - Create reservation
- PUT `/api/reservations/{id}/cancel` - Cancel reservation

### Reviews (Bonus Feature)
- POST `/api/reviews` - Create review for completed reservation
- GET `/api/restaurants/{id}/reviews` - Get restaurant reviews

## Business Rules
1. No double booking
2. Cannot exceed table capacity
3. Cannot book in the past
4. Can only review completed reservations
5. Cannot review same reservation twice
6. Rating must be 1-5 stars

## Test Data
- Restaurant: Pasta Palace (2 tables)
- Customer: John Smith
- One completed reservation (ID: 1) for testing reviews

## Testing
Use `api-tests.http` to test all scenarios.
