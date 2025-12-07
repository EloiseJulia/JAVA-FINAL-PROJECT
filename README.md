# Restaurant Reservation System API

**Student:** Youheng Xu 徐有恒
**Student ID:** 2023901564
**Submitted:** December 7, 2025

## Overview

A complete restaurant reservation backend API built with Spring Boot 3 and Java 21.

### Core Features
- Restaurant, table, customer, and reservation management
- Full anti-double-booking protection (2-hour time slots)
- Capacity validation
- Proper HTTP status codes (201/400/404/409)
- Clean architecture with DTOs and custom exceptions

### Business Rules Enforced
- Same table cannot be booked twice in overlapping time → `409 Conflict`
- Guest count cannot exceed table capacity → `409 Conflict`
- Invalid IDs → `404 Not Found`
- Input validation → `400 Bad Request`

## How to Run
1. Run `com.restaurant.ReservationApiApplication`
2. Server starts at http://localhost:8080
3. Test data is automatically loaded at startup

## API Testing
Open `api-tests.http` and click "Send Request":
- Success → 201 Created
- Double booking → 409 Conflict
- Invalid ID → 404 Not Found
- Exceed capacity → 409 Conflict

## Technical Decisions
- Used `record` for immutable DTOs
- Custom exceptions + `@RestControllerAdvice` for clean error handling
- `@Query` in `ReservationRepository` for efficient overlap detection
- Test data initialized with `@PostConstruct`
- All commit messages and comments in English as required

## Git Workflow
- Branch name:2023901564
- 15+ meaningful English commits showing incremental development
- Final submission before deadline: December 7, 2025 23:42

## Acknowledgement

Thank you, Professor Baptiste, for this challenging and rewarding final project.  
It has greatly deepened my understanding of Spring Boot, clean architecture, RESTful API design, and professional Git workflow.  
Your clear requirements and detailed feedback throughout the semester have been invaluable.

Project completed and fully functional. Ready for grading.