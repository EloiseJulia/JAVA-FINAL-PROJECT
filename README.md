🍽️ Restaurant Reservation System API
📋 Project Overview
This is a restaurant reservation system API built with Spring Boot 3.x and Java 21. The system implements a complete restaurant management and online reservation solution with full business rule validation and exception handling.

👤 Author Information
Name: [Your Name Here]

Student ID: [Your Student ID Here]

Course: Java Programming (OOP) - Spring Boot

Instructor: Professor Baptiste Dupuis

Deadline: Sunday, December 7, 11:42 PM

🎯 Features
✅ Core Features Implemented
1. Restaurant Management
View all restaurants

View restaurant details (including tables)

Check restaurant availability for specific dates

2. Reservation Management
Create new reservations

View reservation details

Cancel reservations

View customer's reservation history

3. Customer Management
Register new customers

View customer profiles

4. Business Rules Enforcement
✅ No double-booking (same table, same time)

✅ Capacity validation (guests ≤ table capacity)

✅ Opening hours respected

✅ No past reservations

✅ Proper status transitions

🏗️ Technical Stack
Java: 21

Spring Boot: 3.2.0

Database: H2 (in-memory)

Build Tool: Maven

Validation: Spring Validation

Testing: JUnit 5, Mockito

🚀 Quick Start
Prerequisites
Java 21+

Maven 3.6+

Git

Installation & Running
Password: (empty)

 Project Structure
 1. Clone and setup
 git clone git@gitee.com:professor_baptiste/java-final-project.git
cd java-final-project
git checkout -b [YOUR-STUDENT-ID]

2. Run the application
# Method 1: Using Maven directly
mvn spring-boot:run

# Method 2: Build and run JAR
mvn clean package
java -jar target/reservation-api-0.0.1-SNAPSHOT.jar

3. Access the application
API Base URL: http://localhost:8080

H2 Database Console: http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:restaurantdb

Username: sa

Password: (empty)

📁 Project Structure

src/main/java/com/restaurant/
├── ReservationApiApplication.java     # Main application class
├── config/                           # Configuration classes
├── constants/                        # Application constants
├── controller/                       # REST controllers
├── service/                          # Business logic layer
├── repository/                       # Data access layer
├── entity/                           # JPA entities
├── dto/                              # Data transfer objects
│   ├── request/                      # Request DTOs
│   └── response/                     # Response DTOs
├── exception/                        # Custom exceptions
└── util/                             # Utility classes

🌐 API Endpoints 

Restaurants

Method	Endpoint	Description
GET	/api/restaurants	Get all restaurants
GET	/api/restaurants/{id}	Get restaurant details
POST	/api/restaurants	Create new restaurant
GET	/api/restaurants/{id}/availability	Check availability

Tables

Method	Endpoint	Description
GET	/api/tables/restaurant/{restaurantId}	Get tables by restaurant
POST	/api/tables	Create new table
GET	/api/tables/{id}	Get table details
GET	/api/tables/available	Find available tables

Reservations

Method	Endpoint	Description
POST	/api/reservations	Create new reservation
GET	/api/reservations/{id}	Get reservation details
PUT	/api/reservations/{id}/cancel	Cancel reservation
GET	/api/reservations/customer/{customerId}	Get customer reservations
PUT	/api/reservations/{id}/confirm	Confirm reservation

Customers

Method	Endpoint	Description
POST	/api/customers	Register new customer
GET	/api/customers/{id}	Get customer details
GET	/api/customers/{id}/reservations	Get customer's reservations
GET	/api/customers/email/{email}	Find customer by email

🔧 Business Rules
The system enforces the following business rules:

No Double-Booking: Same table cannot be reserved twice for overlapping time slots

Capacity Validation: Number of guests must not exceed table capacity

Opening Hours: Reservations only allowed during restaurant operating hours

Future Reservations Only: Cannot book for past dates/times

Valid Cancellations: Only PENDING or CONFIRMED reservations can be cancelled

Minimum Advance Booking: Reservations must be made at least 2 hours in advance

Maximum Advance Booking: Reservations cannot be made more than 30 days in advance

📊 Data Model

Entity Relationships

Restaurant (1) ──────── (N) RestaurantTable (1) ──────── (N) Reservation (N) ──────── (1) Customer
     │                           │                           │                           │
   name                        tableNumber               reservationTime               name
   address                     capacity                   numberOfGuests              email
   openingTime                 restaurant                 status                       phone
   closingTime                                           customer
                                                         table
 Reservation Status Flow
         ┌─────────────┐
        │   PENDING   │
        └──────┬──────┘
               │
       ┌───────┴───────┐
       ▼               ▼
