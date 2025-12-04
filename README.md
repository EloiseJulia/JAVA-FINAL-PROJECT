# Restaurant Reservation API

## 👤 Author
- **Name:** Joker 
- **Student ID:** 2023905496

---

## ⚠️ IMPORTANT FOR GRADING (PLEASE READ)

### 🔐 Security & Bonus Features
- Full JWT authentication; stateless `Bearer` tokens.
- Public GET: restaurants, availability, suggestions, reviews.
- Protected writes: restaurants (ADMIN), reservations/reviews/customers/reservation-reads (USER/ADMIN).
- Data initializer seeds accounts and sample restaurant for instant testing.

### 🧪 How to Test Quickly
- Recommended: run `api-tests.http` in order (tokens auto-captured; includes happy path + errors + suggestions + auth-fail check).
- If a script does not send Bearer tokens, protected requests will return 401/403 by design; public GETs remain accessible.

### ⚡ Default Credentials / Seeded Data (H2 in-memory)
- Admin: `admin@test.com` / `password`
- User: `user@test.com` / `password` (customer id = 1)
- Restaurant: id = 1, open 09:00–22:00, tables for 4 and 2 seats

---

## 📋 Project Overview
Spring Boot REST API for managing restaurants, tables, customers, reservations, availability, smart time suggestions, and reviews with strict business rules and JWT-based security.

### 🏆 Bonus Features (all implemented)
1. **✅ JWT Authentication & RBAC**: ADMIN creates restaurants; USER/ADMIN book/review; stateless tokens.
2. **✅ Review System**: Only COMPLETED reservations by the same customer; one review per reservation; average rating returned.
3. **✅ Smart Suggestions**: `/suggestions` sorts available slots by closeness to preferred time.
4. **✅ Unit Tests**: Mockito-based service tests for reservations, reviews, and restaurant availability/suggestions.

---

## 🚀 How to Run
1. `cd reservation-api`
2. Start the app: `./mvnw spring-boot:run`
3. Base URL: `http://localhost:8080`
4. H2 console (optional): `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:restaurantdb`)

---

## 🔗 API Endpoints
| Method | Endpoint | Description | Auth |
| --- | --- | --- | --- |
| POST | /api/auth/register | Register user/admin (optional role) | Public |
| POST | /api/auth/login | Login (JWT) | Public |
| GET | /api/restaurants | List restaurants | Public |
| GET | /api/restaurants/{id} | Restaurant details with tables | Public |
| GET | /api/restaurants/{id}/availability?date=YYYY-MM-DD | Available slots for a date | Public |
| GET | /api/restaurants/{id}/suggestions?date=YYYY-MM-DD&guests=N&time=HH:MM:SS | Smart time suggestions | Public |
| POST | /api/restaurants | Create restaurant with tables | ADMIN |
| GET | /api/restaurants/{id}/reviews | List reviews with average rating | Public |
| POST | /api/reviews | Create review (COMPLETED reservation, owner only) | USER/ADMIN |
| POST | /api/customers | Register customer | Public |
| GET | /api/customers/{id} | Get customer info | USER/ADMIN |
| POST | /api/reservations | Create reservation | USER/ADMIN |
| GET | /api/reservations/{id} | Get reservation detail | USER/ADMIN |
| GET | /api/reservations/customer/{customerId} | Reservation history | USER/ADMIN |
| DELETE | /api/reservations/{id} | Cancel reservation | USER/ADMIN |
| PUT | /api/reservations/{id}/status?status=COMPLETED | Update reservation status | USER/ADMIN |

---

## 📐 Design Decisions
- **Layered architecture**: Controller → Service → Repository; DTOs at boundaries, entities not exposed.
- **Business rules**: 2-hour slots (constant), overlap guard, capacity check, opening-hours and past-time validation, controlled status transitions.
- **Validation & errors**: Bean Validation on inputs; `@RestControllerAdvice` maps business errors to 400/404/409 with clear messages.
- **Security**: JWT filter + DAO auth provider; role checks in `SecurityConfig`; public reads limited to restaurant/availability/suggestions/reviews.
- **Data seeding**: Default admin/user/customer/restaurant for immediate manual or scripted testing.

---

## 🧪 Testing
- **api-tests.http**: Full flow (auth, create, update, review), error cases (double-booking, past date, capacity, outside hours, missing field, invalid email), smart suggestions, and auth-fail check.
- **Unit tests**: Mockito-based service tests for reservations, reviews, and restaurant availability/suggestions.

---

## 🗒️ Notes
- Time handling uses `LocalDate` + `LocalTime` for clear business-hour comparisons.
- Table uniqueness enforced at DB level `(restaurant_id, table_number)` to prevent duplicates.
