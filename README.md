# Restaurant Reservation API

## Author
- **Name**: Ray  
- **Student ID**: 2023900901

## Project Description
This is a RESTful API for managing restaurant reservations. The system allows:
- Customers to register and view their reservation history
- Restaurants to manage tables and operating hours
- Users to check table availability and create/cancel reservations
- Enforcement of core business rules (no double-booking, capacity limits, etc.)

All endpoints follow REST conventions and return meaningful JSON responses with appropriate HTTP status codes.

## How to Run
1. Clone the repository  
2. Navigate to the project folder  
3. Build and run with Maven:
   ```bash
   mvn spring-boot:run
   ```
4. The API will be available at: `http://localhost:8080`

**Dependencies**:
- Java 21
- Maven
- H2 Database (in-memory, no setup required)

## API Endpoints

### 🍽️ Restaurants
| Method | Endpoint                              | Description                          |
|--------|---------------------------------------|--------------------------------------|
| `GET`  | `/api/restaurants`                    | Get all restaurants                  |
| `GET`  | `/api/restaurants/{id}`               | Get restaurant details (with tables) |
| `GET`  | `/api/restaurants/{id}/availability?date=YYYY-MM-DD` | Check available tables on a specific date |

### 👤 Customers
| Method | Endpoint                 | Description             |
|--------|--------------------------|-------------------------|
| `POST` | `/api/customers`         | Register a new customer |
| `GET`  | `/api/customers/{id}`    | Get customer profile    |

### 📅 Reservations
| Method   | Endpoint                          | Description                     |
|----------|-----------------------------------|---------------------------------|
| `POST`   | `/api/reservations`               | Create a new reservation        |
| `GET`    | `/api/reservations/{id}`          | Get reservation details         |
| `DELETE` | `/api/reservations/{id}`          | Cancel a reservation            |
| `GET`    | `/api/reservations/customer/{id}` | View customer's reservation history |

### ⭐ Reviews (Bonus 3)
| Method | Endpoint             | Description                  |
|--------|----------------------|------------------------------|
| `POST` | `/api/reviews`       | Create a review for a restaurant |
| `GET`  | `/api/reviews/{id}`  | Get review details           |

> **Note**: Reviews can only be created by customers who have a **COMPLETED** reservation at the restaurant.

### 🔧 Utility
| Method | Endpoint                              | Description                          |
|--------|---------------------------------------|--------------------------------------|
| `POST` | `/api/reservations/{id}/complete`     | Mark a reservation as COMPLETED (for testing Bonus 3) |

## Business Rules Enforced
- ✅ **No double-booking**: Same table cannot be reserved in overlapping 2-hour time slots
- ✅ **Capacity check**: Number of guests ≤ table capacity
- ✅ **Operating hours**: Reservations only allowed during restaurant's open hours
- ✅ **No past reservations**: Cannot book for dates/times in the past
- ✅ **Cancellation rules**: Only PENDING or CONFIRMED reservations can be cancelled
- ✅ **Review rules**: Only customers with COMPLETED reservations can leave reviews

## Design Decisions

### Entity Relationships
- `Restaurant` → has many → `Table`
- `Table` → belongs to → `Restaurant`
- `Reservation` → belongs to → `Customer` and `Table`
- `Review` → belongs to → `Customer` and `Restaurant`

### Time Slot Strategy
- Reservations are aligned to **2-hour blocks** (e.g., 18:00–20:00)
- Conflict detection checks for **time overlap** within these blocks

### Status Flow for Reservations
```
PENDING → CONFIRMED → COMPLETED
        ↘ CANCELLED
```

### Layered Architecture
- **Controller**: Handles HTTP requests/responses (only)
- **Service**: Contains all business logic and validation
- **Repository**: Manages data access (Spring Data JPA)
- **DTOs**: Used for all input/output (entities never exposed)
- **Exception Handling**: Global `@RestControllerAdvice` with custom exceptions

## Challenges & Solutions

- **Double-Booking Prevention**:  
  Implemented custom JPQL query to check for overlapping reservations within 2-hour time slots.

- **Lazy Loading Issues**:  
  Used explicit fetch joins (`@EntityGraph`) and DTO conversion in service layer to avoid `LazyInitializationException`.

- **Review System Validation**:  
  Added a custom JPQL query to verify that a customer has a COMPLETED reservation before allowing a review.

- **Time Alignment**:  
  Created `TimeSlotHelper` utility to normalize reservation times to 2-hour blocks (e.g., 19:30 → 18:00).

## Testing
- Comprehensive `api-tests.http` included with **16+ test cases**
- Covers all happy paths and business rule violations (400, 404, 409 errors)
- Tested using VS Code REST Client

## Bonus Features Implemented
- ✅ **Bonus 1: Unit Tests (JUnit 5)**  
  Service layer tests with Mockito (5+ meaningful tests)
- ✅ **Bonus 3: Review System**  
  Customers can leave 1–5 star reviews after completing a reservation
- ✅ **Bonus 4: Swagger/OpenAPI**  
  API documentation available at `/swagger-ui.html`

> ❌ **Bonus 2 (JWT Authentication) was not implemented**

## Git Workflow
- Developed incrementally with **15+ meaningful commits**
- All commit messages in English and descriptive
- Work done on branch: `YOUR_STUDENT_ID_HERE`

## Technologies Used
- Spring Boot 3.5.8
- Spring Web, Spring Data JPA, Validation
- H2 Database (in-memory)
- JUnit 5 + Mockito (for tests)
- SpringDoc OpenAPI (for documentation)
```

---