┌─────────────┐  ┌─────────────┐
│  CONFIRMED  │  │  CANCELLED  │
└──────┬──────┘  └─────────────┘
       │
       ▼
┌─────────────┐
│  COMPLETED  │
└─────────────┘

🧪 Testing
API Testing with REST Client
Create api-tests.http file with test scenarios:

### Create a customer
POST http://localhost:8080/api/customers
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "13800138000"
}

### Get all restaurants
GET http://localhost:8080/api/restaurants

### Create a reservation
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "customerId": 1,
  "tableId": 1,
  "reservationTime": "2024-12-10T19:00:00",
  "numberOfGuests": 4
}

### Test business rule violations
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "customerId": 1,
  "tableId": 1,
  "reservationTime": "2024-12-10T19:00:00",
  "numberOfGuests": 10
}

Test Coverage
✅ Happy path scenarios

✅ Business rule violations

✅ Input validation errors

✅ Resource not found cases

🛡️ Error Handling
HTTP Status Codes

Code	Description
200	Success
201	Resource created
400	Bad request (validation errors)
404	Resource not found
409	Conflict (business rule violation)
500	Internal server error

Error Response Format

  "code": "CONFLICT",
  "message": "Table is already booked for this time slot",
  "timestamp": "2024-12-01T10:30:00"
}

📏 Clean Code Principles Applied
Method Length Control
All methods ≤ 25 lines

Complex validation split into helper methods

Single Responsibility Principle strictly followed

Code Quality
No magic numbers (all constants defined)

Meaningful method and variable names

Proper encapsulation (all fields private)

DTO pattern (entities never exposed directly)

Immutable DTOs using Java records

Validation
Bean Validation annotations on all inputs

Custom validators for business rules

Clear, user-friendly error messages

🗄️ Database Configuration
H2 Database
In-memory database for development

Console enabled at /h2-console

Schema auto-created on startup

Sample data loaded via DataInitializer

Sample Data
On application startup, the system creates:

2 sample restaurants with different operating hours

Multiple tables with varying capacities (2, 4, 6, 8 seats)

3 sample customers

🚦 Development Workflow

Daily Commit Strategy
Day	Focus	Commit Message Example
1	Project setup	"Initial Spring Boot project setup"
2	Entity layer	"Add entity classes with JPA mappings"
3	Service layer	"Implement business logic and DTOs"
4	REST API	"Add REST controllers with CRUD operations"
5	Exception handling	"Add custom exceptions and error handling"
6	Testing	"Add comprehensive API test scenarios"
7	Documentation	"Complete README and final optimizations"

Git Best Practices

Branch name: Student ID (e.g., 2023123456)

Commit messages in English

Minimum 10 meaningful commits

Clear, descriptive commit messages

📈 Performance Considerations
Connection pooling with HikariCP

JPA batch processing enabled

Lazy loading for relationships

Query optimization for availability checks

Proper indexing on frequently queried fields

🔐 Security Features
Input validation on all endpoints

SQL injection prevention via JPA

XSS protection through output encoding

Rate limiting considerations

No sensitive data exposure in responses

🎯 Grading Criteria Compliance
✅ Mandatory Requirements
Spring Boot 3.x with Java 21

Spring Data JPA with H2 database

Spring Validation

Custom exception handling

RESTful API design

DTO pattern implementation

All business rules enforced

✅ Clean Code Requirements
Methods under 25 lines

No magic numbers

No code duplication

Meaningful naming conventions

Proper encapsulation

Single Responsibility Principle

✅ Testing Requirements
Happy path scenarios tested

Error scenarios tested

Business rule violations tested

Minimum 10 test cases in api-tests.http

🤝 Contributing
This is an individual project submission. No external contributions accepted.

📝 License
This project is submitted as part of Java Programming (OOP) course requirements.

🆘 Troubleshooting

Common Issues
1. Port 8080 already in use
# In application.properties:
server.port=8081

2. H2 console not accessible
# Verify in application.properties:
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

3. Dependencies not downloading
mvn clean install -U
# Or configure Aliyun mirror in settings.xml

Support
For project-related issues, contact Professor Baptiste Dupuis.

Last Updated: December 1, 2024
Version: 1.0.0
Status: ✅ Complete and ready for submission

