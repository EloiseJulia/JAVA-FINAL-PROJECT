# Restaurant Reservation System

A full-stack restaurant reservation system with JWT authentication and role-based access control.

## Project Status

### ✅ Phase 1: Foundation Enhancement
- ✅ Clean architecture (Controller/Service/Repository layers)
- ✅ Comprehensive input validation with Bean Validation annotations
- ✅ Custom exceptions with proper HTTP status codes
- ✅ Multi-restaurant support
- ✅ Reservation status workflow (PENDING → CONFIRMED → COMPLETED, with CANCELLED/NO_SHOW)
- ✅ Unit tests for critical business logic

### ✅ Phase 2: Production Database
- ✅ PostgreSQL configured and running
- ✅ All tables created via Flyway migrations (V1-V4)
- ✅ Hibernate set to validate mode only
- ✅ Indexes added for performance (table_id, date, status, customer_id)

### ✅ Phase 3: Security & Authentication
- ✅ JWT authentication implemented
- ✅ User registration and login endpoints
- ✅ Role-based access control (RBAC) with @PreAuthorize
- ✅ Passwords hashed with BCrypt
- ✅ Protected endpoints require valid JWT
- ✅ CORS configured for frontend

### ✅ Phase 4: Frontend Application
- ✅ Vue 3 + Vite project setup
- ✅ Professional directory structure (api/, components/, composables/, router/, stores/, views/, layouts/)
- ✅ Home page with restaurant listing
- ✅ Reservation creation flow
- ✅ My Reservations page with cancel functionality
- ✅ Login/Register pages
- ✅ API integration with Axios
- ✅ Loading states and error handling

---

## Project Structure

### Backend (`reservation-api/`)

```
reservation-api/src/main/java/com/restaurant/reservation_api/
├── config/
│   ├── AdminInitializer.java      ← Initializes default admin user on startup
│   └── SecurityConfig.java        ← Spring Security configuration (JWT, CORS, RBAC)
│
├── controller/                     ← REST API endpoints
│   ├── AuthController.java        ← /api/auth/* (register, login, refresh)
│   ├── RestaurantController.java  ← /api/restaurants/* (public GET endpoints)
│   ├── ReservationController.java ← /api/reservations/* (CRUD + status changes)
│   └── CustomerController.java    ← /api/customers/* (view customer info/history)
│
├── service/                        ← Business logic layer
│   ├── AuthService.java           ← User registration, login, JWT generation
│   ├── RestaurantService.java     ← Restaurant operations, availability checking
│   ├── ReservationService.java    ← Reservation CRUD, conflict checking, status transitions
│   └── CustomerService.java       ← Customer management
│
├── repository/                     ← Data access layer (Spring Data JPA)
│   ├── RestaurantRepository.java
│   ├── ReservationRepository.java ← Custom queries for conflict checking
│   ├── CustomerRepository.java
│   ├── UserAccountRepository.java
│   └── RoleRepository.java
│
├── model/                          ← JPA entities
│   ├── Restaurant.java            ← Restaurant entity
│   ├── RestaurantTable.java       ← Table entity
│   ├── Customer.java              ← Customer entity (linked to UserAccount)
│   ├── Reservation.java           ← Reservation entity with status enum
│   ├── UserAccount.java           ← User authentication entity
│   ├── Role.java                  ← Role entity
│   └── ReservationStatus.java     ← Enum: PENDING, CONFIRMED, CANCELLED, COMPLETED, NO_SHOW
│
├── dto/
│   ├── request/                   ← Input DTOs with validation
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── CreateReservationRequest.java
│   │   └── ...
│   └── response/                  ← Output DTOs
│       ├── AuthResponse.java
│       ├── RestaurantResponse.java
│       ├── ReservationResponse.java
│       └── ...
│
├── security/                       ← JWT and security components
│   ├── JwtService.java            ← JWT generation and validation
│   ├── JwtAuthenticationFilter.java ← Filters requests to extract/validate JWT
│   ├── UserAccountDetailsService.java ← Loads user details for authentication
│   ├── UserPrincipal.java         ← Custom UserDetails implementation
│   ├── SecurityUtils.java         ← Utility for accessing current user
│   ├── RestAuthenticationEntryPoint.java ← Handles 401 errors
│   └── RestAccessDeniedHandler.java ← Handles 403 errors
│
└── exception/                      ← Custom exception handling
    ├── GlobalExceptionHandler.java ← Global exception handler with @ControllerAdvice
    ├── ResourceNotFoundException.java ← 404 errors
    ├── ValidationException.java    ← 400 errors
    ├── ConflictException.java      ← 409 errors (double-booking)
    └── BusinessException.java      ← Base exception class

db/migration/                       ← Flyway migration scripts
├── V1__init_schema.sql            ← Creates restaurants, tables, customers, reservations
├── V2__seed_data.sql              ← Seeds initial restaurant and table data
├── V3__add_auth_tables.sql        ← Creates users, roles, user_roles tables
└── V4__seed_roles.sql             ← Seeds ADMIN and USER roles
```

