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



DELETE FROM reservations;
DELETE FROM tables;
DELETE FROM customers;
DELETE FROM restaurants;

INSERT INTO restaurants (name, address, phone, opening_time, closing_time, slot_duration_minutes) VALUES 
('Good Pizza', 'here', '021-68881234', '11:00:00', '22:00:00', 120),
('Good Burger', 'There', '010-65158888', '10:30:00', '21:30:00', 90);

INSERT INTO tables (table_number, description, capacity, table_type, is_available, restaurant_id) VALUES 
('A1', '靠窗观景位', 4, '普通桌', true, 1),
('A2', '卡座', 6, '卡座', true, 1),
('B1', '大圆桌', 10, '包间', true, 1),
('B2', '小包间', 8, '包间', false, 1), -- 不可用
('C1', '吧台位', 2, '吧台', true, 1);

INSERT INTO tables (table_number, description, capacity, table_type, is_available, restaurant_id) VALUES 
('101', '大厅圆桌', 6, '普通桌', true, 2),
('102', '靠墙方桌', 4, '普通桌', true, 2),
('201', '豪华包间', 12, '包间', true, 2),
('202', '中式包间', 8, '包间', true, 2),
('301', '情侣桌', 2, '小桌', true, 2);

INSERT INTO customers (name, phone, email, created_at) VALUES 
('张三', '13800138001', 'zhangsan@example.com', CURRENT_TIMESTAMP),
('李四', '13800138002', 'lisi@example.com', CURRENT_TIMESTAMP),
('王五', '13800138003', 'wangwu@example.com', CURRENT_TIMESTAMP);
