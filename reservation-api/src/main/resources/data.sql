INSERT INTO restaurants (name, address, phone_number, email, opening_time, closing_time) 
VALUES ('La Maison Delicious', '123 Food Street, Paris', '+33 1 23 45 67 89', 'contact@lamaison.com', '10:00:00', '22:00:00');

INSERT INTO dining_tables (table_number, capacity, restaurant_id) VALUES ('T1', 2, 1);
INSERT INTO dining_tables (table_number, capacity, restaurant_id) VALUES ('T2', 4, 1);
INSERT INTO dining_tables (table_number, capacity, restaurant_id) VALUES ('T3', 6, 1);

INSERT INTO customers (first_name, last_name, email, phone_number) 
VALUES ('Mark', 'Student', 'mark@student.com', '123456789');