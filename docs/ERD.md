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

### 3. Customer
- **id** (PK): Long
- **full_name**: String (not null)
- **email**: String (not null, unique)
- **phone**: String (not null)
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

## Relationships

1. **Restaurant (1) → DiningTable (N)**
   - One restaurant has many dining tables
   - Dining table belongs to one restaurant
   - Cascade: ALL, orphanRemoval: true

2. **Customer (1) → Reservation (N)**
   - One customer can have many reservations
   - Reservation belongs to one customer
   - Cascade: ALL

3. **DiningTable (1) → Reservation (N)**
   - One dining table can have many reservations (over time)
   - Reservation is for one specific table
   - Cascade: ALL

## Status Flow

```text
PENDING → CONFIRMED → COMPLETED
↓
CANCELLED
```

## Constraints

1. No double-booking: Same table cannot have overlapping reservations
2. Capacity: Number of guests ≤ table capacity
3. Time: Reservation must be within restaurant opening hours
4. Date: Cannot reserve in the past
5. Status: Valid transitions only