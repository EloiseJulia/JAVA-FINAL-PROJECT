
# ~~ Restaurant Reservation System ~~

## 📌 project brief
This project is a backend service for a restaurant reservation system developed based on **Spring Boot** .The system is centered around the core business logic of "restaurant - table - customer - reservation", and it has achieved complete functions from data management to reservation process control. The goal is to provide restaurants with a lightweight API service for managing daily operations, while also offering standardized interfaces for front-end or mobile applications.

## 🧩 Project Function Overview

### 1. Restaurant management
- Create and query restaurant information
- View all tables of the restaurant
- View the daily reservation situation of the restaurant
- View the available time slots or available tables for a specific day

### 2. Table Management
- Add new tables to the restaurant
- Set attributes such as table capacity and labels
- Query all tables in the restaurant

### 3. Customer Management
- Customer Registration
- View Customer Information
- View Customer Appointment Records 
### 4. Reservation Management (Core Module)
The system enables users to reserve a specific table and performs conflict detection and business validation for reservations, including:
- Prohibiting conflicting reservations for the same table at the same time
- Verifying that the number of reservations does not exceed the table capacity
- Prohibiting reservations for past times
- Requiring reservations to be made during the restaurant's operating hours
- Allowing cancellation of reservations (only for uncompleted reservations)

## 🛠️ Technical Architecture and Implementation 

### Technology Stack - Java 21
- Spring Boot 3.x
- Spring Data JPA (with H2 database)
- Maven build
- Layered architecture (Controller - Service - Repository)
- Separation of DTO input and output
- Bean Validation parameter validation

### System Structure ```
controller/  —— External HTTP API
service/     —— Business logic processing
repository/  —— Database access
dto/         —— Data transfer object (input/output)
entity/      —— JPA entity
exception/   —— Custom exceptions and global exception handling ```

## 🔍 Explanation of Core Business Logic 
### Reservation Conflict Detection
When a reservation is created, the system checks in the database if there are any overlapping time slots for reservations at the same table. If a conflict is found, an error is returned immediately. 
### Time Validity Check
- The startTime must be less than the endTime.
- The startTime must be greater than or equal to the current time.
- The time must be within the business hours of the restaurant. 
### Cancel Rules
Only unfinished reservations can be cancelled. 
?? Project Operation Mode 
1. Clone the code
2. Build using Maven: 

```bash
mvn clean package
```
3. Project Execution: 

```bash
mvn spring-boot:run
```
4. Access: 

```
http://localhost:8080
```

## 🔗 Sample API (partial display) 
### Create Customer

```
POST /api/v1/customers
```

### Create Appointment 

```
POST /api/v1/reservations
```

View the available tables for a restaurant on a certain day 
```
GET /api/v1/restaurants/{id}/availability? date=YYYY-MM-DD
```
## 📚 Summary
This project has fully realized the entire process management of the restaurant, tables, customers and reservations. It has also implemented multiple key business validations and conflict judgments, with a clear structure and easy scalability.
