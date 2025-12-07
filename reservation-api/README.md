# Restaurant Reservation API
Author: Wade  
ID: 2023903989

## Project Overview
A Spring Boot 3 / Java 21 REST API for managing restaurants, customers, and table reservations. It supports creating restaurants with table layouts, registering customers, booking and cancelling reservations, and enforces rules such as capacity limits, opening hours, and overlap prevention. DTOs are used at the API boundary with custom exceptions for clear error handling. H2 in-memory database is used for development.

## Technologies
- Java 21
- Spring Boot 3 (Web, Data JPA, Validation)
- H2 in-memory database
- Maven
- Jakarta Bean Validation

## API Endpoints
| Method | Endpoint | Description | Request Body |
| ------ | -------- | ----------- | ------------ |
| POST | /api/restaurants | Create restaurant with tables | `{ name, address, phoneNumber, openingTime, closingTime, tables:[{tableNumber,capacity}] }` |
| GET | /api/restaurants | List all restaurants | – |
| GET | /api/restaurants/{id} | Get restaurant details (with tables) | – |
| POST | /api/customers | Create customer | `{ firstName, lastName, email, phoneNumber }` |
| POST | /api/reservations | Create reservation | `{ restaurantId, tableId, customerId, reservationTime (yyyy-MM-dd HH:mm:ss), numberOfGuests }` |
| GET | /api/reservations/{id} | Get reservation details | – |
| DELETE | /api/reservations/{id} | Cancel reservation | – |

## Design Decisions
- **Layered architecture**: Controllers handle HTTP and DTO mapping; Services enforce business rules; Repositories manage persistence.
- **DTO pattern**: All endpoints accept/return DTOs to decouple JPA entities, enforce validation at the boundary, and avoid exposing internal models.
- **Business rules & overlap check**: In `ReservationService`, reservations are 2-hour slots. For a new booking, it loads active reservations on the table, computes `newStart/newEnd`, and detects conflicts when `newStart < existingEnd` and `existingStart < newEnd`, ignoring cancelled reservations. Additional checks validate future time, opening/closing hours, table ownership, and capacity.
- **Database**: H2 in-memory DB for development/testing; console available at `/h2-console` with URL `jdbc:h2:mem:restaurantdb`.

## Challenges & Solutions
- **Time slot conflicts**: Resolved via 2-hour window overlap detection and filtering out cancelled reservations; throws `BusinessException` on conflict.
- **Input validation & integrity**: Bean Validation on DTOs; custom `BusinessException`/`ResourceNotFoundException` for rule and lookup errors; duplicate customer emails blocked in `CustomerService`.

## How to Run
```bash
cd reservation-api
mvn spring-boot:run
```
API base: `http://localhost:8080/api`  
H2 console: `http://localhost:8080/h2-console` (user `sa`, empty password).

## Project Structure
```
. (repo root)
├─ pom.xml                     # aggregator POM
├─ resources/                  # course resources (grade.md, hints.md, start.md)
└─ reservation-api/            # Spring Boot module
   ├─ pom.xml
   ├─ README.md
   ├─ api-tests.http
   ├─ src/main/java/com/restaurant/reservationapi/ReservationApiApplication.java
   ├─ src/main/java/com/restaurant/controller/
   ├─ src/main/java/com/restaurant/dto/
   ├─ src/main/java/com/restaurant/exception/
   ├─ src/main/java/com/restaurant/model/
   ├─ src/main/java/com/restaurant/repository/
   └─ src/main/java/com/restaurant/service/
```

## Testing
Sample REST Client scenarios are provided in `api-tests.http` (VS Code REST Client), covering happy paths and business-rule violations (double booking, capacity, past date, not found).
