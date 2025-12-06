# Restaurant Reservation API

## Author

**⚠️ IMPORTANT: Please fill in your information below before submission!**

- Name: Noah
- Student ID: 2023901706

## Project Description

This is a Restaurant Reservation System API built with Spring Boot. The system allows customers to browse restaurants, check table availability, and make reservations. Restaurant owners can manage their tables and track bookings.

## How to Run

1. Clone the repository
2. Navigate to the project folder:
   ```bash
   cd reservation-api
   ```
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
4. API will be available at: `http://localhost:8080`
5. H2 Console (for database inspection): `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:restaurantdb`
   - Username: `sa`
   - Password: (leave empty)

## API Endpoints

### Restaurants

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants` | Get all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant details |
| GET | `/api/restaurants/{id}/availability?date=YYYY-MM-DD` | Check restaurant availability for a date |

### Reservations

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reservations` | Create a new reservation |
| GET | `/api/reservations/{id}` | Get reservation details |
| GET | `/api/reservations/customer/{customerId}` | Get customer's reservation history |
| DELETE | `/api/reservations/{id}` | Cancel a reservation |

### Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Register a new customer |
| GET | `/api/customers/{id}` | Get customer profile |

## Request/Response Examples

### Create Customer

**Request:**
```json
POST /api/customers
{
  "name": "John Doe",
  "phoneNumber": "1234567890"
}
```

**Response:**
```json
{
  "id": 1,
  "name": "John Doe",
  "phoneNumber": "1234567890"
}
```

### Create Reservation

**Request:**
```json
POST /api/reservations
{
  "customerId": 1,
  "restaurantId": 1,
  "date": "2025-12-10",
  "time": "19:00",
  "guestCount": 4
}
```

**Response:**
```json
{
  "id": 1,
  "reservationDate": "2025-12-10",
  "reservationTime": "19:00",
  "guestCount": 4,
  "status": "PENDING",
  "customerId": 1,
  "customerName": "John Doe",
  "tableId": 1,
  "tableNumber": "T-01",
  "tableCapacity": 4
}
```

### Check Availability

**Request:**
```
GET /api/restaurants/1/availability?date=2025-12-10
```

**Response:**
```json
{
  "restaurantId": 1,
  "restaurantName": "Fine Dining Restaurant",
  "date": "2025-12-10",
  "availableTables": [
    {
      "tableId": 1,
      "tableNumber": "T-01",
      "capacity": 4,
      "tableType": "STANDARD_TABLE"
    }
  ]
}
```

## Design Decisions

### Entity Relationships

- **Restaurant** has many **RestaurantTable** (One-to-Many)
- **RestaurantTable** belongs to one **Restaurant** (Many-to-One)
- **Reservation** belongs to one **Customer** and one **RestaurantTable** (Many-to-One for both)
- **Customer** can have many **Reservation** (One-to-Many)

### Reservation Status Flow

```
PENDING → CONFIRMED → COMPLETED
    ↓
CANCELLED
```

- Reservations start as `PENDING`
- Can be cancelled from `PENDING` or `CONFIRMED` status
- Cannot cancel `COMPLETED` reservations

### Availability Checking

- The system checks for table availability by:
  1. Finding all tables in the restaurant
  2. Filtering tables that have enough capacity
  3. Checking if tables are within restaurant opening hours
  4. Verifying no active reservations (PENDING or CONFIRMED) exist for the same table, date, and time

### Time Conflict Detection

- The system prevents double-booking by checking exact date and time matches
- Only active reservations (PENDING or CONFIRMED) are considered when checking conflicts
- CANCELLED and COMPLETED reservations do not block new bookings

### Table Selection Algorithm

- When creating a reservation, the system:
  1. Finds all tables in the restaurant
  2. Sorts tables by capacity (preferring tables that match guest count closely)
  3. Selects the first available table that meets all criteria

## Business Rules Enforced

1. **No double-booking**: A table cannot be reserved twice for the same time slot
2. **Capacity check**: Number of guests must not exceed table capacity
3. **Opening hours**: Reservations only during restaurant opening hours
4. **No past reservations**: Cannot book for dates/times in the past
5. **Cancellation rules**: Can only cancel PENDING or CONFIRMED reservations

## Technology Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Lombok**
- **Bean Validation**

## Project Structure

```
com.restaurant.reservation_api/
├── controller/      # REST controllers
├── service/         # Business logic
├── repository/      # Data access layer
├── model/           # Entity classes
├── dto/             # Data Transfer Objects
│   ├── request/     # Request DTOs
│   └── response/    # Response DTOs
├── exception/       # Custom exceptions
└── util/            # Utility classes
```

## Challenges & Solutions

### Challenge 1: Time Conflict Detection
**Problem**: Need to prevent double-booking of tables at the same time.

**Solution**: Implemented a query in `ReservationRepository` that checks for existing reservations with the same date, time, table, and active status (PENDING or CONFIRMED).

### Challenge 2: Table Selection
**Problem**: Need to automatically select the best available table for a reservation.

**Solution**: Implemented a sorting algorithm in `ReservationService.findAvailableTable()` that prioritizes tables with capacity closest to the guest count, then checks each table for availability.

### Challenge 3: Opening Hours Validation
**Problem**: Need to handle restaurants that might have opening hours spanning midnight (e.g., 22:00 to 02:00).

**Solution**: Added logic in `validateOpeningHours()` method in `ReservationService` to handle both normal hours (opening < closing) and overnight hours (opening > closing).

## Testing

See `api-tests.http` for comprehensive API test scenarios including:
- Happy path scenarios
- Error scenarios
- Business rule violations
- Validation errors

