# Restaurant Reservation API

## :bowtie:  Author
- **Name:** Katie
- **Student ID:** 2023905318

##  :heart: Project Description

This project is a RESTful API service built with Spring Boot 3 for managing restaurant reservations. It addresses the core challenges of a booking system, including managing restaurant layout (tables and capacity), handling customer data, and most importantly, processing reservation requests with strict validation to prevent double-booking and ensure capacity constraints are met.

The application uses an in-memory H2 database for development simplicity and follows standard Clean Architecture principles with a layered structure (Controller, Service, Repository, Model/Entity).

## :runner:  How to Run

###  :clap: Prerequisites
- Java 21
- Maven 3.5.9

###  :point_up: Steps
1. **Clone the repository**
```bash
git clone git@gitee.com:professor_baptiste/java-final-project.git
```
2. **Navigate into the repository folder** 
```bash
cd java-final-project
```
3. **redact** edit code
4. **Build the project** 
```bash
   mvn clean install
```
5. **Run the application**
```bash
mvn spring-boot:run
```
6. ***The API will be accessible ***
http://localhost:8080

#### :dancer:  H2 console:
* URL: http://localhost:8080/h2-console
* JDBC URL: jdbc:h2:mem:restaurantdb
* User Name: sa
* Password: (empty)

####  :dolphin: test data
```sql
INSERT INTO RESTAURANTS (id, name, address, open_time, close_time) 
VALUES (1, 'Chinese barbecue', ' one Times Square', '10:00:00', '22:00:00');

INSERT INTO RESTAURANT_TABLES (capacity, table_number, restaurant_id) 
VALUES (4, 'T1', 1);
INSERT INTO RESTAURANT_TABLES (capacity, table_number, restaurant_id) 
VALUES (2, 'T2', 1);

INSERT INTO CUSTOMERS (id, name) 
VALUES (1, ' Zander ');
```
SELECT * FROM RESTAURANTS;
|ID | ADDRESS | CLOSE_TIME | NAME | OPEN_TIME |
| :--- | :--- | :--- | :--- | :--- |
| 1 | one Times Square | 22:00:00 | Chinese barbecue |	10:00:00 |

SELECT * FROM CUSTOMERS;
|ID | NAME |
| :--- | :--- |
| 1	| Zander|

SELECT * FROM RESTAURANT_TABLES;
|ID | CAPACITY |	TABLE_NUMBER |	RESTAURANT_ID |
| :--- | :--- | :--- | :--- |
|1 | 4 | T1	| 1|
|2 | 2 | T2	| 1



##  :gift_heart: API Endpoints

Below are the primary endpoints implemented in this API.

### Restaurants

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| GET | `/api/restaurants` | Retrieve a list of all available restaurants and their details (including opening hours). |

### Reservations

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| POST | `/api/reservations` | Create a new reservation. |

**Example Reservation Request Body (POST):**
{
  "customerId": 1,
  "restaurantId": 1,
  "date": "2025-12-31",
  "time": "18:30",
  "partySize": 4
}

## :dancers:  Design Decisions

### 1. Entity Structure & Relationships

The domain model is structured around four key JPA entities:

* **Restaurant & TableEntity:** A bi-directional `@OneToMany` relationship. A restaurant "owns" multiple tables. `CascadeType.ALL` is used so saving a restaurant automatically saves its tables.
* **Reservation:** This is the central entity linking everything together. It has `@ManyToOne` relationships with both `Customer` and `TableEntity`, indicating which customer booked which specific table.

### 2. Availability Checking Logic

Preventing double-bookings is the most critical business rule.

* **Assumption:** To simplify the logic, a fixed dining duration of **2 hours** is assumed for all reservations.
* **Implementation:** The check happens in the `ReservationService`.
    1.  First, it filters tables that belong to the restaurant and have enough capacity (`table.capacity >= partySize`).
    2.  Then, it iterates through these candidate tables. For each table, a **custom JPQL query** located in `ReservationRepository` is executed.
* **The Conflict Query:** The query checks if there is any existing reservation for that specific table on the same date, whose time window (start time to start time + 2 hours) overlaps with the requested reservation's 2-hour window.
* If a table with no conflicts is found, the reservation is created; otherwise, a `ConflictException` (HTTP 409) is thrown.

### 3. DTO Pattern

Data Transfer Objects (DTOs) are used for both incoming requests and outgoing responses. This separates the internal database entities from the external API interface, enhancing security and allowing for validation annotations on request data.

---

## :heavy_exclamation_mark:  Challenges & Solutions

### Challenge 1: Implementing precise time-overlap detection.

* **Problem:** Determining if two time intervals overlap in SQL/JPQL can be tricky and error-prone.
* **Solution:** I defined a clear business rule (2-hour slots) and implemented a robust custom JPQL query using comparisons on start and end times to detect any intersection between the requested slot and existing slots.

### Challenge 2: Managing bidirectional JPA relationships.

* **Problem:** When creating dummy data, simply adding a table to a restaurant's list wasn't enough to establish the foreign key relationship in the database.
* **Solution:** I implemented a helper method `addTable` within the `Restaurant` entity. This method sets both sides of the relationship to ensure Hibernate persists the relationship correctly.