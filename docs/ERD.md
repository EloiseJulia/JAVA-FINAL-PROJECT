# Restaurant Reservation System - Entity Relationship Diagram

## Entities

### 1. Restaurant
- **id** (PK): Long
- **name**: String (not null)
- **address**: String (not null)
- **city**: String (not null)
- **phone**: String (not null)
- **email**: String
- **opening_time**: LocalTime (not null)
- **closing_time**: LocalTime (not null)
- **price_range**: Integer (0-5)
- **description**: String
- **created_at**: LocalDateTime
- **updated_at**: LocalDateTime

### 2. DiningTable
- **id** (PK): Long
- **table_number**: Integer (not null)
- **capacity**: Integer (not null)
- **location**: String
- **restaurant_id** (FK): Long (not null)
- **created_at**: LocalDateTime

### 3. User
- **id** (PK): Long
- **username**: String (not null, unique)
- **password**: String (not null)
- **full_name**: String (not null)
- **email**: String (not null, unique)
- **phone**: String (not null)
- **role**: String (not null)
- **created_at**: LocalDateTime

### 4. Reservation
- **id** (PK): Long
- **reservation_date**: LocalDate (not null)
- **start_time**: LocalTime (not null)
- **end_time**: LocalTime (not null)
- **number_of_guests**: Integer (not null)
- **special_requests**: String
- **status**: ReservationStatus (not null)
- **customer_id** (FK): Long (not null)
- **table_id** (FK): Long (not null)
- **created_at**: LocalDateTime
- **updated_at**: LocalDateTime

### 5. ReservationStatus
- **PENDING**
- **CONFIRMED**
- **CANCELLED**
- **COMPLETED**

## Relationships

1. **Restaurant (1) → DiningTable (N)**
   - One restaurant has many dining tables
   - Dining table belongs to one restaurant
   - FK: `dining_table.restaurant_id` → `restaurant.id`
   - Cascade: ALL, orphanRemoval: true

2. **User (1) → Reservation (N)**
   - One user can have many reservations
   - Reservation belongs to one user
   - FK: `reservation.user_id` → `user.id`
   - Cascade: ALL

3. **DiningTable (1) → Reservation (N)**
   - One dining table can have many reservations (over time)
   - Reservation is for one specific table
   - FK: `reservation.table_id` → `dining_table.id`
   - Cascade: ALL

## Relationships Diagram

```text
┌─────────────┐       ┌──────────────┐       ┌──────────────┐
│   User      │       │  Reservation │       │ DiningTable  │
├─────────────┤       ├──────────────┤       ├──────────────┤
│ id          │◄──────┤ user_id      │       │ id           │
│ username    │       │ table_id     │──────►│ restaurant_id│
│ password    │       │ status       │       │ table_number │
│ full_name   │       │ date         │       │ capacity     │
│ email       │       │ time         │       │ location     │
│ phone       │       │ guests       │       └──────────────┘
│ role        │       │ requests     │              │
│ created_at  │       │ created_at   │              │
└─────────────┘       │ updated_at   │              │
                      └──────────────┘              │
                              ▲                     │
                              │                     │
                              │                     ▼
                      ┌──────────────┐       ┌──────────────┐
                      │  Restaurant  │       │    JWT       │
                      ├──────────────┤       ├──────────────┤
                      │ id           │       │ token        │
                      │ name         │       │ expiration   │
                      │ address      │       │ secret       │
                      │ city         │       └──────────────┘
                      │ phone        │
                      │ email        │
                      │ opening_time │
                      │ closing_time │
                      │ price_range  │
                      │ description  │
                      │ created_at   │
                      │ updated_at   │
                      └──────────────┘
```
