# Restaurant Reservation API
## Final Project for Java Programming (OOP) - Spring Boot
- **Author**: Mark
- **Student ID**: 2023905418
- **Instructor**: Prof. Baptiste Dupuis
- **Project Deadline**: Sunday, 7 December 11:42 PM

## Project Overview
This project implements a **production-grade Restaurant Reservation API** using Spring Boot 3.x and Java 21, designed to power restaurant reservation systems for mobile apps and websites (similar to OpenTable, TheFork, or Resy). The API enables customers to browse restaurants, check table availability, and create/cancel reservations, while allowing restaurant owners to manage tables and track bookings. All core business rules (no double-booking, capacity limits, opening hour restrictions, etc.) are strictly enforced to ensure real-world usability.

## Tech Stack
| Component                | Technology/Framework                          |
|--------------------------|-----------------------------------------------|
| Core Framework           | Spring Boot 3.5.8                             |
| Programming Language     | Java 21                                       |
| Data Persistence         | Spring Data JPA + H2 In-Memory Database       |
| Input Validation         | Jakarta Bean Validation (JSR-380)             |
| Exception Handling       | Custom Exceptions + Global Exception Handler  |
| Build Tool               | Maven (Maven Wrapper Included)                |
| Testing                  | JUnit 5 + Mockito (Unit Tests) + REST Client (API Tests) |
| API Documentation        | RESTful Endpoint Specs (Included in README)   |

## Project Structure
The project follows **Clean Code principles** and a strict layered architecture (Controller → Service → Repository) with clear separation of concerns:
```
java-final-project/
├─ .mvn/                       # Maven wrapper files
├─ src/
│  ├─ main/
│  │  ├─ java/com/restaurant/
│  │  │  ├─ ReservationApiApplication.java       # Application entry point
│  │  │  ├─ config/                               # Global exception handling
│  │  │  │  └─ GlobalExceptionHandler.java
│  │  │  ├─ controller/                           # HTTP request handling (no business logic)
│  │  │  │  ├─ CustomerController.java
│  │  │  │  ├─ RestaurantController.java
│  │  │  │  └─ ReservationController.java
│  │  │  ├─ dto/                                  # Data Transfer Objects (decouple entities from API)
│  │  │  │  ├─ request/                           # Request DTOs with validation
│  │  │  │  │  ├─ CreateCustomerRequest.java
│  │  │  │  │  ├─ CreateReservationRequest.java
│  │  │  │  │  └─ CancelReservationRequest.java
│  │  │  │  └─ response/                          # Response DTOs (hide internal entity details)
│  │  │  │      ├─ CustomerResponse.java
│  │  │  │      ├─ RestaurantResponse.java
│  │  │  │      ├─ DiningTableResponse.java
│  │  │  │      ├─ ReservationResponse.java
│  │  │  │      ├─ AvailabilityResponse.java
│  │  │  │      └─ ErrorResponse.java
│  │  │  ├─ entity/                               # JPA Entities (data model)
│  │  │  │  ├─ Customer.java
│  │  │  │  ├─ Restaurant.java
│  │  │  │  ├─ DiningTable.java
│  │  │  │  ├─ Reservation.java
│  │  │  │  └─ ReservationStatus.java             # Enum for reservation state flow
│  │  │  ├─ exception/                            # Custom business exceptions
│  │  │  │  ├─ BusinessException.java
│  │  │  │  ├─ ResourceNotFoundException.java
│  │  │  │  ├─ ConflictException.java
│  │  │  │  └─ BadRequestException.java
│  │  │  ├─ repository/                           # Data access layer (Spring Data JPA)
│  │  │  │  ├─ CustomerRepository.java
│  │  │  │  ├─ RestaurantRepository.java
│  │  │  │  ├─ DiningTableRepository.java
│  │  │  │  └─ ReservationRepository.java
│  │  │  ├─ service/                              # Business logic layer (core functionality)
│  │  │  │  ├─ AvailabilityService.java
│  │  │  │  ├─ CustomerService.java
│  │  │  │  ├─ RestaurantService.java
│  │  │  │  └─ ReservationService.java
│  │  │  └─ util/                                 # Utility classes (time handling)
│  │  │      ├─ DateTimeConstants.java
│  │  │      └─ TimeSlotUtils.java
│  │  └─ resources/
│  │      ├─ application.properties               # Application configuration (H2 DB, date format)
│  │      └─ data.sql                             # Initial test data for H2 database
│  └─ test/java/com/restaurant/service/           # Unit tests (Bonus Feature 1)
│      ├─ ReservationServiceTest.java
│      └─ AvailabilityServiceTest.java
├─ api-tests.http                                 # REST Client test cases (12 scenarios, required)
├─ README.md                                      # Project documentation (this file)
├─ mvnw / mvnw.cmd                                # Maven wrapper scripts (cross-platform build)
├─ pom.xml                                        # Maven dependencies and build configuration
└─ .gitignore                                     # Ignored files (IDE config, build artifacts, logs)
```

