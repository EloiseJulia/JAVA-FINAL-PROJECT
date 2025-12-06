-- Initialize French Restaurants with Tables
-- This script runs automatically when the application starts

-- Insert French Restaurants
INSERT INTO restaurants (name, address, phone, opening_time, closing_time) VALUES
('Le Bistrot Parisien', '123 Rue de la Paix, Paris', '33123456789', '11:00:00', '23:00:00'),
('La Brasserie du Coin', '45 Avenue des Champs-Élysées, Paris', '33987654321', '12:00:00', '22:30:00'),
('Chez Marie', '78 Boulevard Saint-Germain, Paris', '33555123456', '10:30:00', '22:00:00'),
('Le Jardin Secret', '12 Place de la République, Lyon', '33412345678', '11:30:00', '23:30:00'),
('La Table d''Or', '56 Rue de Rivoli, Paris', '33198765432', '12:00:00', '23:00:00');

-- Insert Tables for Le Bistrot Parisien (restaurant_id = 1)
INSERT INTO restaurant_tables (table_number, capacity, table_type, restaurant_id) VALUES
('R1-T-01', 2, 'SMALL_TABLE', 1),
('R1-T-02', 2, 'SMALL_TABLE', 1),
('R1-T-03', 4, 'STANDARD_TABLE', 1),
('R1-T-04', 4, 'STANDARD_TABLE', 1),
('R1-T-05', 4, 'STANDARD_TABLE', 1),
('R1-T-06', 6, 'LARGE_ROUND', 1),
('R1-T-07', 8, 'LARGE_ROUND', 1),
('R1-T-08', 1, 'BAR_SEAT', 1),
('R1-T-09', 1, 'BAR_SEAT', 1);

-- Insert Tables for La Brasserie du Coin (restaurant_id = 2)
INSERT INTO restaurant_tables (table_number, capacity, table_type, restaurant_id) VALUES
('R2-T-01', 2, 'SMALL_TABLE', 2),
('R2-T-02', 4, 'STANDARD_TABLE', 2),
('R2-T-03', 4, 'STANDARD_TABLE', 2),
('R2-T-04', 6, 'LARGE_ROUND', 2),
('R2-T-05', 8, 'LARGE_ROUND', 2),
('R2-T-06', 10, 'PRIVATE_ROOM', 2);

-- Insert Tables for Chez Marie (restaurant_id = 3)
INSERT INTO restaurant_tables (table_number, capacity, table_type, restaurant_id) VALUES
('R3-T-01', 2, 'SMALL_TABLE', 3),
('R3-T-02', 2, 'SMALL_TABLE', 3),
('R3-T-03', 4, 'STANDARD_TABLE', 3),
('R3-T-04', 4, 'STANDARD_TABLE', 3),
('R3-T-05', 6, 'LARGE_ROUND', 3);

-- Insert Tables for Le Jardin Secret (restaurant_id = 4)
INSERT INTO restaurant_tables (table_number, capacity, table_type, restaurant_id) VALUES
('R4-T-01', 4, 'STANDARD_TABLE', 4),
('R4-T-02', 4, 'STANDARD_TABLE', 4),
('R4-T-03', 6, 'LARGE_ROUND', 4),
('R4-T-04', 8, 'LARGE_ROUND', 4),
('R4-T-05', 12, 'PRIVATE_ROOM', 4);

-- Insert Tables for La Table d'Or (restaurant_id = 5)
INSERT INTO restaurant_tables (table_number, capacity, table_type, restaurant_id) VALUES
('R5-T-01', 2, 'SMALL_TABLE', 5),
('R5-T-02', 4, 'STANDARD_TABLE', 5),
('R5-T-03', 4, 'STANDARD_TABLE', 5),
('R5-T-04', 6, 'LARGE_ROUND', 5),
('R5-T-05', 8, 'LARGE_ROUND', 5),
('R5-T-06', 10, 'PRIVATE_ROOM', 5);

