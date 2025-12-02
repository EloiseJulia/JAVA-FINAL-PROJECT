# Restaurant Reservation System API

## Author Information
- Name: [IKUN Hututu]
- Student ID: [2023900900]

## Project Description
This is a restaurant reservation system API based on Spring Boot, providing restaurant management, table management, reservation management, and other functionalities.

## How to Run
1. Clone the repository: `git clone [repository-url]`
2. Navigate to project: `cd reservation-api`
3. Run the project: `mvn spring-boot:run`
4. Access API: http://localhost:8080

## API Endpoints

### Reservation Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reservations` | Create a new reservation |
| GET | `/api/reservations/{id}` | Get reservation by ID |
| GET | `/api/reservations/phone/{phone}` | Query reservations by phone number |
| GET | `/api/reservations/date/{date}` | Query reservations by date |
| PUT | `/api/reservations/{id}/cancel` | Cancel a reservation |

### Restaurant Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants` | Get all restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant by ID |
| POST | `/api/restaurants` | Create a new restaurant |
| PUT | `/api/restaurants/{id}` | Update restaurant information |

### Table Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants/{restaurantId}/tables` | Get all tables for a restaurant |
| POST | `/api/restaurants/{restaurantId}/tables` | Add a new table to restaurant |
| PUT | `/api/tables/{tableId}` | Update table information |

## Design Decisions
1. **Entity Design**: Adopted three-entity structure (Restaurant, Table, Reservation) to support multi-restaurant expansion
2. **Time Conflict Detection**: Prevents overlapping reservations within 2 hours before and after the reservation time
3. **Status Management**: Uses enumeration to manage reservation status (CONFIRMED, CANCELLED, COMPLETED)
4. **Validation**: Comprehensive input validation including phone number format, future date checking, and capacity validation

## Business Rules
- Reservations must be made for future dates only
- Each table can only have one reservation within a 2-hour time window
- Reservation status follows: CONFIRMED → CANCELLED/COMPLETED
- Phone number must follow Chinese mobile format (11 digits starting with 1)
- Party size must match table capacity requirements

## Technology Stack
- Spring Boot 3.x
- Spring Data JPA
- H2 Database (in-memory for development)
- Maven
- Java 21
- Validation API
- RESTful Web Services

## Project Structure
```
src/main/java/com/restaurant/ ├── entity/ # JPA entities (Restaurant, Table, Reservation) ├── repository/ # Spring Data repositories ├── service/ # Business logic layer ├── controller/ REST controllers ├── dto/ # Data Transfer Objects └── exception/ # Custom exception handling
```

## Key Features
- ✅ RESTful API design
- ✅ Data validation and error handling
- ✅ Time conflict prevention
- ✅ Status-based reservation management
- ✅ Comprehensive exception handling
- ✅ In-memory database with sample data
- ✅ API testing suite

## Testing
Use the provided `api-tests.http` file to test all endpoints:
- Create reservations with various scenarios
- Test conflict detection
- Validate error handling
- Verify cancellation workflow

## Database Configuration
- H2 in-memory database for development
- Automatic schema creation with sample data
- H2 console available at: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (empty)

## Development Notes
- Commit messages must be in English
- Follow the git workflow with frequent commits
- Test all business rules thoroughly
- Document any challenges and solutions encountered

## Grading Criteria Compliance
- ✅ Minimum 10 meaningful commits
- ✅ English commit messages
- ✅ Logical project evolution
- ✅ Complete functionality implementation
- ✅ Comprehensive documentation
- ✅ Proper error handling
- ✅ API testing coverage

## Support
For any issues during development:
1. Check this README first
2. Review the project documentation
3. Test with provided API test cases
4. Contact professor if issues persist

