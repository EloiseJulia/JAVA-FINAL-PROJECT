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

## API Endpoints

### Authentication
| Method | Endpoint              | Description         |
| ------ | ----------------      | ------------------- |
| POST    | /api/auth/register      | Register a new customer account |
| POST    | /api/auth/login | Login to receive a JWT Bearer Token |

### Restaurants

| Method | Endpoint              | Description         |
| ------ | ----------------      | ------------------- |
| GET    | /api/restaurants      | Get all restaurants |
| GET    | /api/restaurants/{id} | Get detailed information of a specific restaurant |

### Reservations

| Method | Endpoint          | Description        |
| ------ | ----------------- | ------------------ |
| GET   | /api/reservations | Get reservation history for the current user |
| GET    | /api/reservations/all | Get ALL system reservations (Admin Dashboard) |
| POST   | /api/reservations | Create a new reservation (Auto-assign table)|
| DELETE | /api/reservations/{id} | Cancel a specific reservation |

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

I have successfully implemented **3 major bonus categories**, demonstrating professional-grade development practices including security, testing, and algorithmic logic.

| Bonus Category | Status | Implementation Details |
| :--- | :---: | :--- |
| **Bonus 1: Unit Tests (JUnit 5)** | ✅ **Done** | • **Service Layer Testing**: Implemented comprehensive tests for `ReservationService`.<br>• **Mockito**: Used Mockito to isolate dependencies and mock Repository behaviors.<br>• **Scenarios**: Covered 5+ test cases including success paths, capacity limit errors, and double-booking conflicts. |
| **Bonus 2: JWT Authentication** | ✅ **Done** | • **Security Architecture**: Integrated **Spring Security 6** with stateless **JWT** (JSON Web Token) authentication.<br>• **RBAC**: Implemented Role-Based Access Control. Differentiated between `USER` (can only see own data) and `ADMIN` (can access dashboard data).<br>• **Protection**: Secured endpoints using `@PreAuthorize` and `JwtAuthenticationFilter`. |
| **Bonus 4: Advanced Features** | ✅ **Done** | • **Smart Table Assignment**: Designed a "Best-Fit" algorithm that automatically selects the most efficient table based on party size and time slots, eliminating manual errors.<br>• **Swagger/OpenAPI**: Integrated `springdoc-openapi` to generate interactive API documentation (`/swagger-ui.html`), supporting direct JWT authorization in the browser. |

---