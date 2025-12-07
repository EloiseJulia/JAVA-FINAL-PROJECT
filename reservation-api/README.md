# 🍽️ Restaurant Reservation System API

## 📋 Project Overview
A professional restaurant reservation management system built with Spring Boot, featuring comprehensive business rule validation and RESTful API design.

## 👤 Author
- **Name:** Jacinda
- **Student ID:** 2023905322

### 
## 🏆 Key Features & Highlights
### 🔐 Robust Validation System
- **Date Validation:** Reservations must be for future dates only
- **Time Validation:** Must fall within restaurant operating hours
- **Capacity Management:** Prevents overbooking beyond table capacity
- **Conflict Prevention:** Blocks double-booking on the same table
- **Business Logic:** Enforces 30-day advance booking limit

### 📊 Comprehensive Data Models
- **Restaurant Management:** Full CRUD operations with operating hours
- **Customer Management:** Unique email validation and contact management
- **Reservation System:** Complete lifecycle from creation to cancellation
- **Table Management:** Capacity-based table assignments

### 🛡️ Error Handling
- **Custom Error Responses:** Structured JSON error messages
- **Validation Errors:** Detailed field-level validation messages
- **404 Not Found:** Resource not found with specific messages
- **409 Conflict:** Business rule violations (double-booking, etc.)
- **400 Bad Request:** Invalid input data

### 
## 🛠️ Technology Stack
### Backend
- Java 21
- Spring Boot 3.3.0
- Spring Data JPA
- H2 Database (Embedded for development)
- ModelMapper for object mapping

### Development Tools
- **Maven** for dependency management
- **Spring Boot DevTools** for hot reload
- **Spring Boot Actuator** for monitoring

### Testing
- **JUnit 5** for unit testing
- **Spring Boot Test** for integration testing
- **HTTP Client** for API testing

### 
## 🚀 Quick Start Guide
### Prerequisites
- JDK 17 or higher
- Maven 3.6+
- IDE (IntelliJ IDEA, VS Code, or Eclipse)

### Installation Steps
#### 1.Clone and Setup
```
git clone [repository-url]
cd reservation-api
```

#### 2.Build the Project
```
mvn clean install
```

#### 3.Run the Application
```
mvn spring-boot:run
```
The application will start at: `http://localhost:8080`

### Database Configuration
- **Database:** H2 In-Memory Database
- **JDBC URL:** `jdbc:h2:mem:testdb`
- **Username:** `sa`
- **Password:t** (empty)
- **Console:** `http://localhost:8080/h2-console`

### 
## 📚 API Documentation
### Base URL
```
http://localhost:8080/api
```

### OpenAPI Documentation
Access the complete API documentation at:
```
http://localhost:8080/v3/api-docs
```

### Available Endpoints
**🍽️ Restaurant Management**
| Method | Endpoint | Description | Access |
|---------|-----|-------------|---------|
| GET | `/restaurants` | Get all restaurants | Public |
| GET | `/restaurants/{id}` | Get restaurant by ID | Public |
| POST | `/restaurants` | Create new restaurant | Public |
| GET | `/restaurants/{id}/availability` | Check availability | Public |

**👥 Customer Management**
| Method | Endpoint | Description | Access |
|---------|-----|-------------|---------|
| GET | `/customers` | Get all customers | Public |
| GET | `/customers/{id}` | Get customer by ID | Public |
| POST | `/customers` | Create new customer | Public |

**📅 Reservation Management**
| Method | Endpoint | Description | Access |
|---------|-----|-------------|---------|
| GET | `/reservations/{id}` | Get reservation by ID | Public |
| POST | `/reservations` | Create new reservation | Public |
| PUT | `/reservations/{id}/cancel` | Cancel reservation | Public |
| GET | `/reservations/customer/{id}` | Get customer's reservations | Public |

### 
## 📝 Data Models
### Restaurant Entity
```
{
  "id": Long,
  "name": String (2-100 chars),
  "address": String (5-200 chars),
  "phone": String (max 20 chars),
  "openingTime": LocalTime,
  "closingTime": LocalTime,
  "totalTables": Integer,
  "isOpenNow": Boolean
}
```

### Customer Entity
```
{
  "id": Long,
  "name": String (2-100 chars),
  "email": String (email format),
  "phone": String (phone pattern),
  "totalReservations": Integer
}
```

### Reservation Entity
```
{
  "id": Long,
  "date": LocalDate (future date),
  "time": LocalTime,
  "numberOfGuests": Integer (1-20),
  "status": String,
  "customerId": Long,
  "restaurantId": Long,
  "tableId": Long
}
```
### 
## 🔧 Business Rules
### Reservation Rules
1.**Future Dates Only:** Reservations cannot be made for past dates

