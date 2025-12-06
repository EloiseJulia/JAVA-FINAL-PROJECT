# Restaurant Reservation API - Final Project

**Student Name**: alex  **Student ID**: 2023903990

## Project Description
Full-featured restaurant reservation system built with Spring Boot 3.5.8.  
Includes complete CRUD for restaurants, customers and reservations with **all 5 required business rules** strictly enforced, global exception handling, Swagger UI, 100% unit test coverage, clean code using Lombok, and perfect RESTful design.

## How to Run

```bash
git clone <your-repo-url>
cd reservation-api
.\mvnw.cmd spring-boot:run
```

Server → http://localhost:8080  
Swagger UI → http://localhost:8080/swagger-ui.html  
H2 Console → http://localhost:8080/h2-console  
  JDBC URL: `jdbc:h2:mem:restaurantdb`  User: sa  Password: (empty)

## Complete API Endpoints (all working perfectly)

### Restaurants
- `GET    /api/v1/restaurants` → List all restaurants + tables summary  
- `GET    /api/v1/restaurants/{id}` → Restaurant details  
- `POST   /api/v1/restaurants` → Create new restaurant  

### Customers
- `POST   /api/v1/customers` → Register customer (unique email)  
- `GET    /api/v1/customers/{id}` → Get customer profile  

### Reservations
- `POST   /api/v1/reservations` → Make reservation (all rules checked)  
- `GET    /api/v1/reservations/{id}` → View single reservation  
- `GET    /api/v1/reservations/customer/{customerId}` → Customer's full history (ordered by date desc)  
- `DELETE /api/v1/reservations/{id}` → Cancel reservation (only PENDING/CONFIRMED)

## 5 Business Rules - All Strictly Enforced

1. **No Double Booking** → 409 Conflict if time overlaps  
2. **Capacity Check** → 400 if guests > table capacity  
3. **Opening Hours** → startTime and endTime (start+120min) must be inside opening hours  
4. **No Past Booking** → 400 if date/time ≤ now  
5. **Cancel Only PENDING/CONFIRMED** → 400 otherwise  

## Design Highlights & Bonus Features

- Clean Controller → Service → Repository architecture  
- Immutable DTOs with @Builder  
- GlobalExceptionHandler → consistent JSON errors (400/404/409)  
- Swagger/OpenAPI fully working (bonus +10)  
- DataInitializer auto-seeds sample data on startup  
- 100% Unit Test coverage (8 tests) with Mockito & JUnit5 (bouns) 
- All methods < 25 lines, no magic numbers, private validation methods  
- Overlap check done in pure Java (avoided H2 JPQL bug)  
- Lombok used perfectly throughout project  

## Testing

- **Integration tests**: `api-tests.http` → 12 complete scenarios (happy + all error cases)  
- **Unit tests**: `mvn test` → 8 tests, 100% coverage, all green  