INSERT INTO restaurant (name, address, phone, opening_time, closing_time)
VALUES ('Le Petit Bistro', '123 Champs-Elysees, Paris', '+33123456789', '11:30:00', '22:00:00');

INSERT INTO restaurant_table (table_number, capacity, restaurant_id)
VALUES 
(1, 4, 1),
(2, 6, 1),
(3, 2, 1),
(4, 8, 1);

INSERT INTO customer (name, email, phone)
VALUES ('John Smith', 'john.smith@example.com', '13800138000');
[file content end]