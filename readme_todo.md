# Project Roadmap & Todo List

This document tracks the development progress of the Restaurant Reservation System.

## 🚀 Phase 1: Setup & Configuration
- [ ] **Task 1: Project Initialization**
    - [ ] Initialize Spring Boot project (Web, JPA, H2, Validation).
    - [ ] Setup `.gitignore` for Java/Maven/IDE.
    - [ ] **Action Required**: Create and switch to student ID branch (e.g., `git checkout -b YOUR_ID`).
- [ ] **Task 2: Application Configuration**
    - [ ] Configure `application.properties` for H2 database, logging, and JPA settings.
    - [ ] Verify application starts successfully.

## 🏗️ Phase 2: Domain Modeling (Entities)
- [ ] **Task 3: Restaurant Entity**
    - [ ] Define `Restaurant` class (name, address, phone, opening hours).
    - [ ] Configure JPA annotations (`@Entity`, `@Id`, etc.).
- [ ] **Task 4: Table Entity**
    - [ ] Define `Table` class (table number, capacity).
    - [ ] Establish `OneToMany` relationship with `Restaurant`.
- [ ] **Task 5: Customer Entity**
    - [ ] Define `Customer` class (firstName, lastName, email, phone).
    - [ ] Ensure email uniqueness constraint.
- [ ] **Task 6: Reservation Entity & Status**
    - [ ] Define `ReservationStatus` enum (PENDING, CONFIRMED, CANCELLED).
    - [ ] Define `Reservation` class (dateTime, guestCount, status).
    - [ ] Establish relationships (`ManyToOne` with Customer and Table).

## 💾 Phase 3: Data Access Layer
- [ ] **Task 7: Repositories**
    - [ ] Create `RestaurantRepository`, `TableRepository`, `CustomerRepository`, `ReservationRepository`.
    - [ ] Add custom query methods (e.g., find overlapping reservations).

## 🛠️ Phase 4: Infrastructure (DTOs & Exceptions)
- [ ] **Task 8: DTO Structure**
    - [ ] Create DTO packages (`request`, `response`).
    - [ ] Create base DTOs for Restaurant and Customer to decouple API from Entities.
- [ ] **Task 9: Global Exception Handling**
    - [ ] Create custom exceptions (`ResourceNotFoundException`, `ConflictException`, `ValidationException`).
    - [ ] Implement `@RestControllerAdvice` global handler.
    - [ ] Define standard `ErrorResponse` structure.

## 🧠 Phase 5: Business Logic (Services)
- [ ] **Task 10: Restaurant Service**
    - [ ] Implement create/get/update methods for Restaurants.
    - [ ] Implement logic to add Tables to Restaurants.
- [ ] **Task 11: Customer Service**
    - [ ] Implement customer registration and profile retrieval.
    - [ ] Validate email format and uniqueness.
- [ ] **Task 12: Reservation Service - Basic**
    - [ ] Implement basic creation logic (saving to DB without complex checks).
    - [ ] Implement retrieval by ID.
- [ ] **Task 13: Availability Logic (The Hard Part)**
    - [ ] Implement `checkAvailability` method.
    - [ ] **Rule**: No double-booking (time slot overlap).
    - [ ] **Rule**: Capacity check (guests <= table capacity).
    - [ ] **Rule**: Opening hours check.
- [ ] **Task 14: Reservation State Management**
    - [ ] Implement cancellation logic (only PENDING/CONFIRMED can be cancelled).
    - [ ] Implement history retrieval for customers.

## 🔌 Phase 6: API Layer (Controllers)
- [ ] **Task 15: Restaurant Controller**
    - [ ] Expose endpoints: `GET /restaurants`, `POST /restaurants`, `GET /restaurants/{id}`.
- [ ] **Task 16: Customer Controller**
    - [ ] Expose endpoints: `POST /customers`, `GET /customers/{id}`.
- [ ] **Task 17: Reservation Controller**
    - [ ] Expose endpoints: `POST /reservations`, `GET /reservations/{id}`, `DELETE /reservations/{id}`.
    - [ ] Apply `@Valid` for input validation.

## 🧪 Phase 7: Testing & Quality
- [ ] **Task 18: API Testing (Happy Paths)**
    - [ ] Create `api-tests.http`.
    - [ ] Test flow: Create Restaurant -> Add Tables -> Register Customer -> Make Reservation.
- [ ] **Task 19: Edge Case Testing**
    - [ ] Add tests for: Double booking, Past dates, Capacity exceeded.
    - [ ] Verify proper Error Responses (400, 404, 409).

## 📚 Phase 8: Documentation
- [ ] **Task 20: Final Documentation**
    - [ ] Write `README.md` with project description, setup guide, and design decisions.
    - [ ] Final code review against Clean Code rules (method length, naming).

