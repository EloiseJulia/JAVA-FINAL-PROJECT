# Restaurant Reservation API

## Student Information
**Name:**   
**Student ID:** 2

---

##  Project Overview
This is a Spring Boot REST API for managing **restaurant reservations**.  
It supports:

- Restaurants  
- Tables  
- Customers  
- Reservations  
- Business rule validation  
- Status lifecycle  
- Cancellation flow  
- Error handling  
- Validation rules  

The system prevents common booking mistakes such as double-booking, past reservations, exceeding capacity, and bookings outside opening hours.

---

## 🛠 Technologies Used
- **Java 21**
- **Spring Boot 4**
- **Spring Data JPA**
- **H2 In-Memory Database**
- **Validation API**
- **Gradle**

---

##  How to Run

### 1. Clean & Build
```bash
./gradlew clean build
```

### 2. Run Application
```bash
./gradlew bootRun
```

Backend will start at:

 http://localhost:8080

---

##  Project Structure
```
src/
 └── main/java/com/restaurant/reservationapi
     ├── controller/
     ├── service/
     │    ├── impl/
     ├── repository/
     ├── model/
     ├── dto/
     │    ├── request/
     │    ├── response/
     ├── exception/
     └── ReservationApiApplication.java

api-tests.http
README.md
build.gradle
```

---

##  API Endpoints

### 🍽 Restaurants
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/restaurants` | Create a restaurant |
| GET | `/api/restaurants` | Get all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant by ID |

---

###  Tables
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/restaurants/{id}/tables` | Add table to restaurant |
| GET | `/api/restaurants/{id}/tables` | List restaurant tables |

---

###  Customers
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Create customer |
| GET | `/api/customers/{id}` | Get customer info |

---
 Reservations
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reservations` | Create reservation |
| GET | `/api/reservations/{id}` | Get reservation by ID |
| GET | `/api/reservations/customer/{id}` | Get customer reservations |
| POST | `/api/reservations/{id}/cancel` | Cancel reservation |

---

##  Entity Design

### Restaurant
- id  
- name  
- address  
- phone  
- openingTime  
- closingTime  
- tables (One-to-Many)

### RestaurantTable
- id  
- name  
- capacity  
- restaurant (Many-to-One)

### Customer
- id  
- name  
- email  
- phone  
- reservations (One-to-Many)

### Reservation
- id  
- restaurant  
- table  
- customer  
- date  
- time  
- guests  
- status  

---

##  Business Rules Implemented

### 1. ❌ Double Booking Prevention
A table cannot be booked twice at the same date & time.

### 2. ❌ Capacity Limit
Guests > table capacity → rejected.

### 3. ❌ Opening Hours Enforcement
Reservation time must be between restaurant opening and closing.

### 4. ❌ Past Date Restriction
Reservations in the past are not allowed.

### 5. 🔄 Status Flow
```
PENDING → CONFIRMED → COMPLETED
       ↘
        CANCELLED
```

### 6.  All error responses standardized in GlobalExceptionHandler

---

##  Testing — api-tests.http
The file **api-tests.http** contains full working test cases including:

- Creating restaurant  
- Creating customer  
- Adding tables  
- Making reservation  
- Getting reservations  
- Cancelling reservation  
- Double booking test  
- Capacity test  
- Past date test  
- Opening hour validation  

Run tests using VS Code plugin or IntelliJ HTTP client.

---

##  How to Import into Postman
1. Open Postman  
2. Create new → HTTP Request  
3. Copy each test from `api-tests.http`

---

##  Submission Checklist
✔ Project builds with no errors  
✔ All endpoints work  
✔ README.md completed  
✔ api-tests.http included  
✔ 10+ commits  
✔ Branch name = Student ID  

---
inputs

 1. CREATE RESTAURANT
curl -Method POST "http://localhost:8080/api/restaurants" `
  -Headers @{ "Content-Type" = "application/json" } `
  -Body '{
    "name": "Wilson Test Restaurant",
    "address": "123 Main Street",
    "phone": "0123456789",
    "openingTime": "10:00:00",
    "closingTime": "22:00:00"
  }'

 2. CREATE CUSTOMER
curl -Method POST "http://localhost:8080/api/customers" `
  -Headers @{ "Content-Type" = "application/json" } `
  -Body '{
    "name": "Wilson",
    "email": "wilson@example.com",
    "phone": "0123456789"
  }'

 3. ADD TABLE TO RESTAURANT
curl -Method POST "http://localhost:8080/api/restaurants/1/tables" `
  -Headers @{ "Content-Type" = "application/json" } `
  -Body '{
    "name": "T1",
    "capacity": 4
  }'

 4. VIEW TABLES IN RESTAURANT
curl "http://localhost:8080/api/restaurants/1/tables"

 5. CREATE RESERVATION
curl -Method POST "http://localhost:8080/api/reservations" `
  -Headers @{ "Content-Type" = "application/json" } `
  -Body '{
    "restaurantId": 1,
    "tableId": 1,
    "customerId": 1,
    "date": "2025-12-05",
    "time": "19:00:00",
    "guests": 2
  }'

 6. GET RESERVATION BY ID
curl "http://localhost:8080/api/reservations/1"

 7. GET ALL RESERVATIONS FOR CUSTOMER
curl "http://localhost:8080/api/reservations/customer/1"

 8. CANCEL A RESERVATION
curl -Method POST "http://localhost:8080/api/reservations/1/cancel"