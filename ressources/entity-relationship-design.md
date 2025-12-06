# Restaurant Reservation Entities & Relationships

> Goal: First-commit deliverable that formalizes the entities and JPA mappings hinted in `ressources/hints.md`, so the upcoming Spring Boot implementation has an agreed data model.

## Relationship Overview

```
Restaurant (1) ──< DiningTable (many) ──< Reservation (many) >── (many) Customer
                           │                               ▲
                           └──────────── (same Reservation) ┘
```

- `Restaurant` owns basic profile data and exposes a `@OneToMany(mappedBy = "restaurant")` toward its tables.
- `DiningTable` (domain name "Table") belongs to exactly one restaurant via `@ManyToOne` with a non-nullable `restaurant_id` foreign key.
- `Customer` has zero or more reservations (`@OneToMany(mappedBy = "customer")`). Email is globally unique.
- `Reservation` belongs to one table *and* one customer through two separate `@ManyToOne` relations (`table_id`, `customer_id`).
- `ReservationStatus` enum captures workflow: `PENDING → CONFIRMED → COMPLETED`, with `CANCELLED` allowed from `PENDING`/`CONFIRMED`.

## Entity Details & Suggested JPA Mappings

### Restaurant

| Field        | Type           | Constraints / Notes                                  |
|--------------|----------------|------------------------------------------------------|
| `id`         | `Long`         | `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `name`       | `String`       | `@Column(nullable=false)`                            |
| `address`    | `String`       | `@Column(nullable=false)`                            |
| `phone`      | `String`       | Optional but recommend `@Pattern` validation         |
| `openTime`   | `LocalTime`    | Opening hour (24h)                                   |
| `closeTime`  | `LocalTime`    | Closing hour                                         |
| `tables`     | `List<DiningTable>` | `@OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)` |

```java
@Entity
@Table(name = "restaurants")
public class Restaurant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    private String phone;

    @Column(nullable = false)
    private LocalTime openTime;

    @Column(nullable = false)
    private LocalTime closeTime;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DiningTable> tables = new ArrayList<>();
}
```

### DiningTable (Table)

> The class is named `DiningTable` to prevent confusion with the `@Table` annotation; expose it externally as “Table”.

| Field         | Type        | Constraints / Notes                                                     |
|---------------|-------------|---------------------------------------------------------------------------|
| `id`          | `Long`      | Primary key                                                              |
| `tableNumber` | `String`    | Unique per restaurant → `@Column(nullable=false)` + unique constraint    |
| `capacity`    | `int`       | `@Min(1)`                                                                |
| `restaurant`  | `Restaurant`| `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name="restaurant_id", nullable=false)` |
| `reservations`| `List<Reservation>` | Optional bidirectional helper `@OneToMany(mappedBy = "table")`                 |

```java
@Entity
@Table(name = "tables", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"restaurant_id", "table_number"})
})
public class DiningTable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_number", nullable = false)
    private String tableNumber;

    @Column(nullable = false)
    private int capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
}
```

### Customer

| Field        | Type     | Constraints / Notes                                    |
|--------------|----------|--------------------------------------------------------|
| `id`         | `Long`   | PK                                                     |
| `email`      | `String` | `@Email`, `@Column(nullable=false, unique=true)`       |
| `name`       | `String` | `@NotBlank`                                            |
| `phone`      | `String` | Optional, `@Pattern` if format enforced               |
| `reservations` | `List<Reservation>` | `@OneToMany(mappedBy = "customer")` for quick history lookups |

```java
@Entity
@Table(name = "customers")
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String name;

    private String phone;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Reservation> reservations = new ArrayList<>();
}
```

### Reservation + Status Enum

| Field        | Type              | Constraints / Notes                                                                 |
|--------------|-------------------|-------------------------------------------------------------------------------------|
| `id`         | `Long`            | PK                                                                                  |
| `reservationTime` | `LocalDateTime` | Represents slot start; treat duration as constant (2h)                              |
| `numGuests`  | `int`             | `@Min(1)` + validated `<=' table.capacity`                                         |
| `status`     | `ReservationStatus` | `@Enumerated(EnumType.STRING)`                                                     |
| `table`      | `DiningTable`     | `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name="table_id", nullable=false)` |
| `customer`   | `Customer`        | `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name="customer_id", nullable=false)` |
| `createdAt`  | `LocalDateTime`   | Auditing helper (`@PrePersist`)                                                     |

```java
@Entity
@Table(name = "reservations",
       indexes = {
           @Index(name = "idx_res_table_time", columnList = "table_id,reservation_time"),
           @Index(name = "idx_res_customer", columnList = "customer_id")
       })
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reservation_time", nullable = false)
    private LocalDateTime reservationTime;

    @Column(nullable = false)
    private int numGuests;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private DiningTable table;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
}

public enum ReservationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    COMPLETED
}
```

## Availability & Conflict Strategy

- **Fixed duration:** Treat each reservation as occupying a 2-hour block after `reservationTime`.
- **Conflict condition:** A new reservation conflicts when `(same table)` **AND** `(existing.status != CANCELLED)` **AND** `(requested start < existing end)` **AND** `(requested end > existing start)`.
- **Checking availability:** Repository method example:

```java
@Query("""
SELECT r FROM Reservation r
WHERE r.table.id = :tableId
  AND r.status <> com.restaurant.model.ReservationStatus.CANCELLED
  AND r.reservationTime < :requestedEnd
  AND (:requestedStart) < r.reservationTime + :slotDuration
""")
List<Reservation> findConflicts(@Param("tableId") Long tableId,
                                @Param("requestedStart") LocalDateTime start,
                                @Param("requestedEnd") LocalDateTime end,
                                @Param("slotDuration") Duration slotDuration);
```

- Enforce capacity, opening-hour windows, and "no past bookings" inside `ReservationService` before saving.

## Persistence & Cascade Guidelines

- Cascade `Restaurant → DiningTable` so a restaurant manages its table lifecycle; avoid cascading from tables to reservations to prevent accidental deletions.
- Reservations should not cascade delete customers or tables; rely on explicit service-layer operations to cancel/expire bookings.
- Prefer `FetchType.LAZY` everywhere to keep API responses controlled through DTOs.

This blueprint fulfills the first-commit design milestone: every entity, field, and relationship is documented, resolved, and ready for implementation.
