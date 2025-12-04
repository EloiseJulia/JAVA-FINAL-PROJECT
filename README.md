```markdown
# Restaurant Reservation API

## Author
- Name: Alex
- Student ID: 2023905319

## Project Overview
A RESTful API for managing restaurant reservations, built with Spring Boot.  
Supports restaurant, table and customer management, reservation creation / retrieval / cancellation, and availability queries.

## Quick Start
1. Clone the repository  
2. `cd java-final-project`  
3. Run  
   ```bash
   mvn spring-boot:run
   ```
4. Open `api-tests.http` (VS Code REST Client) and execute the requests.

## API Endpoints

### Customers
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/customers` | Create a new customer |
| GET    | `/api/customers/{id}` | Get customer by ID |

### Restaurants
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/restaurants` | Create a new restaurant |
| GET    | `/api/restaurants/{id}` | Get restaurant by ID |

### Tables
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/restaurants/{id}/tables` | Add a table to a restaurant |

### Reservations
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/reservations` | Create a reservation |
| GET    | `/api/reservations/{id}` | Get reservation by ID |
| DELETE | `/api/reservations/{id}` | Cancel a reservation |

### Availability
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET    | `/api/restaurants/{id}/availability?date=YYYY-MM-DD` | List available 2-hour slots |

## Tech Stack
- Java 21  
- Spring Boot 3.3.5  
- Spring Data JPA  
- H2 in-memory database  
- Bean Validation  
- Maven  

## Testing
All endpoints are exercised in `api-tests.http` (happy & error paths).  
Run them with the VS Code REST Client extension.

## Business Rules Enforced
- No double-booking of the same table & time slot  
- Guest count must not exceed table capacity  
- Reservations only within restaurant opening hours  
- Cannot book in the past  
- Only PENDING or CONFIRMED reservations can be cancelled

## Project Structure
```
src/main/java/com/restaurant/
├── controller/
├── model/
├── repository/
├── service/
└── Application.java
```
