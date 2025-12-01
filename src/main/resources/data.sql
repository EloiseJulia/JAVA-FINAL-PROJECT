-- 插入示例餐厅数据
INSERT INTO restaurants (id, name, address, phone, opening_time, closing_time) VALUES
(1, 'French Bistro', '123 Paris Street, Shanghai', '021-12345678', '11:00', '22:00'),
(2, 'Italian Trattoria', '456 Rome Avenue, Shanghai', '021-87654321', '11:30', '21:30'),
(3, 'Chinese Garden', '789 Beijing Road, Shanghai', '021-11223344', '10:00', '23:00');

-- 插入示例餐桌数据
INSERT INTO tables (id, table_number, capacity, restaurant_id) VALUES
(1, 'A1', 2, 1),
(2, 'A2', 4, 1),
(3, 'A3', 6, 1),
(4, 'B1', 2, 2),
(5, 'B2', 4, 2),
(6, 'B3', 8, 2),
(7, 'C1', 4, 3),
(8, 'C2', 6, 3),
(9, 'C3', 10, 3);

-- 插入示例顾客数据
INSERT INTO customers (id, name, email, phone) VALUES
(1, '张三', 'zhangsan@email.com', '13800138001'),
(2, '李四', 'lisi@email.com', '13800138002'),
(3, '王五', 'wangwu@email.com', '13800138003');