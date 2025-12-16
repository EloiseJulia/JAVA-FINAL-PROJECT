-- V5: Add two more restaurants with tables

-- Insert Dragon Noodle House
INSERT INTO restaurants (name, address, phone_number, open_time, close_time)
VALUES ('Dragon Noodle House', '456 Food Avenue, Beijing', '+861012345678', '11:00:00', '21:30:00');

-- Insert tables for Dragon Noodle House
INSERT INTO restaurant_tables (table_number, capacity, restaurant_id)
SELECT 1, 6, id FROM restaurants WHERE name = 'Dragon Noodle House'
UNION ALL
SELECT 2, 4, id FROM restaurants WHERE name = 'Dragon Noodle House'
UNION ALL
SELECT 3, 2, id FROM restaurants WHERE name = 'Dragon Noodle House'
ON CONFLICT (restaurant_id, table_number) DO NOTHING;

-- Insert Golden Dumpling Restaurant
INSERT INTO restaurants (name, address, phone_number, open_time, close_time)
VALUES ('Golden Dumpling Restaurant', '789 Market Square, Xi''an', '+861023456789', '10:30:00', '22:00:00');

-- Insert tables for Golden Dumpling Restaurant
INSERT INTO restaurant_tables (table_number, capacity, restaurant_id)
SELECT 1, 8, id FROM restaurants WHERE name = 'Golden Dumpling Restaurant'
UNION ALL
SELECT 2, 4, id FROM restaurants WHERE name = 'Golden Dumpling Restaurant'
UNION ALL
SELECT 3, 4, id FROM restaurants WHERE name = 'Golden Dumpling Restaurant'
UNION ALL
SELECT 4, 2, id FROM restaurants WHERE name = 'Golden Dumpling Restaurant'
ON CONFLICT (restaurant_id, table_number) DO NOTHING;

