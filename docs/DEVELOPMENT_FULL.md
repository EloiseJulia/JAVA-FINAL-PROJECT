# Development Notes

## Overview
- This project started as a Spring Boot 3.3.5 backend for managing restaurant reservations.
- It has since evolved into a full-stack application with a Vue 3 frontend, an Admin Dashboard, a loyalty points system, and reservation analytics.
- The layered architecture (DTOs → Controllers → Services → Repositories) ensures modularity and maintainability.
- All core business rules are validated at the service layer, protected by Spring Security with JWT.

## Technology Stack Updates
- **Backend**: Java 21, Spring Boot 3.3.5, Spring Data JPA, Spring Security 6, JJWT, SpringDoc OpenAPI.
- **Frontend**: Vue.js 3 (Composition API), Vite, Bootstrap 5, Axios, Vue Router, Chart.js (for reporting).
- **Database**: H2 (switched from in-memory to file-based persistence for development, with H2 TCP Server for external connection).
- **Build Tools**: Maven (backend), npm (frontend).

## Current Backend Implementation
- **Entities**: `Restaurant`, `TableEntity`, `Reservation`, `ReservationStatus`, `Customer` (now includes `loyaltyPoints`), `Review`, `UserAccount` (linked to `Customer`), `UserRole`.
- **Repositories**: Spring Data JPA interfaces with custom queries for conflict detection, customer history, review lookup, and **new native query for monthly reservation reports**.
- **DTOs**: Comprehensive request/response DTOs for all entities and operations. Updated `CustomerResponse` to include `loyaltyPoints`, `AuthResponse` for `customerId`. `MonthlyReportResponse` added for analytics.
- **Services**:
  - `RestaurantService`: Handles creation, listing, detail, hours validation, and availability.
  - `CustomerService`: Manages customer registration (creates customer + user account), profile lookup, and now supports `getAllCustomers()` and `deleteCustomer()` for admin purposes.
  - `ReservationService`: Enforces all reservation business rules (time, capacity, conflicts, status transitions). **Updated to award `loyaltyPoints` to customer on `completeReservation()`. Added `getMonthlyReport()` for analytics.**
  - `ReviewService`: Manages review creation and listing.
  - `AuthService`: Handles user registration and login, JWT issuance.
- **Controllers**:
  - `RestaurantController`: For restaurant operations (create requires ADMIN, GET is public).
  - `ReservationController`: Manages reservation lifecycle.
  - `CustomerController`: Customer registration (public), profile lookup, history. **New endpoints: `GET /api/customers` (ADMIN), `DELETE /api/customers/{id}` (ADMIN).**
  - `ReviewController`: Review operations.
  - `AuthController`: User authentication.
  - **New `ReportController`**: `GET /api/reports/monthly` (ADMIN only) to provide reservation statistics.
- **Security**:
  - `SecurityConfig`: Configures stateless JWT filtering. **Updated to grant public access to `GET /api/restaurants/**`, and ADMIN role for `GET /api/customers`, `DELETE /api/customers/**`, `GET /api/reports/**`.**
  - `AdminInitializer`: Seeds `admin@example.com` / `admin123` on startup.
- **Database Configuration**:
  - `application.properties`: Switched H2 from in-memory (`jdbc:h2:mem:`) to file-based persistence (`jdbc:h2:file:./data/restaurantdb`). **Enabled `MODE=MySQL` for potential compatibility.**
  - `H2ServerConfig`: **New configuration to start H2 TCP Server on port 9092**, allowing external tools (like Metabase or custom clients) to connect.

## Current Frontend Implementation (`reservation-frontend`)
- **Framework**: Vue.js 3 with Vite.
- **UI**: Bootstrap 5 for responsive and modern styling.
- **Routing**: `vue-router` for SPA navigation (`/`, `/reserve/:id`, `/login`, `/admin`).
- **API Client**: `axios` integrated with a request interceptor to automatically attach JWT tokens.
- **Pages/Components**:
  - **`RestaurantList.vue`**: Displays a dynamic list of restaurants with custom icons and "Book Now" links. Features a Hero section.
  - **`ReservationForm.vue`**: Multi-step booking process. Includes a quick auto-register/login for guests. Handles date/time selection, party size, availability check, and table selection. Time formatting adjusted to prevent timezone issues.
  - **`Login.vue`**: Dedicated login page for admin and users. Clears `localStorage` on mount to prevent token conflicts.
  - **`AdminDashboard.vue`**: Secure dashboard for administrators.
    - **User Management Tab**: Lists all registered customers (ID, Name, Email, Phone, **Loyalty Points**), with functionality to delete users.
    - **Reports Tab**: Displays reservation analytics using `vue-chartjs` and Chart.js, visualizing monthly reservation counts per restaurant.
- **Build/Dev**: `vite.config.js` includes proxy configuration to forward `/api` requests to the backend, solving CORS issues.

## Progress & Key Development Decisions
- **Full-stack integration**: Successfully connected Vue frontend to Spring Boot backend.
- **Data Persistence**: Switched H2 to file-based mode for persistent data across restarts, essential for features like analytics.
- **H2 TCP Server**: Enabled for potential external tool access.
- **Idempotent Data Seeding**: `start_project.ps1` script ensures a clean database start (deletes `data` folder) and reseeds standard restaurant data for consistent demos.
- **Authentication Handling**: Implemented robust JWT token management in frontend (`localStorage`, Axios interceptor) and backend (`JwtAuthenticationFilter`, `SecurityConfig`). Addressed login conflicts by clearing old tokens.
- **UI/UX Enhancements**: Used Bootstrap and Vue components to create a visually appealing and intuitive user experience for both customers and admins.
- **Reporting**: Implemented backend aggregation query (native SQL) and frontend visualization (Chart.js) for monthly reservation reports.
- **Issue Resolution**:
  - **Frontend Import Errors**: Resolved dependency installation and configuration issues.
  - **Timezone Bug**: Fixed `Date.toISOString()` misbehavior by using custom local time formatting.
  - **H2 Dialect Errors**: Explicitly set Hibernate dialect for H2 in `application.properties` and `test/resources/application.properties`.
  - **H2 Server Port Conflict**: Disabled H2 TCP Server for test environment using `@ConditionalOnProperty`.

## How to Run (Recommended)
Use the `start_project.ps1` PowerShell script in the project root:
```powershell
./start_project.ps1
```
This script handles starting both backend and frontend, seeding data, and opening the browser.

## Next Steps / Future Enhancements
- Enhance Admin Dashboard with restaurant editing/deletion features.
- Implement customer profile page in frontend to view their loyalty points and reservation history.
- Add real-time updates for availability or new reservations.
- Introduce advanced search/filter options for restaurants and reservations.
