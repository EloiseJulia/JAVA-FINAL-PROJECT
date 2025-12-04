-- data.sql
INSERT INTO restaurants (name, address, phone_number, open_time, close_time) 
VALUES ('Java Bistro', '123 Code Street', '+1234567890', '10:00:00', '22:00:00');

INSERT INTO restaurant_tables (table_number, capacity, restaurant_id) 
VALUES (1, 4, 1);

INSERT INTO restaurant_tables (table_number, capacity, restaurant_id) 
VALUES (2, 2, 1);