## Core Features & Business Rules
### 1. Restaurant Management
- **View all restaurants**: Retrieve a list of restaurants with basic info (name, address, opening hours)
- **View restaurant details**: Get full restaurant data (including associated tables and capacities)
- **Check availability**: Query time slots for a specific date and party size (returns available/unavailable slots in 30-minute intervals)

### 2. Customer Management
- **Register customer**: Create a customer account with unique email validation
- **View customer profile**: Retrieve customer contact info and reservation history
- **Get reservation history**: List all past/future reservations for a customer (sorted by time descending)

### 3. Reservation Management
- **Create reservation**: Book a table with validation of all business rules (see below)
- **View reservation details**: Get full reservation info (table number, party size, status, restaurant ID)
- **Cancel reservation**: Only allow cancellation for `PENDING` or `CONFIRMED` reservations (block for `CANCELLED`/`COMPLETED`)

### Enforced Business Rules
All critical business constraints are validated in the service layer to ensure data integrity:
1. **No double-booking**: A table cannot be reserved for overlapping 2-hour dining windows
2. **Capacity limit**: Party size cannot exceed the table's maximum capacity
3. **Opening hours**: Reservations only allowed during restaurant operating hours (end time must not exceed closing time)
4. **No past reservations**: Cannot book times before the current timestamp
5. **Valid status transitions**: Reservations follow a strict state flow (`PENDING` → `CONFIRMED`/`CANCELLED`; `CONFIRMED` → `COMPLETED`/`CANCELLED`)

## API Endpoints
All endpoints follow **RESTful conventions** and return standardized JSON responses with appropriate HTTP status codes.

### Restaurant Endpoints
| Method | Endpoint | Description | Request Params | Response |
|--------|----------|-------------|---------------|----------|
| `GET` | `/api/restaurants` | Get all restaurants | None | `ApiResponse<List<RestaurantResponse>>` |
| `GET` | `/api/restaurants/{id}` | Get restaurant details (with tables) | Path: `id` (restaurant ID) | `ApiResponse<RestaurantDetailsResponse>` |
| `GET` | `/api/restaurants/{id}/availability` | Check availability for a date/party size | Path: `id`; Query: `date` (LocalDate), `partySize` (int, default=2) | `ApiResponse<AvailabilityResponse>` |

### Customer Endpoints
| Method | Endpoint | Description | Request Body/Params | Response |
|--------|----------|-------------|---------------|----------|
| `POST` | `/api/customers` | Register a new customer | `CreateCustomerRequest` (firstName, lastName, email, phoneNumber) | `ApiResponse<CustomerResponse>` (201 Created) |
| `GET` | `/api/customers/{id}` | Get customer profile | Path: `id` (customer ID) | `ApiResponse<CustomerResponse>` |
| `GET` | `/api/customers/{id}/reservations` | Get customer reservation history | Path: `id` (customer ID) | `ApiResponse<List<ReservationResponse>>` |

### Reservation Endpoints
| Method | Endpoint | Description | Request Body/Params | Response |
|--------|----------|-------------|---------------|----------|
| `POST` | `/api/reservations` | Create a new reservation | `CreateReservationRequest` (customerId, tableId, reservationTime, partySize) | `ApiResponse<ReservationResponse>` (201 Created) |
| `DELETE` | `/api/reservations/{id}` | Cancel a reservation | Path: `id` (reservation ID) | No content (204 No Content) |

## Local Deployment & Testing
### Prerequisites
- Java 21 (JDK 21) installed
- Git (for cloning the repository)
- IDE (IntelliJ IDEA, VS Code, or STS) (optional, for development)

### Step 1: Clone the Repository
```bash
git clone git@gitee.com:professor_baptiste/java-final-project.git
cd java-final-project
git checkout -b [Your Student ID]  # Switch to your personal branch
```

