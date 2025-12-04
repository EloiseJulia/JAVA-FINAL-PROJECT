-- 使用TRUNCATE而不是DELETE，更高效且重置自增ID
TRUNCATE TABLE reservation RESTART IDENTITY;
TRUNCATE TABLE restaurant_table RESTART IDENTITY;
TRUNCATE TABLE restaurant RESTART IDENTITY;
TRUNCATE TABLE customer RESTART IDENTITY;

-- 插入餐厅
INSERT INTO restaurant (name, address, phone, opening_time, closing_time)
VALUES ('Le Petit Bistro', '123 Champs-Elysees, Paris', '+33123456789', '11:30:00', '22:00:00');

-- 插入桌子
INSERT INTO restaurant_table (table_number, capacity, restaurant_id)
VALUES 
(1, 4, 1),
(2, 6, 1),
(3, 2, 1),
(4, 8, 1);

-- 插入初始客户（使用与测试完全不同的邮箱，确保不会冲突）
INSERT INTO customer (name, email, phone)
VALUES ('Initial Test Customer', 'initial.test.customer@example.com', '10000000000');