### Frontend (`frontend/`)

```
frontend/src/
├── api/                            ← API service modules
│   ├── index.js                   ← Axios instance with JWT interceptor
│   ├── auth.js                    ← Authentication API calls
│   ├── restaurant.js              ← Restaurant API calls
│   └── reservation.js             ← Reservation API calls
│
├── components/                     ← Reusable Vue components
│   ├── LoginForm.vue              ← Login/Register form
│   ├── RestaurantList.vue         ← Restaurant table display
│   ├── RestaurantDetail.vue       ← Restaurant details with availability checker
│   ├── ReservationDialog.vue      ← Reservation creation dialog
│   └── ReservationList.vue        ← My reservations list
│
├── composables/                    ← Vue 3 Composition API composables
│   ├── useAuth.js                 ← Authentication logic (login, register, logout)
│   ├── useRestaurant.js           ← Restaurant data fetching and availability checking
│   └── useReservation.js          ← Reservation CRUD operations
│
├── stores/                         ← Pinia state management
│   └── auth.js                    ← Global authentication state store
│
├── views/                          ← Page components
│   ├── Home.vue                   ← Main page (restaurant list, details, reservations)
│   ├── Login.vue                  ← Login/Register page
│   └── Reservations.vue           ← My reservations page
│
├── layouts/                        ← Layout components
│   └── MainLayout.vue             ← Main layout with header and navigation
│
├── router/                         ← Vue Router configuration
│   └── index.js                   ← Route definitions and auth guards
│
├── App.vue                         ← Root component (router outlet)
└── main.js                         ← Application entry point (Vue, Pinia, Router setup)
```

---

## 🚀 How to Run

### Prerequisites
- Java 21
- Maven 3.x
- PostgreSQL 16
- Node.js 18+
- Docker & Docker Compose (推荐使用 Docker 方式启动)

---

## 🐳 Docker Compose 启动（推荐）

使用 Docker Compose 一键启动所有服务（数据库、后端 API、前端）。

### 快速启动

```bash
# 1. 进入项目根目录
cd /home/charles/java-final-project

# 2. 启动所有服务（首次启动会自动构建镜像）
docker compose up -d

# 3. 查看服务状态
docker compose ps
```

### 访问地址

- **前端应用**: http://localhost:5173
- **后端 API**: http://localhost:8080/api
- **数据库**: localhost:5432

### 常用命令

```bash
# 启动服务（后台运行）
docker compose up -d

# 查看服务状态
docker compose ps

# 查看日志
docker compose logs -f              # 所有服务日志
docker compose logs -f api          # 后端 API 日志
docker compose logs -f frontend     # 前端日志
docker compose logs -f db           # 数据库日志

# 停止服务（容器保留，可快速重启）
docker compose stop

# 启动已停止的服务
docker compose start

# 重启服务（停止后立即启动）
docker compose restart

# 停止并删除容器（保留数据卷）
docker compose down

# 重新构建并启动（代码更新后）
docker compose up -d --build
```

### 演示时的启动/停止流程

**开始演示：**
```bash
# 进入项目目录
cd /home/charles/java-final-project

# 启动所有服务
docker compose up -d

# 等待几秒后查看状态（确认所有服务都是 healthy）
docker compose ps
```

**演示结束：**
```bash
# 停止所有服务（保留容器和数据）
docker compose stop

# 或者完全清理（删除容器，但保留数据卷）
docker compose down
```

