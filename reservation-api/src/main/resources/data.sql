-- src/main/resources/data.sql
INSERT INTO restaurants (name, address, phone, opening_time, closing_time)
VALUES (
        'nice restaurant',
        'over there',
        '010-12345678',
        '10:00',
        '22:00'
    ),
    (
        'romantic place',
        'over here',
        '021-87654321',
        '11:00',
        '23:00'
    );
INSERT INTO restaurant_tables (table_number, capacity, restaurant_id)
VALUES (1, 4, 1),
    (2, 6, 1),
    (3, 2, 1),
    (4, 8, 1),
    (1, 2, 2),
    (2, 4, 2),
    (3, 6, 2),
    (4, 10, 2);

INSERT INTO customers (name, phone, email, created_at) VALUES 
('Zhang San', '13800138001', 'zhangsan@example.com', CURRENT_TIMESTAMP),
('Li Si', '13800138002', 'lisi@example.com', CURRENT_TIMESTAMP),
('Waaaaa', '13800138003', 'wangwu@example.com', CURRENT_TIMESTAMP);