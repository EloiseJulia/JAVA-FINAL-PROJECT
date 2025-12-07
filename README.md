# Restaurant Reservation System API 🍽️

**Course:** Java Programming (OOP) - Spring Boot
**Instructor:** Prof. Baptiste Dupuis
**Author:** Jacob (Student ID: 2023905317)
**Branch:** 2023905317

---

## 🎯 1. Project Overview

This project implements a professional, **RESTful backend API** for a Restaurant Reservation System. It is designed to be the robust core service powering a digital booking platform.

The solution rigorously enforces all **5 mandatory business rules** and adheres strictly to **Clean Code principles**, with a clear separation of concerns across the architectural layers.

---

## 🛠️ 2. Technology Stack & Core Design

| Component       | Technology / Principle                          | Description                                             |
| :-------------- | :---------------------------------------------- | :------------------------------------------------------ |
| **Framework**   | Spring Boot 3.x / Java 21                       | Mandatory technical stack.                              |
| **Persistence** | Spring Data JPA / H2 Database                   | Used for data access and in-memory development.         |
| **Validation**  | Bean Validation (`@NotNull`, `@Min`, `@Future`) | Enforced primarily at the DTO input boundary.           |
| **Testing**     | JUnit 5 & Mockito (Bonus 1)                     | Comprehensive unit tests for the Service layer.         |
| **Design**      | RESTful / DTO Pattern                           | Consistent API design with strict entity encapsulation. |

## 2.5 Project Structure (Evidence of Clean Code)

The project structure strictly adheres to the principles of separation of concerns, which enhances maintainability and testability.

```
reservation
├── src/
│   ├── main/
│   │   ├── java/com/restaurant/reservation/
│   │   │   ├── controller/
│   │   │   │   ├── CustomerController.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ReservationController.java
│   │   │   │   └── RestaurantController.java
│   │   │   ├── dto/
│   │   │   │   ├── review/
│   │   │   │   │   ├── ReviewRequest.java
│   │   │   │   │   └── ReviewResponse.java
│   │   │   │   ├── AvailabilityResponse.java
│   │   │   │   ├── CustomerRequest.java
│   │   │   │   ├── CustomerResponse.java
│   │   │   │   ├── ReservationRequest.java
│   │   │   │   ├── ReservationResponse.java
│   │   │   │   ├── RestaurantRequest.java
│   │   │   │   ├── RestaurantResponse.java
│   │   │   │   ├── TableRequest.java
│   │   │   │   └── TimeSlotAvailability.java
│   │   │   ├── entity/
│   │   │   │   ├── Reservation.java
│   │   │   │   ├── ReservationStatus.java
│   │   │   │   ├── Restaurant.java
│   │   │   │   ├── Review.java
│   │   │   │   └── Table.java
│   │   │   ├── exception/
│   │   │   │   ├── ResourceConflictException.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   └── ValidationException.java
│   │   │   ├── repository/
│   │   │   │   ├── CustomerRepository.java
│   │   │   │   ├── ReservationRepository.java
│   │   │   │   ├── RestaurantRepository.java
│   │   │   │   ├── ReviewRepository.java
│   │   │   │   └── TableRepository.java
│   │   │   ├── service/
│   │   │   │   ├── CustomerService.java
│   │   │   │   ├── ReservationService.java
│   │   │   │   └── RestaurantService.java
│   │   │   └── ReservationApplication.java
// ... (rest of the structure remains the same)
```

---

## 📐 3. Key Design Decisions (The Grade Factor)

### 3.1 Strict DTO Encapsulation

**Implementation:** Dedicated `Request` and `Response` DTOs are used for all resources. The **Controller layer exclusively handles DTOs**, preventing internal JPA Entity objects from being exposed to the client.

### 3.2 Robust Custom Exception Handling

All business rule violations are handled using custom exceptions and mapped to appropriate HTTP status codes via a central `@RestControllerAdvice` component.

**Mapping Strategy:** The custom exceptions implemented (`ResourceConflictException`, `ResourceNotFoundException`, `ValidationException`) allow for precise error signaling: **409** for concurrency/status errors, **404** for missing resources, and **400** for input/business constraint violations.

### 3.3 Flexible Validation Strategy (POST vs. PATCH)

The Controller implements a **dual validation approach** to reconcile strict DTO constraints (`@Future`, `@NotNull`) with the need for flexible partial updates (`PATCH`).

- **`POST` methods** use DTO **`@Valid`** for strict initial checks.
- **`PATCH` methods** **remove `@Valid`** to allow partial updates, transferring full validation responsibility to the **Service layer** to correctly handle business rules (e.g., status changes, only updating provided fields).

### 3.4 Availability Check and Conflict Detection

The system ensures accurate booking by implementing a time conflict check based on a fixed reservation duration.

