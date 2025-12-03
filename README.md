# Restaurant Reservation API

## Author

- **Name:** A!an
- **Student ID:** 2023903690

## Project Description

This project is a RESTful API for a Restaurant Reservation System built with Spring Boot. It allows users to manage restaurants, tables, customers, and reservations. The system enforces business rules such as preventing double bookings, respecting restaurant capacity, and adhering to opening hours.

## How to Run

1.  **Clone the repository** (if not already done):
    ```bash
    git clone <repository-url>
    cd java-final-project
    ```

2.  **Build the project**:
    ```bash
    mvn clean install
    ```

3.  **Run the application**:
    ```bash
    mvn spring-boot:run
    ```
    The API will be available at `http://localhost:8080`.

4.  **Access H2 Console** (Optional):
    - URL: `http://localhost:8080/h2-console`
    - JDBC URL: `jdbc:h2:mem:restaurantdb`
    - User: `sa`
    - Password: (empty)

## API Endpoints

### Restaurants

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/restaurants` | Create a new restaurant |
| `GET` | `/api/restaurants` | Get all restaurants |
| `GET` | `/api/restaurants/{id}` | Get restaurant details |
| `POST` | `/api/restaurants/{id}/tables` | Add a table to a restaurant |

### Customers

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/customers` | Register a new customer |
| `GET` | `/api/customers/{id}` | Get customer details |
| `GET` | `/api/customers/{id}/reservations` | Get customer's reservation history |

### Reservations

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/reservations` | Create a new reservation |
| `GET` | `/api/reservations/{id}` | Get reservation details |
| `DELETE` | `/api/reservations/{id}` | Cancel a reservation |

## Design Decisions

### Entity Relationships

-   **Restaurant** (1) <--> (N) **RestaurantTable**: A restaurant has multiple tables.
-   **Customer** (1) <--> (N) **Reservation**: A customer can make multiple reservations.
-   **RestaurantTable** (1) <--> (N) **Reservation**: A table can have multiple reservations over time.

### Availability Logic

To prevent conflicts, the system checks for overlapping reservations using a custom JPQL query in `ReservationRepository`.
A conflict occurs if a new reservation overlaps with an existing non-cancelled reservation on the same table.
We assume a standard reservation duration of **2 hours**.

### Status Flow

Reservations have three statuses:
1.  `PENDING`: Initial state upon creation.
2.  `CONFIRMED`: (Not currently used, but reserved for future payment integration).
3.  `CANCELLED`: Terminal state when a user cancels.

### Exception Handling

A Global Exception Handler (`@RestControllerAdvice`) maps custom exceptions to standard HTTP status codes:
-   `ResourceNotFoundException` -> `404 Not Found`
-   `ConflictException` -> `409 Conflict`
-   `ValidationException` -> `400 Bad Request`

## Testing

An `api-tests.http` file is provided to test the API using the REST Client extension in VS Code or IntelliJ IDEA. It covers both happy paths and edge cases (double booking, past dates, etc.).