2.**Operating Hours:** Must be within restaurant opening hours

3.**Advance Booking:** Limited to 30 days in advance

4.**Capacity Limits:** Number of guests cannot exceed table capacity

5.**No Double-Booking:** Same table cannot be booked at overlapping times

### Validation Rules
1.**Email Format:** Must be valid email address

2.**Phone Format:** Must match international phone pattern

3.**Name Length:** 2-100 characters

4.**Address Length:** 5-200 characters

5.**Guest Count:** 1-20 guests per reservation

### 
## 🧪 Testing
### Unit Tests
Run all unit tests:
```
mvn test
```

### API Testing
The project includes comprehensive API tests in `api-tests.http`:
**Test Categories:**
1.**Basic Functionality:** CRUD operations

2.**Success Scenarios:** Valid reservation creation

3.**Business Rule Validation:** Capacity, double-booking, etc.

4.**nput Validation:** Invalid data handling

5.**Error Cases:** 404, 400, 409 responses

**Run API Tests:**
- Use IntelliJ IDEA HTTP Client
- Use VS Code REST Client extension
- Run sequentially from top to bottom

### Test Coverage
- **Service Layer:** Business logic validation
- **Controller Layer:** API endpoint testing
- **Repository Layer:** Data access testing
- **Integration:** End-to-end flow testing

###
## 📁 Project Structure
```
reservation-api/
├── api-tests.http
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── restaurant/
│   │   │           └── reservation_api/
│   │   │               ├── ReservationApiApplication.java
│   │   │               ├── config/
│   │   │               │   ├──ModelMapperConfig.java
│   │   │               │   └── ApplicationConstants.java
│   │   │               ├── controller/
│   │   │               │   ├── CustomerController.java
│   │   │               │   ├── ReservationController.java
│   │   │               │   └── RestaurantController.java
│   │   │               ├── dto/
│   │   │               │   ├── request/
│   │   │               │   │   ├── CreateCustomerRequest.java
│   │   │               │   │   ├── CreateReservationRequest.java
│   │   │               │   │   └── CreateRestaurantRequest.java
│   │   │               │   └── response/
│   │   │               │       ├── CustomerResponse.java
│   │   │               │       ├── ReservationResponse.java
│   │   │               │       ├── ErrorResponse.java
│   │   │               │       ├── RestaurantResponse.java
│   │   │               │       └── TableResponse.java
│   │   │               ├── exception/
│   │   │               │   ├── BadRequestException.java
│   │   │               │   ├── ConflictException.java
│   │   │               │   ├── GlobalExceptionHandler.java
│   │   │               │   ├── ResourceNotFoundException.java
│   │   │               │   └── ValidationException.java
│   │   │               ├── model/
│   │   │               │   ├── enums/
│   │   │               │   │   └── ReservationStatus.java
│   │   │               │   ├── Customer.java
│   │   │               │   ├── Reservation.java
│   │   │               │   ├── Restaurant.java
│   │   │               │   └── RestaurantTable.java
│   │   │               ├── repository/
│   │   │               │   ├── CustomerRepository.java
│   │   │               │   ├── ReservationRepository.java
│   │   │               │   ├── RestaurantRepository.java
│   │   │               │   └── RestaurantTableRepository.java
│   │   │               ├── service/
│   │   │               │   ├── CustomerService.java
│   │   │               │   ├── ReservationService.java
│   │   │               │   └── RestaurantService.java
│   │   │               └── util/
│   │   │                   └── ResponseMapper.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/
│               └── restaurant/
│                   └── reservation_api/
│                       ├── ReservationApiApplicationTests.java
│                       └── service/
│                           ├── CustomerServiceTest.java
│                           ├── ReservationServiceTest.java
│                           └── RestaurantServiceTest.java
└── target/
```

###
## 🐛 Troubleshooting Guide
### Common Issues
#### 1. Port 8080 Already in Use
```
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :8080
kill -9 <PID>
```
#### 2. Database Connection Issues
- Check H2 database configuration in application.properties
- Ensure no other application is using the database file
- Restart the application

#### 3. Test Failures
- Ensure all test dates are in the future
- Check for unique constraint violations (email addresses)
- Verify table data exists before reservation tests

#### 4. Validation Errors
- All dates must be in the future
- Email addresses must be unique
- Phone numbers must match pattern
- Required fields cannot be empty

### Debug Tips
1.Check application logs for detailed error messages

2.Verify database state using H2 console

3.Test API endpoints individually

4.Check date formats in requests (YYYY-MM-DD)

###
## 🎯 Key Learning Outcomes
- RESTful API design with Spring Boot
- Business rule implementation and validation
- Database design with Spring Data JPA
- Comprehensive testing strategies
- Error handling and response formatting
- API documentation best practices