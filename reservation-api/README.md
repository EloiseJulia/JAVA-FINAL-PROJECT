- # Restaurant Reservation API

  ## Author
  - Name: Danny
  - Student ID: 2023905333

  ## Project Description
  A RESTful API for managing restaurant reservations. This system allows customers to browse restaurants, check table availability, and make reservations. Restaurant owners can manage their tables and track bookings.

  Built with Spring Boot 3.5.8 and Java 21, using H2 in-memory database for development.

  ## System Design

  ### Entities and Their Relationships
  Based on the project requirements, the system is built around the following entities with these relationships:

  ```
  Restaurant 1 ────* Table
     ↑                ↑
     │                │
     └───* Reservation *─── Customer
  
  Reservation ───* TimeSlot
  ```

  - **1:N relationship**: One restaurant has many tables
  - **1:N relationship**: One table can have many reservations
  - **1:N relationship**: One customer can have many reservations
  - **M:1 relationship**: A reservation belongs to one table, one restaurant, and one customer
  - **M:1 relationship**: A reservation occupies one time slot

  ### Required Fields for Each Entity

  #### Restaurant
  - id: Long (primary key)
  - name: String (required)
  - address: String (required)
  - phoneNumber: String (with format validation)
  - openingHours: String (business hours)
  - createdAt: LocalDateTime

  #### DiningTable
  - id: Long (primary key)
  - restaurantId: Long (foreign key to Restaurant)
  - tableNumber: String (table identifier)
  - capacity: Integer (1-20 people)
  - restaurant: Restaurant (relationship)

  #### Customer
  - id: Long (primary key)
  - email: String (unique, required, format validation)
  - fullName: String (required)
  - phoneNumber: String (optional)
  - createdAt: LocalDateTime

  #### Reservation
  - id: Long (primary key)
  - reservationCode: String (unique booking reference)
  - customerId: Long (foreign key to Customer)
  - restaurantId: Long (foreign key to Restaurant)
  - tableId: Long (foreign key to Table)
  - date: LocalDate (booking date)
  - timeSlotId: Long (foreign key to TimeSlot)
  - numberOfGuests: Integer (minimum 1)
  - status: ReservationStatus (enum: PENDING, CONFIRMED, CANCELLED, COMPLETED)
  - createdAt: LocalDateTime
  - updatedAt: LocalDateTime
  - customer: Customer (relationship)
  - restaurant: Restaurant (relationship)
  - table: DiningTable (relationship)
  - timeSlot: TimeSlot (relationship)

  #### TimeSlot
  - id: Long (primary key, recommended to use startTime.toSecondOfDay())
  - startTime: LocalTime (start time of slot)
  - durationMinutes: Integer (30-180 minutes)
  - label: String (display name like "Dinner")

  ## API Endpoints

  ### Restaurant Management (/api/v1/restaurants)
  - `GET /` - Get all restaurants
  - `GET /{id}` - Get restaurant details
  - `GET /{id}/availability?date=2025-12-05` - Check availability for a specific date

  ### Customer Management (/api/v1/customers)
  - `POST /` - Register a new customer
  - `GET /{id}` - Get customer profile
  - `GET /{id}/reservations` - Get customer's reservation history

  ### Reservation Management (/api/v1/reservations)
  - `POST /` - Create a new reservation (201 Created)
  - `GET /{id}` - Get reservation details (200 OK)
  - `PATCH /{id}/cancel` - Cancel a reservation (200 OK or 409 Conflict)
  - `GET /customer/{customerId}` - Get customer's reservation history (200 OK)

  ## Time Slot Representation
  The system represents time using the `TimeSlot` entity rather than exact `LocalDateTime` values:
  - Predefined time slots (e.g., 12:00-14:00 for lunch, 18:00-20:00 for dinner)
  - Each slot has a unique ID (recommended to use start time in seconds, e.g., 18:00=64800)
  - Includes start time, duration in minutes, and a label
  - This approach simplifies availability checking and avoids edge cases with partial hour bookings

  ## Checking Reservation Conflicts
  The system implements multiple layers of protection against reservation conflicts:

  ### Database Layer
  ```sql
  ALTER TABLE reservation 
  ADD CONSTRAINT uk_table_date_slot 
  UNIQUE (table_id, date, time_slot_id);
  ```

  ### Service Layer
  ```java
  List<DiningTable> availableTables = tables.stream()
      .filter(table -> !reservationRepository.existsByTableAndDateAndTimeSlotId(
          table, date, slot.getId()
      ))
      .collect(Collectors.toList());
  ```

  ### Business Rule Validation
  - Capacity validation: `table.getCapacity() >= request.getNumberOfGuests()`
  - Time validation: `!request.getDate().isBefore(LocalDate.now())`
  - Business hours validation

  ## Possible Exceptions
  The system handles the following exception scenarios through custom exception classes and a global exception handler:

  - `ValidationException` - Input validation failures (400 Bad Request)
    - Missing required fields
    - Invalid email format
    - Invalid date format
    - Negative values
    
  - `ResourceNotFoundException` - Resource not found (404 Not Found)
    - Restaurant not found
    - Reservation not found
    - Customer not found

  - `ConflictException` - Business rule violations (409 Conflict)
    - Double booking (same table, same time)
    - Exceeding table capacity
    - Invalid status transitions

  ## Valid Status Transitions
  The reservation status follows this state machine:

  ```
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
  ```

  **Valid transitions**:
  - PENDING → CONFIRMED (confirm reservation)
  - PENDING → CANCELLED (cancel reservation)
  - CONFIRMED → CANCELLED (cancel confirmed reservation)
  - CONFIRMED → COMPLETED (system automatically marks past reservations as completed)

  **Invalid transitions**:
  - CANCELLED → Any state (cancelled reservations cannot be modified)
  - COMPLETED → Any state (completed reservations cannot be modified)
  - CREATE → COMPLETED (reservations cannot be created directly as completed)

  All status transitions must be validated at the service layer to prevent illegal changes.

  ## Design Decisions

  ### Entity Structure
  The system is built around five core entities:
  - `Restaurant`: Contains basic information, address, and contact details
  - `DiningTable`: Represents tables within restaurants with capacity constraints
  - `Customer`: Manages customer profiles with unique email addresses
  - `Reservation`: Core business entity tracking bookings with status management
  - `TimeSlot`: Simplifies availability checking and prevents time conflicts

  ### TimeSlot Approach
  Instead of using exact datetime values for reservations, a time slot system was implemented:
  - Slots are predefined (e.g., 12:00-14:00 for lunch, 18:00-20:00 for dinner)
  - Each slot has a unique ID based on start time in seconds
  - This approach simplifies availability checking and avoids edge cases with partial hour bookings

  ### Business Rules Implementation
  All business rules are enforced at the service layer before persistence:
  - Double-booking prevention: Unique constraint on table+date+timeSlot in database
  - Capacity validation: Check guest count against table capacity
  - Time validation: Reject past dates and times outside restaurant hours
  - Status transitions: Only allow valid state changes (PENDING → CANCELLED/CONFIRMED)

  ### API Design
  - RESTful principles with versioned endpoints (`/api/v1/`)
  - DTO pattern to prevent entity exposure
  - Meaningful HTTP status codes:
    - 200 OK: Successful GET requests
    - 201 Created: Successful POST requests with Location header
    - 400 Bad Request: Validation failures
    - 404 Not Found: Resource not found
    - 409 Conflict: Business rule violation (e.g., double-booking)

  ## Challenges & Solutions

  ### Challenge 1: Preventing Double-Booking
  **Solution**: Implemented multiple layers of protection:
  - Database-level unique constraint on `(table_id, date, time_slot_id)`
  - Service layer validation before creation
  - Repository method to check availability

  ### Challenge 2: Time Slot Management
  **Solution**: Created a predefined `TimeSlot` entity:
  - Initialize common slots (lunch, dinner) in `DataInitializer`
  - Use consistent IDs based on start time in seconds
  - Enable easy querying with `findAllByOrderByStartTimeAsc()`

  ### Challenge 3: Clean Code Compliance
  **Solution**: Strict adherence to requirements:
  - Methods kept under 25 lines through proper decomposition
  - No magic numbers (used constants for status values, time calculations)
  - Meaningful naming conventions throughout
  - Proper encapsulation with private fields and public getters/setters only where needed

  ### Challenge 4: Business Rule Validation
  **Solution**: Created custom exceptions and error handling:
  - `ConflictException` for business rule violations
  - `ValidationException` for input validation failures
  - `ResourceNotFoundException` for missing entities
  - Unified error responses via `GlobalExceptionHandler`

  ## Testing
  The project includes comprehensive API tests:
  - Happy path scenarios (successful reservations, valid queries)
  - Error scenarios (double-booking attempts, capacity violations)
  - Edge cases (past dates, invalid inputs)
  - Business rule validation tests

  Tests can be executed using REST Client in VS Code with the `api-tests.http` file.

  ## Technology Stack
  - Java 21
  - Spring Boot 3.5.8
  - Spring Data JPA
  - H2 Database (in-memory)
  - Lombok (for boilerplate reduction)
  - Jakarta Validation
  - RESTful API design
  - Maven build system

  ## How to Run

  1. Clone the repository
  ```bash
  git clone git@gitee.com:professor_baptiste/java-final-project.git
  cd java-final-project
  ```

  2. Switch to your personal branch (your student ID)
  ```bash
  git checkout 2023905333
  ```

  3. Navigate to the project directory
  ```bash
  cd reservation-api
  ```

  4. Run the application
  ```bash
  mvn spring-boot:run
  ```

  5. API available at: http://localhost:8081
