# ReserveEats Backend API

The backend service for the ReserveEats platform, built with Java 21 and Spring Boot 3. It provides a RESTful API adhering to strict enterprise standards, featuring JWT authentication, comprehensive validation, and robust error handling.

## Technical Specifications

- **Language**: Java 21 (LTS)
- **Framework**: Spring Boot 3.3.5
- **Database**: H2 (File-based storage with TCP server enabled)
- **Security**: Spring Security 6 + JSON Web Tokens (JWT)
- **Documentation**: OpenAPI 3 (Swagger UI)
- **Testing**: JUnit 5, Mockito

## Application Architecture

The application follows a layered architecture to ensure separation of concerns:

1.  **Controller Layer**: Handles HTTP requests, input validation (`@Valid`), and response formatting.
2.  **Service Layer**: Contains business logic, transaction management (`@Transactional`), and domain rules.
3.  **Repository Layer**: Interfaces with the database using Spring Data JPA.
4.  **Security Layer**: Custom filters for JWT extraction and validation.

## Getting Started

### Prerequisites
- JDK 21 or higher
- Maven 3.8+ (or use the provided `mvnw` wrapper)

### Installation & Run

1. Navigate to the api directory:
   ```bash
   cd reservation-api
   ```

2. Install dependencies and build:
   ```bash
   ./mvnw clean install
   ```

3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   The server will start on `http://localhost:8080`.

### Database Initialization

To seed the database with an initial set of LA-themed restaurants and the default admin account, run the provided PowerShell script in a separate terminal while the Spring Boot application is running:

```powershell
.\init_data.ps1
```

## Features Implemented

This backend API includes a comprehensive set of features:
-   **Restaurant Management**: CRUD operations for restaurants and their tables.
-   **Reservation System**: Supports creating, confirming, completing, and canceling reservations with robust business rule validation (e.g., no double-booking, capacity checks, operating hours).
-   **Customer Management**: Registration, login, and profile management for customers. Admin can view and delete customers.
-   **Authentication & Authorization**: Secure JWT-based authentication with role-based access control (Admin/Customer).
-   **Loyalty Program**: Customers earn loyalty points upon completing reservations.
-   **Review System**: Allows customers to submit reviews for completed reservations.
-   **Reporting**: Provides monthly reservation statistics for administrators.
-   **H2 Database Integration**: File-based H2 database with a TCP server for external access.

## API Documentation

Interactive API documentation is available via Swagger UI when the application is running.

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI Spec**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Key Endpoints

| Method | Endpoint | Description | Auth Required |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Authenticate and retrieve JWT | No |
| `GET` | `/api/restaurants` | List all restaurants | No |
| `POST` | `/api/reservations` | Create a new reservation | Yes |
| `GET` | `/api/reports/monthly` | Admin analytics report | Yes (Admin) |

## Testing

The project includes a comprehensive suite of unit and integration tests.

Run all tests:
```bash
./mvnw test
```

## Configuration

Configuration is managed via `src/main/resources/application.properties`.

- **Server Port**: 8080
- **H2 Console**: Enabled at `/h2-console`
- **H2 TCP Port**: 9092 (For external DB tool connections)