# Restaurant Reservation API

## Author

- Name: Link
- Student ID: 2023902039

## Project Description

This is a professional-grade **RESTful API** for a restaurant reservation system built with **Spring Boot 3**.

The system solves the problem of table management and double-booking by implementing an intelligent **Automatic Table Assignment Algorithm**. It features secure access control using **JWT (JSON Web Tokens)** and Role-Based Access Control (RBAC).

**Key Features:**
- 🔐 **Secure Authentication**: User registration and login with BCrypt password hashing and JWT.
- 🚫 **Conflict Prevention**: Strict business rules to prevent double-booking.
- 🧠 **Smart Allocation**: Automatically assigns the best-fitting table based on party size.
- 🛡️ **Robust Validation**: Comprehensive input validation and global exception handling.

## How to Run

1. **Clone the repository**
   ```bash
   git clone https://gitee.com/professor_baptiste/java-final-project.git
2. **Navigate to project folder AND Switch to my branch**
    ```bash
    cd java-final-project
    git checkout 2023902039
    cd reservation-api
3. **Run the application**
    ```bash
    mvn spring-boot:run
4. **Access the API**
   - **Base URL**: `http://localhost:8080/api`
     > *Note: Accessing the base URL directly in a browser will return `403 Forbidden`. Please use specific endpoints or Swagger UI.*
   - **H2 Console**: `http://localhost:8080/h2-console`
     - **JDBC URL**: `jdbc:h2:mem:restaurantdb`
     - **User**: `sa` / **Password**: (empty)
   - **Swagger UI**: `http://localhost:8080/swagger-ui.html` (Interactive Documentation)
   - **Test Accounts (Pre-seeded):**
     - **User**: `email: test@student.com` / `password: password123` (For regular booking flows)
     - **Admin**: `email: admin@restaurant.com` / `password: admin123` (For testing RBAC / Admin Dashboard)

   > **💡 Tip 1: How to test Secured Endpoints in Swagger**
   > 1. Go to `AuthController` -> `/login` -> Execute with the Admin or User credentials above.
   > 2. Copy the `token` string from the response body.
   > 3. Click the green **Authorize** button at the top right of the page.
   > 4. Enter `<your_token>` (e.g., `eyJhbG...`) and click **Authorize**.
   > 5. Close the modal. Now you can successfully execute protected endpoints like `/api/reservations`.
   >
   > **⚠️ Tip 2: Date Format Requirement**
   > When testing `POST /api/reservations`, you MUST strictly follow the format **`"yyyy-MM-dd HH:mm:ss"`** (Space separator, no 'T' or 'Z').
   > - ❌ **Wrong (Swagger Default):** `"2025-12-25T18:00:00.000Z"`
   > - ✅ **Correct:** `"2025-12-25 18:00:00"`
   ---
5. **Run Manual API Scenarios (Integration Testing)**
   - **Tool**: VSCode with "REST Client" extension installed.
   - **File**: Open `api-tests.http` in the project root.
   - **Action**: Click the **"Send Request"** link appearing above each test block sequentially.
   - **Coverage**: Verifies 17+ scenarios including RBAC flows, Review System logic, and Error Handling.

6. **Run Unit Tests (Automated)**
   - **Command**: Open a terminal and run `mvn test`.
   - **Scope**: Executes the **JUnit 5 + Mockito** test suite (Bonus 1).
   - **Purpose**: Verifies strict business logic in `ReservationService` and `ReviewService` without database dependencies.

   
## API Endpoints

### Authentication
| Method | Endpoint              | Description                                      | Access |
| :----- | :-------------------- | :----------------------------------------------- | :----- |
| POST   | `/api/auth/register`  | Register a new customer account                  | Public |
| POST   | `/api/auth/login`     | Login to receive a JWT Bearer Token              | Public |

### Customers
| Method | Endpoint              | Description                                      | Access |
| :----- | :-------------------- | :----------------------------------------------- | :----- |
| GET    | `/api/customers/me`   | Get profile details of the currently logged-in user | User   |

