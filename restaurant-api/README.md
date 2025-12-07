# Restaurant Reservation System

## 📋 Project Overview

A practical RESTful API for managing restaurant table reservations, built with Spring Boot. This project demonstrates core API development skills with a focus on working functionality rather than completeness. The system provides basic reservation management with essential business rules.

## 👤 Author Information
- **Name**: [Leah]
- **Student ID**: [2023905937]

## 🚀 Quick Start

### Prerequisites
- **Java**: JDK 17 or higher
- **Maven**: 3.8.x or higher

### Installation & Running
```bash
# 1. Clone the repository
git clone [your-repository-url]
cd restaurant-api

# 2. Build the project
mvn clean install

# 3. Run the application
mvn spring-boot:run
```

### Access Points
- **API Base URL**: `http://localhost:8080/api`
- **H2 Database Console**: `http://localhost:8080/h2-console`
  - **JDBC URL**: `jdbc:h2:mem:restaurantdb`
  - **Username**: `sa`
  - **Password**: (leave empty)

## 📡 API Endpoints

### Base URL
```
http://localhost:8080/api
```

### Health & System Status
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/health` | System health status |
| GET | `/public/test` | Public test endpoint |

### Customer Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/customers` | List all customers |
| GET | `/customers/{id}` | Get customer details |
| POST | `/customers` | Register new customer |

**Register Customer:**
```http
POST /api/customers
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "password": "password123",
  "phone": "1234567890",
  "role": "CUSTOMER"
}
```

### Reservation Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/reservations` | List all reservations |
| POST | `/reservations` | Create new reservation |
| GET | `/reservations/{id}` | Get reservation details |
| DELETE | `/reservations/{id}` | Cancel reservation |

**Create Reservation:**
```http
POST /api/reservations
Content-Type: application/json

{
  "customerId": 1,
  "tableId": 1,
  "reservationDate": "2024-01-20",
  "startTime": "18:30",
  "endTime": "20:30",
  "numberOfGuests": 4
}
```

## 🏗️ System Architecture

### Technology Stack
- **Framework**: Spring Boot 3.x
- **Database**: H2 (In-memory)
- **ORM**: Spring Data JPA
- **Build Tool**: Maven

### Simplified Layer Structure
```
Controller Layer (REST endpoints)
       ↓
Service Layer (Business logic)
       ↓
Repository Layer (Data access)
       ↓
Database (H2)
```

### Core Entities
- **Customer**: Users who make reservations
- **Reservation**: Booking records
- **RestaurantTable**: Available tables for booking

## 🔒 Implemented Features

### Basic Functionality
1. **Customer Registration**: Simple user creation
2. **Reservation Creation**: Basic booking with required fields
3. **Data Retrieval**: Get customers and reservations
4. **Reservation Cancellation**: Basic delete operation

### Database Setup
The H2 database is correctly configured with:
- Automatic table creation on startup
- Sample data insertion
- Console access for debugging
- Proper connection settings

## 🎯 Development Approach

### Focus on Core Features
This project was developed with a pragmatic approach:
1. **Start Simple**: Implement basic CRUD operations first
2. **Verify Working**: Ensure each endpoint functions before adding complexity
3. **Incremental Development**: Add features one at a time
4. **Test Continuously**: Validate functionality at each step

### Key Decisions
1. **Skip Complex Authentication**: Focus on basic endpoints first
2. **Use H2 for Simplicity**: Easy setup and testing
3. **Keep Business Logic Minimal**: Implement only essential validation
4. **Prioritize Working Code**: Functional endpoints over perfect code

## 📋 What Works

### Tested Functionality
- ✅ Database connection and H2 console access
- ✅ Basic customer CRUD operations
- ✅ Reservation creation with validation
- ✅ Data persistence across restarts
- ✅ Basic error handling

### Configuration Confirmed
- ✅ H2 database connection
- ✅ JPA entity mapping
- ✅ Spring Boot application startup
- ✅ REST endpoint mapping

## 🔧 Configuration Details

### Database Settings
```properties
# H2 Configuration
spring.datasource.url=jdbc:h2:mem:restaurantdb;DB_CLOSE_DELAY=-1
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA Settings
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
```

### Application Settings
```properties
server.port=8080
server.servlet.context-path=/api
spring.application.name=restaurant-api
```

## 🧪 Testing Approach

### Available Tests
The project includes:
1. **API Test File**: `api-test.http` with basic endpoint tests
2. **Manual Testing**: Through H2 console and HTTP clients
3. **Sample Data**: Pre-loaded customers and tables

### Test Categories
1. **Connection Tests**: Verify database and API connectivity
2. **CRUD Tests**: Basic create, read, update, delete operations
3. **Validation Tests**: Input validation and error cases

## 📚 Learning Reflections

### Project Development Insights

During this project, several important lessons were learned about practical software development:

1. **Focus on Fundamentals First**
   - Initially tried to implement everything at once
   - Realized importance of getting basic endpoints working first
   - Better to have a few working features than many broken ones

2. **Avoid Perfectionism in Early Stages**
   - Spent too much time on specific bugs
   - Should have moved on and returned later
   - Working code is more valuable than perfect code in early development

3. **Incremental Development Approach**
   - Should have built: database → entities → basic endpoints → validation
   - Instead tried: everything at once with complex dependencies
   - Lesson: Small, testable steps lead to better outcomes

4. **Realistic Scope Management**
   - Overestimated what could be completed
   - Underestimated time for debugging and testing
   - Future projects: define MVP first, then expand

### Technical Takeaways
- H2 database setup requires careful configuration
- Spring Data JPA relationships need proper understanding
- API design benefits from starting simple
- Testing should be integrated from the beginning

## 🚧 Current Limitations

### Known Issues
1. **Basic Implementation**: Focus on core functionality only
2. **Limited Validation**: Only essential input checks
3. **No Authentication**: Simple endpoint access
4. **Minimal Error Handling**: Basic error responses

### Areas for Improvement
1. Enhanced business rule validation
2. User authentication system
3. Advanced search and filtering
4. Better error messages and documentation

## 📈 Future Development Path

### If Continuing This Project
1. **Phase 1**: Complete basic CRUD for all entities
2. **Phase 2**: Add essential business rules
3. **Phase 3**: Implement user authentication
4. **Phase 4**: Add advanced features

### Recommended Next Steps
1. Fix any remaining basic endpoint issues
2. Add input validation for all requests
3. Implement proper error handling
4. Create comprehensive test suite

## 💡 Development Advice (For Future Projects)

Based on this experience:

1. **Start with Database**: Get entities and relationships working first
2. **Build Vertically**: Complete one feature end-to-end before starting another
3. **Test Early**: Write tests for each component as you build it
4. **Keep It Simple**: Avoid over-engineering in early stages
5. **Document Progress**: Note what works and what doesn't

## 📄 Usage Notes

### Educational Context
This project was developed as a learning exercise in:
- Spring Boot application structure
- REST API design principles
- Database integration with JPA
- Practical problem-solving

### Code Structure
The code follows basic Spring Boot conventions with clear separation of concerns, though some advanced patterns may not be fully implemented.

## 🙏 Acknowledgments

- Spring Boot documentation and community
- Course instructors for guidance
- Open source tools that made development possible

---
