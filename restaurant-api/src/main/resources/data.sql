-- 清空表（H2 可用）
DELETE FROM reservation;
DELETE FROM dining_table;
DELETE FROM restaurant;
DELETE FROM customer;

----------------------------------------------------
-- Insert Restaurants
----------------------------------------------------
INSERT INTO restaurant (id, name, address, phone, opening_time, closing_time)
VALUES 
(1, 'Sunshine BBQ', '123 Orchard Road', '1111-2222', '10:00', '22:00'),
(2, 'Night Owl Café', '88 Clementi Ave', '3333-4444', '18:00', '03:00');  -- 跨午夜

-- 🔧 修复：让下一个自动生成的 Restaurant ID 从 3 开始
ALTER TABLE restaurant ALTER COLUMN id RESTART WITH 3;

----------------------------------------------------
-- Insert Dining Tables
----------------------------------------------------
INSERT INTO dining_table (id, table_number, capacity, restaurant_id)
VALUES
(1, 1, 2, 1),
(2, 2, 4, 1),
(3, 3, 6, 1),
(4, 1, 2, 2),
(5, 2, 4, 2);

-- 🔧 修复：让下一个自动生成的 Table ID 从 6 开始 (因为您已经用了 1-5)
ALTER TABLE dining_table ALTER COLUMN id RESTART WITH 6;

----------------------------------------------------
-- Insert Customers
----------------------------------------------------
INSERT INTO customer (id, name, email, phone)
VALUES
(1, 'Alice', 'alice@example.com', '9123-4567'),
(2, 'Bob', 'bob@example.com', '9234-5678');

-- 🔧 修复：让下一个自动生成的 Customer ID 从 3 开始
ALTER TABLE customer ALTER COLUMN id RESTART WITH 3;

----------------------------------------------------
-- Insert Reservations (optional)
----------------------------------------------------
INSERT INTO reservation (id, customer_id, table_id, reservation_time, number_of_guests, status)
VALUES
(1, 1, 1, '2025-12-10T18:30:00', 2, 'CONFIRMED'),
(2, 2, 2, '2025-12-11T20:00:00', 4, 'PENDING');

-- 🔧 修复：让下一个自动生成的 Reservation ID 从 3 开始
ALTER TABLE reservation ALTER COLUMN id RESTART WITH 3;