### Restaurants
| Method | Endpoint              | Description                                      | Access |
| :----- | :-------------------- | :----------------------------------------------- | :----- |
| GET    | `/api/restaurants`    | Get a list of all restaurants                    | Public |
| GET    | `/api/restaurants/{id}`| Get detailed information of a specific restaurant| Public |

### Reservations
| Method | Endpoint              | Description                                      | Access |
| :----- | :-------------------- | :----------------------------------------------- | :----- |
| GET    | `/api/reservations`   | Get reservation history for the **current user** | User   |
| GET    | `/api/reservations/all`| Get **ALL** system reservations (Admin Dashboard)| **Admin**|
| POST   | `/api/reservations`   | Create a new reservation (Auto-assign table)     | User   |
| PUT    | `/api/reservations/{id}/complete` | Mark a reservation as **COMPLETED** (Enables review) | **Admin** |
| DELETE | `/api/reservations/{id}`| Cancel a specific reservation                    | Owner/Admin |

### Reviews (Bonus)
| Method | Endpoint              | Description                                      | Access |
| :----- | :-------------------- | :----------------------------------------------- | :----- |
| GET    | `/api/reviews?restaurantId={id}` | View all reviews for a specific restaurant | Public |
| POST   | `/api/reviews`        | Submit a review (Requires a `COMPLETED` reservation) | User   |
| DELETE | `/api/reviews/{id}`   | Delete a review                                  | Owner/Admin |

## Project Structure

I organized the project following standard Spring Boot conventions to ensure **Separation of Concerns**:

```text
src/main/java/com/restaurant/reservation_api
├── config/              # Configuration classes (OpenAPI, DataInitializer)
├── constant/            # Global Constants (BusinessConstants)
├── controller/          # REST Controllers (API Layer)
├── dto/                 # Data Transfer Objects (Request/Response)
│   ├── request/
│   └── response/
├── enums/               # Enums (Role, ReservationStatus)
├── exception/           # Global Exception Handling & Custom Exceptions
├── model/               # JPA Entities (Database Schema)
├── repository/          # Data Access Layer (Spring Data JPA)
├── security/            # Security Config & JWT Filter
├── service/             # Business Logic Layer
└── util/                # Utility classes (JWT Token Generator)
```
## Design Decisions

### 1. Architecture & DTO Pattern
I strictly followed the **Controller-Service-Repository** layer pattern.
- **DTOs (Data Transfer Objects)**: I used `request` and `response` DTOs (e.g., `CreateReservationRequest`, `RestaurantResponse`) to decouple the internal database entities from the external API. This prevents exposing sensitive data and solves JSON infinite recursion issues caused by bidirectional relationships.

### 2. Automatic Table Assignment Logic
Instead of letting users pick a table ID (which is prone to errors), I implemented a **"Best-Fit" strategy**:
1.  **Filter**: Find all tables in the restaurant where `capacity >= guestCount`.
2.  **Sort**: Order tables by capacity in **ascending order**. This ensures a party of 2 is assigned a 2-seater table before a 6-seater table, optimizing space usage.
3.  **Check Availability**: Iterate through the sorted list and pick the first table that has no time conflicts for the requested slot.

### 3. Status Flow
I used a Java `Enum` to manage reservation statuses:
- `PENDING`: Default status upon creation.
- `CANCELLED`: When a user deletes their reservation.
- `CONFIRMED`: System confirmed status.

### 4. Reservation Modification Strategy (Immutable Records)
I intentionally **omitted the UPDATE (PUT)** endpoint for reservations.

**Reasoning:**
Changing a reservation (e.g., modifying guest count or time) effectively requires a complete re-calculation of table availability and allocation logic. To ensure **data integrity** and prevent race conditions (e.g., double-booking during a modification transaction), I adopted an **"Immutable Reservation" pattern**.

