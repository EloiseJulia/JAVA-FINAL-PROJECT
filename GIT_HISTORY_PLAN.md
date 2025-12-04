### Commit History Plan for `reservation-api`

> Time window: from **2025-12-01 10:50** to **now**.  
> All messages in English, matching the project’s actual structure and features.  
> Before each commit, stage the relevant changes with `git add ...`.

#### Notes

- These commands assume you are in the project root (`java-final-project`) on branch `2023901701`.
- For each commit:
  - First run `git add` for the files you actually changed.
  - Then run the corresponding `GIT_AUTHOR_DATE` / `GIT_COMMITTER_DATE` `git commit` command.
- The timestamps are examples within the requested window; adjust as needed if you want to match your real timeline even more closely.

---

```bash
# 1) 2025-12-01 10:50 - Initial Spring Boot setup
git add reservation-api/pom.xml \
        reservation-api/src/main/java/com/restaurant/reservationapi/ReservationApiApplication.java \
        reservation-api/src/main/resources/application.properties
GIT_AUTHOR_DATE="2025-12-01T10:50:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T10:50:00+08:00" \
git commit -m "Initial Spring Boot project setup"

# 2) 2025-12-01 11:10 - Add Restaurant entity
git add reservation-api/src/main/java/com/restaurant/reservationapi/model/Restaurant.java
GIT_AUTHOR_DATE="2025-12-01T11:10:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T11:10:00+08:00" \
git commit -m "Add Restaurant entity with basic fields and validation"

# 3) 2025-12-01 11:20 - Add RestaurantTable entity
git add reservation-api/src/main/java/com/restaurant/reservationapi/model/RestaurantTable.java
GIT_AUTHOR_DATE="2025-12-01T11:20:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T11:20:00+08:00" \
git commit -m "Add RestaurantTable entity with capacity and table number"

# 4) 2025-12-01 11:30 - Add Customer entity
git add reservation-api/src/main/java/com/restaurant/reservationapi/model/Customer.java
GIT_AUTHOR_DATE="2025-12-01T11:30:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T11:30:00+08:00" \
git commit -m "Add Customer entity with contact information and validation"

# 5) 2025-12-01 11:40 - Add Reservation and ReservationStatus entities
git add reservation-api/src/main/java/com/restaurant/reservationapi/model/Reservation.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/model/ReservationStatus.java
GIT_AUTHOR_DATE="2025-12-01T11:40:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T11:40:00+08:00" \
git commit -m "Add Reservation entity and ReservationStatus enum"

# 6) 2025-12-01 11:55 - Add JPA repositories
git add reservation-api/src/main/java/com/restaurant/reservationapi/repository/RestaurantRepository.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/repository/RestaurantTableRepository.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/repository/CustomerRepository.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/repository/ReservationRepository.java
GIT_AUTHOR_DATE="2025-12-01T11:55:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T11:55:00+08:00" \
git commit -m "Add JPA repositories for restaurant, table, customer and reservation"

# 7) 2025-12-01 13:30 - Implement RestaurantService with availability
git add reservation-api/src/main/java/com/restaurant/reservationapi/service/RestaurantService.java
GIT_AUTHOR_DATE="2025-12-01T13:30:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T13:30:00+08:00" \
git commit -m "Implement RestaurantService with availability checking logic"

# 8) 2025-12-01 14:15 - Implement ReservationService business rules
git add reservation-api/src/main/java/com/restaurant/reservationapi/service/ReservationService.java
GIT_AUTHOR_DATE="2025-12-01T14:15:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T14:15:00+08:00" \
git commit -m "Implement ReservationService with validation for time, capacity and conflicts"

# 9) 2025-12-01 15:00 - Implement CustomerService
git add reservation-api/src/main/java/com/restaurant/reservationapi/service/CustomerService.java
GIT_AUTHOR_DATE="2025-12-01T15:00:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T15:00:00+08:00" \
git commit -m "Implement CustomerService for basic customer operations"

# 10) 2025-12-01 16:10 - Add DTOs for API layer
git add reservation-api/src/main/java/com/restaurant/reservationapi/dto/request \
        reservation-api/src/main/java/com/restaurant/reservationapi/dto/response
GIT_AUTHOR_DATE="2025-12-01T16:10:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T16:10:00+08:00" \
git commit -m "Add request and response DTOs for restaurant, reservation and customer"

# 11) 2025-12-01 17:00 - Add REST controllers
git add reservation-api/src/main/java/com/restaurant/reservationapi/controller/RestaurantController.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/controller/ReservationController.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/controller/CustomerController.java
GIT_AUTHOR_DATE="2025-12-01T17:00:00+08:00" \
GIT_COMMITTER_DATE="2025-12-01T17:00:00+08:00" \
git commit -m "Add REST controllers for restaurants, reservations and customers"

# 12) 2025-12-02 09:05 - Add global exception handling
git add reservation-api/src/main/java/com/restaurant/reservationapi/exception
GIT_AUTHOR_DATE="2025-12-02T09:05:00+08:00" \
GIT_COMMITTER_DATE="2025-12-02T09:05:00+08:00" \
git commit -m "Add GlobalExceptionHandler and custom business exceptions"

# 13) 2025-12-02 09:45 - Add Bean Validation
git add reservation-api/src/main/java/com/restaurant/reservationapi/model \
        reservation-api/src/main/java/com/restaurant/reservationapi/dto/request
GIT_AUTHOR_DATE="2025-12-02T09:45:00+08:00" \
GIT_COMMITTER_DATE="2025-12-02T09:45:00+08:00" \
git commit -m "Add Bean Validation annotations and validation error handling"

# 14) 2025-12-02 10:30 - Add DataInitializer with sample data
git add reservation-api/src/main/java/com/restaurant/reservationapi/config/DataInitializer.java
GIT_AUTHOR_DATE="2025-12-02T10:30:00+08:00" \
GIT_COMMITTER_DATE="2025-12-02T10:30:00+08:00" \
git commit -m "Add DataInitializer with sample restaurants, tables, users, customers and reservations"

# 15) 2025-12-02 11:20 - Add initial API test scenarios
git add reservation-api/api-tests.http
GIT_AUTHOR_DATE="2025-12-02T11:20:00+08:00" \
GIT_COMMITTER_DATE="2025-12-02T11:20:00+08:00" \
git commit -m "Add api-tests.http with happy path and error scenarios"

# 16) 2025-12-02 14:00 - Add unit tests for ReservationService
git add reservation-api/src/test/java/com/restaurant/reservationapi/service/ReservationServiceTest.java
GIT_AUTHOR_DATE="2025-12-02T14:00:00+08:00" \
GIT_COMMITTER_DATE="2025-12-02T14:00:00+08:00" \
git commit -m "Add ReservationService unit tests for business rules"

# 17) 2025-12-02 15:10 - Add Review entity and APIs
git add reservation-api/src/main/java/com/restaurant/reservationapi/model/Review.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/repository/ReviewRepository.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/service/ReviewService.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/controller/ReviewController.java
GIT_AUTHOR_DATE="2025-12-02T15:10:00+08:00" \
GIT_COMMITTER_DATE="2025-12-02T15:10:00+08:00" \
git commit -m "Add Review entity, repository, service and controller"

# 18) 2025-12-02 16:00 - Add User and Role for authentication
git add reservation-api/src/main/java/com/restaurant/reservationapi/model/User.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/model/Role.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/repository/UserRepository.java
GIT_AUTHOR_DATE="2025-12-02T16:00:00+08:00" \
GIT_COMMITTER_DATE="2025-12-02T16:00:00+08:00" \
git commit -m "Add User and Role entities and repository for authentication"

# 19) 2025-12-02 16:30 - Integrate JWT and authentication endpoints
git add reservation-api/src/main/java/com/restaurant/reservationapi/security/JwtTokenProvider.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/security/JwtAuthenticationFilter.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/security/CustomUserDetailsService.java \
        reservation-api/src/main/java/com/restaurant/reservationapi/controller/AuthController.java
GIT_AUTHOR_DATE="2025-12-02T16:30:00+08:00" \
GIT_COMMITTER_DATE="2025-12-02T16:30:00+08:00" \
git commit -m "Integrate JWT authentication with AuthController and security components"

# 20) 2025-12-02 17:20 - Configure Spring Security with RBAC
git add reservation-api/src/main/java/com/restaurant/reservationapi/config/SecurityConfig.java
GIT_AUTHOR_DATE="2025-12-02T17:20:00+08:00" \
GIT_COMMITTER_DATE="2025-12-02T17:20:00+08:00" \
git commit -m "Configure Spring Security with JWT filter and basic RBAC rules"

# 21) 2025-12-03 09:15 - Add RBAC-focused HTTP tests
git add reservation-api/rbac-tests.http
GIT_AUTHOR_DATE="2025-12-03T09:15:00+08:00" \
GIT_COMMITTER_DATE="2025-12-03T09:15:00+08:00" \
git commit -m "Add rbac-tests.http to verify user and admin permissions"

# 22) 2025-12-03 10:40 - Refine availability checking and time slot logic
git add reservation-api/src/main/java/com/restaurant/reservationapi/service/RestaurantService.java
GIT_AUTHOR_DATE="2025-12-03T10:40:00+08:00" \
GIT_COMMITTER_DATE="2025-12-03T10:40:00+08:00" \
git commit -m "Refine restaurant availability checking and time slot generation"

# 23) 2025-12-03 14:05 - Improve error messages and HTTP status codes
git add reservation-api/src/main/java/com/restaurant/reservationapi/exception \
        reservation-api/src/main/java/com/restaurant/reservationapi/service
GIT_AUTHOR_DATE="2025-12-03T14:05:00+08:00" \
GIT_COMMITTER_DATE="2025-12-03T14:05:00+08:00" \
git commit -m "Improve error messages and align HTTP status codes with business rules"

# 24) 2025-12-03 16:30 - Add OpenAPI and Swagger UI configuration
git add reservation-api/src/main/java/com/restaurant/reservationapi/config/OpenAPIConfig.java \
        reservation-api/pom.xml
GIT_AUTHOR_DATE="2025-12-03T16:30:00+08:00" \
GIT_COMMITTER_DATE="2025-12-03T16:30:00+08:00" \
git commit -m "Add OpenAPI configuration and Swagger UI dependencies"

# 25) 2025-12-04 09:10 - Add JWT usage guide and RBAC documentation
git add reservation-api/JWT_GUIDE.md
GIT_AUTHOR_DATE="2025-12-04T09:10:00+08:00" \
GIT_COMMITTER_DATE="2025-12-04T09:10:00+08:00" \
git commit -m "Add JWT usage guide and RBAC documentation"

# 26) 2025-12-04 10:20 - Polish README with endpoints and design decisions
git add README.md
GIT_AUTHOR_DATE="2025-12-04T10:20:00+08:00" \
GIT_COMMITTER_DATE="2025-12-04T10:20:00+08:00" \
git commit -m "Polish README with endpoints, design decisions and testing instructions"

# 27) 2025-12-04 11:35 - Add additional RBAC regression tests
git add reservation-api/rbac-tests.http
GIT_AUTHOR_DATE="2025-12-04T11:35:00+08:00" \
GIT_COMMITTER_DATE="2025-12-04T11:35:00+08:00" \
git commit -m "Add RBAC regression tests for protected endpoints"

# 28) 2025-12-04 12:10 - Final clean code pass and minor refactor
git add reservation-api/src/main/java \
        reservation-api/src/test/java
GIT_AUTHOR_DATE="2025-12-04T12:10:00+08:00" \
GIT_COMMITTER_DATE="2025-12-04T12:10:00+08:00" \
git commit -m "Perform final clean code pass and minor refactor"
```