**下次演示：**
```bash
# 如果之前用的是 stop，直接用 start 更快
docker compose start

# 如果之前用的是 down，需要重新启动
docker compose up -d
```

### 启动前检查

确保以下端口未被占用：
- **5432** (数据库)
- **8080** (API)
- **5173** (前端)

如果端口被占用，需要先停止占用该端口的服务：
- 如果本地有 Spring Boot 后端在运行，按 `Ctrl+C` 停止
- 如果本地有前端开发服务器在运行，按 `Ctrl+C` 停止
- 如果其他 Docker 容器占用端口，使用 `docker stop <container_name>` 停止

### 验证启动成功

```bash
# 查看 API 日志，确认启动成功
docker compose logs api | grep "Started ReservationApiApplication"

# 测试 API 是否正常
curl http://localhost:8080/api/restaurants

# 测试前端是否正常
curl http://localhost:5173
```

---

## 📦 传统方式启动（开发环境）

### Backend Setup

1. **Start PostgreSQL** (using Docker):
   ```bash
   docker run --name pg-dumpling \
     -e POSTGRES_PASSWORD=postgres \
     -e POSTGRES_USER=postgres \
     -e POSTGRES_DB=dumplinghouse \
     -p 5432:5432 -d postgres:16
   ```

2. **Run the backend**:
   ```bash
   cd reservation-api
   mvn spring-boot:run
   ```

   The API will be available at `http://localhost:8080/api`

### Frontend Setup

1. **Install dependencies**:
   ```bash
   cd frontend
   npm install
   ```

2. **Start development server**:
   ```bash
   npm run dev
   ```

   The frontend will be available at `http://localhost:5173`

> 💡 **提示**: 推荐使用上面的 Docker Compose 方式启动，更简单且环境一致。

---

## 🔌 API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token

### Restaurants (Public)
- `GET /api/restaurants` - List all restaurants
- `GET /api/restaurants/{id}` - Get restaurant details
- `GET /api/restaurants/{id}/availability?date=YYYY-MM-DD&time=HH:mm` - Check table availability

### Reservations (Requires Authentication)
- `POST /api/reservations` - Create reservation
- `GET /api/reservations/{id}` - Get reservation details
- `POST /api/reservations/{id}/cancel` - Cancel reservation
- `POST /api/reservations/{id}/confirm` - Confirm reservation (Admin only)
- `POST /api/reservations/{id}/complete` - Mark as completed (Admin only)
- `POST /api/reservations/{id}/no-show` - Mark as no-show (Admin only)

### Customers (Requires Authentication)
- `GET /api/customers/{id}` - Get customer info
- `GET /api/customers/{id}/reservations` - Get customer reservation history

---

## 🔐 Authentication & Authorization

### Default Admin Account
- Email: `admin@dumplinghouse.local`
- Password: `Admin@123`

### User Roles
- **ADMIN**: Full access to all endpoints
- **USER**: Can create/view/cancel own reservations

### JWT Token Usage
After login, include the token in request headers:
```
Authorization: Bearer <access_token>
```

---

## 🧪 Testing

### Backend Tests
```bash
cd reservation-api
mvn test
```

Tests use H2 in-memory database with Flyway migrations.

### API Testing
Use `api-tests.http` for manual API testing (compatible with IntelliJ HTTP Client or VS Code REST Client).

---

## 📝 Configuration

### Backend Configuration
- Production DB: `reservation-api/src/main/resources/application.properties`
- Test DB: `reservation-api/src/test/resources/application.properties`

### Frontend Configuration
- API Base URL: `frontend/src/api/index.js` (default: `http://localhost:8080/api`)

---

## 🏗️ Key Features

- ✅ Multi-restaurant support
- ✅ Table availability checking with conflict prevention
- ✅ Reservation status workflow (PENDING → CONFIRMED → COMPLETED)
- ✅ JWT-based authentication
- ✅ Role-based access control (RBAC)
- ✅ Password hashing with BCrypt
- ✅ Database migrations with Flyway
- ✅ Clean architecture with layered design
- ✅ Comprehensive error handling
- ✅ Modern Vue 3 frontend with component-based architecture

---

## Author

- **Name:** Charles
- **Student ID:** 2023900902
- **Course:** Java Programming
