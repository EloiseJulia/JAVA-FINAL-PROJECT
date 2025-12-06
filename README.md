# Restaurant Reservation API

## Author

- Name: Rick
- Student ID: 2023901697

## Project Description

A simple RESTful service for managing restaurants, tables, customers and reservations. It provides endpoints to:

- List restaurants and view restaurant details (including tables)
- Check table availability for a given time
- Create customers, reservations and restaurants
- Cancel reservations and list a customer's reservations

The project is implemented with Spring Boot, JPA/Hibernate and uses Jakarta Bean Validation for request validation.

## How to Run
1. Open a terminal and navigate to the project folder:
2. Build (optional, recommended before running):
3. Start the application:
	 ```powershell
	    mvn spring-boot:run
	 ```
4. API will be available at: `http://localhost:8080` (You can click the button and see response at the bottom of the page)

## API Endpoints

| Method | Endpoint                                      | Description |
| ------ | --------------------------------------------- | ----------- |
| GET    | `/api/restaurants`                            | List all restaurants 
| GET    | `/api/restaurants/{id}`                       | Get restaurant by ID
| GET    | `/api/restaurants/{id}/availability?start=...`| Check available tables
| POST   | `/api/restaurants`                            | Create a restaurant
| POST   | `/api/customers`                              | Create a customer
| GET    | `/api/customers/{id}/reservations`            | List reservations for a customer
| POST   | `/api/reservations`                           | Create a reservation
| POST   | `/api/reservations/{id}/cancel`               | Cancel a reservation

Common error cases :

- Double-booking same table -> `409 Conflict`
- Booking in the past -> `400 Bad Request` 
- Booking outside opening hours -> `400 Bad Request`
- Exceeding table capacity -> `400 Bad Request`


## Design Decisions

1. Why did you structure entities this way:

- Entities Structure:
	- `Restaurant` contains `openTime`, `closeTime` and a list of `TableEntity`.
	- `TableEntity` stores `name` and `capacity` and links to `Restaurant`.
	- `Reservation` stores `startTime`, `guests`, status and references to `Customer` and `TableEntity`.

- I link Table with Restaurant to avoid duplicating information and make it easier to query tables for a given restaurant. And Reservations is linked to both Customer and Table to make it easier to query reservations for a given customer or table.

2. How does availability checking work:

- Availability checking: the controller queries tables for a restaurant and filters out tables that have conflicting reservations in the 2-hour window starting at the requested time.

3. What status flow did you implement:

- Reservation status flow:
	- `NEW`       - new reservation, no action taken.
	- `CONFIRMED` - reservation has been confirmed by restaurant staff.
	- `CANCELLED` - reservation has been cancelled by customer or restaurant staff.
    - `PENDING`   - reservation has been created but not yet confirmed by restaurant staff.

4. What business rules did you implement:

- Reservation business rules:
	- Start time must be in the future.
	- Reservation must fall within restaurant opening hours.
	- Guests must not exceed table capacity.
	- Prevent double-booking of the same table for overlapping times (returns 409 Conflict).

## Challenges & Solutions

1. How to handle reservation business rules:

- I used the `java.time` package to handle time zones and convert all times to UTC before storing in the database.
- I used the `@NotNull` validation annotation to ensure that table and restaurant are not null.
- I used the `@Valid` validation annotation to ensure that the reservation object is valid before creating it.
- I used the `@Future` validation annotation to ensure that start time is in the future.
- I used the `@Min` and `@Max` validation annotations to ensure that guests is between 1 and 10.
- I used the `@ResponseStatus` annotation to return a 409 Conflict error when a double-booking is detected.
- I used the `@Validated` annotation to validate the request object before processing it.

2. How to design dto structure for reservation:

- At first, I have Table dto inside the Reservation dto, but it makes code more complex and can not complile due to cyclic dependency.
- I tried to have `spring.main.allow-circular-references=true` in application.properties, but it did not work.
- Then I have separated the Table dto to a separate file and use it in the Reservation dto.

3. How to handle availability checking

- Check availability for a 2-hour window starting at the requested `start` time.
- Steps:
  1. Load all tables for the restaurant.
  2. Query reservations that overlap [start, start + 2h) and collect occupied table IDs.
  3. Return tables whose IDs are not occupied.

Overlap rule: two intervals overlap when A_start < B_end and B_start < A_end.

4. How to solve `http://localhost:8080` with error:

- At first, I have api response but the web page does not show.
- I try to add dependency, but still does not work.
- So I ask AI for help and it give me an index.html file to fix the problem, which is for the web page GUI.
- I add the index.html file to program and compiled again, then it works.



