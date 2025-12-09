-- Restaurants
INSERT INTO restaurants (name, address, opening_time, closing_time) VALUES
('Bistro Paris', '123 Main St, Paris', '17:00:00', '23:00:00'),
('Sushi Tokyo', '456 Sakura Ave, Tokyo', '11:30:00', '22:00:00');

-- Tables
INSERT INTO tables (restaurant_id, table_number, capacity) VALUES
(1, 'T1', 2),
(1, 'T2', 4),
(2, 'S1', 4),
(2, 'S2', 6);

-- Customers
INSERT INTO customers (full_name, email, phone_number) VALUES
('Alice Smith', 'alice@example.com', '+1234567890'),
('Bob Tanaka', 'bob@example.com', '+0987654321');