- **Design Assumption:** A fixed reservation duration of **90 minutes** is assumed for every booking.
- **Logic:** Availability is determined by checking if any existing reservation on the target table (`T`) on the target date (`D`) **overlaps** with the new reservation time window `[NewTime, NewTime + 90 min)`. This logic is implemented using efficient JPA queries to avoid concurrent booking issues.

---

## 🛑 4. Business Rules Enforcement

All five mandatory business rules are enforced within the `ReservationService` layer.

1.  **No Double-Booking:** Checks for time overlap for the same table, throwing `ResourceConflictException` (**409**) if a conflict exists.
2.  **Capacity Validation:** Ensures `guests` is within the selected `Table.capacity`, throwing `ValidationException` (**400**) otherwise.
3.  **Operating Hours:** Verifies the reservation time is strictly within the restaurant's `openTime` and `closeTime`, throwing `ValidationException` (**400**).
4.  **No Past Reservations:** Checks that the booking is not for a past date/time, throwing `ValidationException` (**400**).
5.  **Cancellation Rules:** Only allows cancellation of reservations with `PENDING` or `CONFIRMED` status. Invalid transitions throw `ResourceConflictException` (**409**).

---

## 🏆 5. Bonus Features Implemented

### 5.1 Unit Tests (Bonus 1)

- **(Implemented)** Comprehensive unit tests were developed for the core Service layer using JUnit 5 and Mockito, covering all business rule success and failure scenarios.

### 5.2 Review System (Bonus 3)

- **(Implemented)** The system includes a dedicated Review module that adds significant complexity and value, requiring the completion of the reservation lifecycle.
- **Review Constraints**: Reviews can only be created for reservations that are in a **COMPLETED** status and have **not been reviewed yet**. Invalid attempts throw `ValidationException` (400) or `ResourceConflictException` (409).
- **Average Rating**: The service dynamically maintains and updates the **`averageRating`** and **`reviewCount`** for the associated Restaurant whenever a new review is submitted.

---

## 🚧 6. Technical Challenges & Solutions

| Challenge                    | Solution Implemented                                                                                                                                                                                             |
| :--------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Clean Code Method Length** | Strictly enforced the **≤ 25 line method length** rule by decomposing complex validation logic (the 5 business rules) into smaller, private, single-responsibility methods within the `ReservationService`.      |
| **JPA Time Overlap Query**   | Designed precise query logic within the `ReservationRepository` to handle the time-range overlap (New Start \< Existing End AND New End \> Existing Start) effectively, addressing a common concurrency pitfall. |
| **API Test Stability**       | Ensured the `api-tests.http` file remained robust by implementing custom JavaScript scripts to reliably capture and pass dynamic variables (like `restaurant1Id`) between sequential requests.                   |

---

## 🚀 7. How to Run & Test

1.  **Clone Branch:** Ensure you are on the correct branch: `git checkout 2023905317`.
2.  **Compile & Run:** Execute the application using Maven: `mvn clean install` followed by `mvn spring-boot:run`.
3.  **API Testing:** Execute all requests in the **`api-tests.http`** file sequentially to verify all Happy Paths and business rule violations, including the full **Bonus 3 lifecycle** (Reservation -\> PATCH Date -\> Complete -\> Review).

---

## 📝 8. API Endpoints

All endpoints follow RESTful conventions. Base URL: `/api`。

| URL Path                                  | HTTP Method | Description                                                           | Status Code Notes              |
| :---------------------------------------- | :---------- | :-------------------------------------------------------------------- | :----------------------------- |
| `/restaurants`                            | `POST`      | Create a new restaurant.                                              | 201 Created / 400              |
| `/restaurants/{id}/tables`                | `POST`      | Create a new table for a restaurant.                                  | 201 Created / 404              |
| `/restaurants/{id}/availability?date=...` | `GET`       | Check available time slots (Core Feature).                            | 200 OK                         |
| `/customers`                              | `POST`      | Register a new customer (Email unique check).                         | 201 Created / **409 Conflict** |
| `/customers/{id}/reservations`            | `GET`       | Query customer's reservation history (Core Query).                    | 200 OK / 404                   |
| `/reservations`                           | `POST`      | Create a new reservation.                                             | 201 Created / **400 / 409**    |
| `/reservations/{id}`                      | `PATCH`     | **Update reservation details (Partial update).**                      | 200 OK / 400 / 404             |
| `/reservations/{id}/cancel`               | `PATCH`     | Cancel an existing reservation.                                       | 200 OK / **409 Conflict**      |
| `/reservations/{id}/complete`             | `PATCH`     | **Manually complete** an existing reservation (Bonus 3 Prerequisite). | 200 OK / **409 Conflict**      |
| `/reservations/{id}/reviews`              | `POST`      | Create a new Review for a **COMPLETED** reservation (Bonus 3).        | 201 Created / **400 / 409**    |

---

_(End of README.md)_
