-- src/main/resources/data.sql
-- Restaurant Reservation System - Sample Data

-- Clear existing data (if any)
DELETE FROM reservation_tables;
DELETE FROM reservations;
DELETE FROM restaurant_opening_hours;
DELETE FROM restaurant_tables;
DELETE FROM customers;
DELETE FROM restaurants;

-- Insert restaurant data
INSERT INTO restaurants (id, name, address, phone_number, description, created_at, updated_at) VALUES
(1, 'Le Petit Bistro', '123 Main Street, Paris', '+33123456789', 'A cozy French bistro offering authentic Parisian cuisine', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Tokyo Sushi', '456 Sakura Avenue, Tokyo', '+81312345678', 'Fresh sushi and traditional Japanese dishes', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Mediterranean Grill', '789 Ocean Drive, Barcelona', '+34123456789', 'Mediterranean flavors with a modern twist', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert table data
INSERT INTO restaurant_tables (id, table_number, capacity, restaurant_id, created_at, updated_at) VALUES
(1, 'A1', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'A2', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'B1', 6, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'B2', 8, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'S1', 2, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'S2', 4, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'S3', 6, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'M1', 4, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 'M2', 6, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'M3', 10, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert opening hours data
INSERT INTO restaurant_opening_hours (id, day_of_week, open_time, close_time, is_holiday, holiday_name, restaurant_id, created_at, updated_at) VALUES
-- Le Petit Bistro
(1, 'MONDAY', '11:00:00', '22:00:00', false, NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'TUESDAY', '11:00:00', '22:00:00', false, NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'WEDNESDAY', '11:00:00', '22:00:00', false, NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'THURSDAY', '11:00:00', '23:00:00', false, NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'FRIDAY', '11:00:00', '23:00:00', false, NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'SATURDAY', '10:00:00', '23:00:00', false, NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'SUNDAY', '10:00:00', '21:00:00', false, NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
-- Tokyo Sushi
(8, 'MONDAY', '12:00:00', '22:00:00', false, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 'TUESDAY', '12:00:00', '22:00:00', false, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'WEDNESDAY', '12:00:00', '22:00:00', false, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(11, 'THURSDAY', '12:00:00', '22:00:00', false, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(12, 'FRIDAY', '12:00:00', '23:00:00', false, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(13, 'SATURDAY', '12:00:00', '23:00:00', false, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(14, 'SUNDAY', '12:00:00', '21:00:00', false, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
-- Mediterranean Grill
(15, 'MONDAY', '12:00:00', '22:00:00', false, NULL, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(16, 'TUESDAY', '12:00:00', '22:00:00', false, NULL, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(17, 'WEDNESDAY', '12:00:00', '22:00:00', false, NULL, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(18, 'THURSDAY', '12:00:00', '23:00:00', false, NULL, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(19, 'FRIDAY', '12:00:00', '23:00:00', false, NULL, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(20, 'SATURDAY', '12:00:00', '23:00:00', false, NULL, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(21, 'SUNDAY', '12:00:00', '22:00:00', false, NULL, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert customer data
INSERT INTO customers (id, name, email, phone_number, created_at, updated_at) VALUES
(1, 'John Smith', 'john.smith@example.com', '+14155552671', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Maria Garcia', 'maria.garcia@example.com', '+34600123456', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Takashi Yamada', 'takashi.yamada@example.com', '+819012345678', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Emma Wilson', 'emma.wilson@example.com', '+442012345678', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Chen Wei', 'chen.wei@example.com', '+861012345678', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);