### Step 2: Build & Run the Application
#### Using Maven Wrapper (Cross-Platform)
```bash
# Windows
mvnw.cmd clean spring-boot:run

# macOS/Linux
./mvnw clean spring-boot:run
```

#### Using IDE
1. Import the project as a Maven project
2. Run `ReservationApiApplication.java` (main class) directly from the IDE

### Step 3: Access the API & H2 Console
- **API Base URL**: `http://localhost:8080/api`
- **H2 Database Console**: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:restaurantdb`
  - Username: `sa`
  - Password: (empty, no password required)

### Step 4: Run API Tests
The `api-tests.http` file contains **12 comprehensive test scenarios** (6 happy paths + 6 error cases) to validate all core features and business rules. To run the tests:
1. Open the file in VS Code (with the "REST Client" extension installed)
2. Click "Send Request" above each test case to execute it
3. Verify responses match expected HTTP status codes and error messages

### Step 5: Run Unit Tests (Bonus Feature)
Unit tests for the service layer (JUnit 5 + Mockito) validate business logic and exception handling:
```bash
# Run all unit tests
./mvnw clean test
```
Key test cases include:
- Successful reservation creation
- Double-booking conflict detection
- Capacity limit violation
- Invalid reservation time (past/outside opening hours)
- Cancellation of completed reservations (blocked)

## Design Decisions
### 1. Entity Relationship Design
The data model uses strict JPA mappings to enforce real-world relationships:
- **Restaurant → DiningTable**: One-to-many (cascade save/delete, orphan removal for tables)
- **DiningTable → Reservation**: One-to-many (a table can have multiple non-overlapping reservations)
- **Customer → Reservation**: One-to-many (a customer can have multiple reservations)
- **Reservation**: Many-to-one with both `Customer` and `DiningTable` (links the booking to a specific user and table)

### 2. Time Handling
- **Time Representation**: Uses `LocalDate` (dates), `LocalTime` (opening/closing hours), and `LocalDateTime` (reservation timestamps) to avoid time zone conflicts
- **Dining Duration**: Fixed 2-hour dining window (configurable via `DateTimeConstants`)
- **Availability Slots**: 30-minute intervals between opening/closing time (dynamic calculation based on restaurant hours)
- **Conflict Detection**: Queries overlapping reservations using a custom JPQL query (checks for active reservations in the target time window)

### 3. Exception Handling
- **Custom Exceptions**: Dedicated exceptions for business logic failures (`ConflictException` for double-booking, `BadRequestException` for invalid inputs, `ResourceNotFoundException` for missing entities)
- **Global Handler**: `GlobalExceptionHandler` centralizes error processing and returns standardized `ApiResponse` objects with meaningful messages and correct HTTP status codes (e.g., 409 Conflict for double-booking, 404 Not Found for missing resources)

### 4. DTO Pattern
- **Request DTOs**: Validate input at the API boundary (e.g., `@Email` for customer emails, `@Future` for reservation times)
- **Response DTOs**: Hide internal entity fields (e.g., foreign keys, entity IDs) and format data for client consumption (e.g., concatenate customer first/last names)

## Challenges & Solutions
| Challenge | Solution |
|-----------|----------|
| **Double-booking prevention** | Implemented a custom JPQL query to check for active reservations in the target 2-hour window; returns 409 Conflict if overlaps exist |
| **Dynamic availability calculation** | Calculates time slots based on restaurant opening hours and filters suitable tables by party size; checks for table availability in each slot |
| **Strict status transitions** | Enforced validation in the service layer to block invalid state changes (e.g., cancelling a completed reservation) |
| **Input validation at scale** | Used Jakarta Bean Validation annotations on request DTOs + service-layer validation for complex business rules (e.g., capacity limits, opening hours) |

## Git Workflow (For Grading)
The project follows a **professional Git workflow** with meaningful commits (≥10 commits) and English commit messages:
1. **Branch Naming**: Personal branch named with student ID (no prefix/suffix)
2. **Commit Frequency**: Incremental commits for each feature (e.g., "Add Customer entity with JPA mapping", "Implement reservation conflict validation", "Add unit tests for ReservationService")
3. **Commit Quality**: All messages are descriptive and in English (no vague messages like "update" or "fix")
4. **Project Evolution**: Commits show a logical development progression (setup → entities → repositories → services → controllers → tests → documentation)