**User Workflow:**
If a customer wishes to change their booking, the standard workflow is:
1.  **Cancel** the existing reservation (releasing the table immediately).
2.  **Create** a new reservation with the desired details.
This approach significantly simplifies backend complexity and eliminates the risk of allocation errors during updates.

### 5. Availability Checking Strategy & Time Slots
I consciously chose **not** to implement a "List Available Time Slots" endpoint (`GET /slots`).

**Reasoning:**
In the context of the **"Smart Table Assignment" algorithm** (my chosen Bonus feature), the system dynamically optimizes capacity in real-time. Pre-calculating a list of all available slots for all table combinations is computationally expensive and redundant for this API architecture.

**How it works instead:**
- The client acts optimistically and sends the desired time (e.g., "19:00").
- The system checks availability instantly during the `POST` request.
- **Feedback Loop**:
  - ✅ **Success**: Reservation created (201).
  - ❌ **Conflict**: Returns `409 Conflict` immediately. The client can then suggest a different time (e.g., +30 mins) to the user.
This approach adheres to the **Fail-Fast** principle.
---

## Challenges & Solutions

### 1. Swagger 500 Error with Principal
- **Problem:** The Swagger UI crashed with a 500 error because it tried to serialize the `Principal` object injected by Spring Security in the controllers.
- **Solution:** I replaced `Principal` with `@AuthenticationPrincipal UserDetails` and added `@Parameter(hidden = true)` to ensure Swagger ignores backend-injected parameters. I also configured `OpenApiConfig` to ignore the `Principal` class globally.

### 2. Dependency Conflicts (Maven)
- **Problem:** I initially faced `java.lang.NoSuchMethodError` and `BeanDefinitionOverrideException` due to version mismatches between Spring Boot 3.5.x and SpringDoc.
- **Solution:** I stabilized the project by strictly aligning the dependencies to the **"Golden Combination"**: **Spring Boot 3.5.8** + **SpringDoc 2.8.14** + **JJWT 0.11.5**, ensuring full ecosystem compatibility.

### 3. H2 Database Data Persistence
- **Problem:** Testing the API was difficult because the in-memory database was empty on every restart.
- **Solution:** I implemented a `DataInitializer` class that implements `CommandLineRunner`. It automatically seeds the database with a restaurant, tables, and an Admin user (`admin@restaurant.com`) whenever the application starts.

## 🏆 Bonus Features & Achievements

I have successfully implemented **4 major bonus categories**, creating a full-stack experience with complex business logic, security, and testing.

| Bonus Category | Status | Implementation Details |
| :--- | :---: | :--- |
| **Bonus 1: Unit Tests (JUnit 5)** | ✅ **Done** | • **Service Layer Testing**: Implemented comprehensive tests for `ReservationService` and `ReviewService`.<br>• **Mockito**: Used Mockito to isolate dependencies.<br>• **Scenarios**: Covered success paths, capacity conflicts, permission checks, and review validation rules. |
| **Bonus 2: JWT Authentication** | ✅ **Done** | • **Security Architecture**: Integrated **Spring Security 6** with stateless **JWT** authentication.<br>• **RBAC**: Implemented Role-Based Access Control (`USER` vs `ADMIN`).<br>• **Protection**: Secured endpoints using `@PreAuthorize` and custom filters. |
| **Bonus 3: Review System** | ✅ **Done** | • **Business Logic**: Enforced strict rules so **only customers with a `COMPLETED` reservation** can leave a review.<br>• **Entities**: Designed `Review` entity related to `Customer` and `Restaurant`.<br>• **Admin Feature**: Added capability for Admins to mark reservations as completed to enable the review flow. |
| **Bonus 4: Advanced Features** | ✅ **Done** | • **Smart Table Assignment**: Designed a "Best-Fit" algorithm that automatically selects the most efficient table based on party size.<br>• **Swagger/OpenAPI**: Integrated `springdoc-openapi` to generate interactive API documentation (`/swagger-ui.html`) with JWT support. |

---