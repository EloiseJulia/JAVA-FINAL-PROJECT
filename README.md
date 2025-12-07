# Restaurant Reservation API

## Author
- Name: Tom
- Student ID: 2023901563

## Project Description
A comprehensive RESTful API for managing restaurant reservations. The system allows customers to book tables while enforcing business rules such as capacity checks and double-booking prevention. It features JWT authentication for secure access.

## Tech Stack
- Java 21
- Spring Boot 3
- Spring Data JPA
- H2 Database (In-memory)
- Spring Security + JWT

## How to Run
1. Clone the repository.
2. Run `mvn clean install` to build the project.
3. Run `mvn spring-boot:run` to start the server.
4. The API will be available at `http://localhost:8081`.

## Testing
- **API Tests:** Use the `api-tests.http` file in VS Code with the REST Client extension.

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Restaurants
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants` | Get all restaurants |
| POST | `/api/restaurants` | Create a restaurant (Protected) |
| POST | `/api/restaurants/{id}/tables` | Add a table to a restaurant (Protected) |

### Customers
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/customers` | Get all customers |
| POST | `/api/customers` | Register a customer |

### Reservations
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reservations` | Get all reservations |
| GET | `/api/reservations/{id}` | Get reservation details |
| POST | `/api/reservations` | Create a reservation (Protected) |
| PUT | `/api/reservations/{id}/cancel` | Cancel a reservation (Protected) |

## Design Decisions
- **Architecture:** Followed Controller-Service-Repository pattern.
- **DTO Pattern:** Used DTOs for all API inputs and outputs to hide Entity structure.
- **Exception Handling:** Implemented global exception handling with `@RestControllerAdvice`.
- **Security:** Used Stateless JWT authentication.

## How to Run
1. Clone the repository:
   `git clone git@gitee.com:professor_baptiste/java-final-project.git`
2. Navigate to the project root:
   `cd java-final-project` (Switch to my branch: `git checkout 2023901563`)
3. Run the application directly:
   `mvn spring-boot:run`
4. Access the API at `http://localhost:8081`