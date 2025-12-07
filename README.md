# Restaurant Reservation System API

**Student:** [Youheng Xu 徐有恒]  
**Student ID:** [2023901564]  
**Submitted:** December 7, 2025

## Overview

A complete restaurant reservation backend API built with Spring Boot 3 and Java 21.

### Core Features Implemented
- Restaurant and table management
- Customer registration and profile
- Reservation creation with full business rule enforcement
- Anti-double-booking protection (2-hour time slots)
- Capacity validation
- Proper HTTP status codes and error handling
- Clean architecture (Controller → Service → Repository)
- DTOs used (never expose JPA entities)
- Global exception handler with unified JSON error format

### Business Rules Enforced
- Same table cannot be booked twice in overlapping time → `409 Conflict`
- Guest count cannot exceed table capacity → `409 Conflict`
- Invalid table/customer ID → `404 Not Found`
- Input validation → `400 Bad Request`

## How to Run

1. Make sure Java 21 and Maven are installed
2. Run the main class: `com.restaurant.ReservationApiApplication`
3. Server starts on http://localhost:8080
4. Test data is automatically inserted at startup (DataInitializer)

## API Testing (api-tests.http)

Open `api-tests.http` and click "Send Request" on each test:

```http
POST /api/reservations → 201 Created (success)
POST /api/reservations (overlapping time) → 409 Conflict
POST /api/reservations (invalid tableId) → 404 Not Found
POST /api/reservations (exceed capacity) → 409 Conflict