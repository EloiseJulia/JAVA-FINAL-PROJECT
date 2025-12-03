-- =========================================
-- 客户表
-- =========================================
CREATE TABLE IF NOT EXISTS customer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(50),
    email VARCHAR(255)
);

INSERT INTO customer(name, phone, email) VALUES('Alice', '12345678', 'alice@example.com');
INSERT INTO customer(name, phone, email) VALUES('Bob', '87654321', 'bob@example.com');
INSERT INTO customer(name, phone, email) VALUES('Charlie', '13572468', 'charlie@example.com');

-- =========================================
-- 餐厅表
-- =========================================
CREATE TABLE IF NOT EXISTS restaurant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(50)
);

INSERT INTO restaurant(name, address, phone) VALUES('McDonald', 'Street 1', '12345678');
INSERT INTO restaurant(name, address, phone) VALUES('KFC', 'Street 2', '87654321');
INSERT INTO restaurant(name, address, phone) VALUES('Burger King', 'Street 3', '13572468');

-- =========================================
-- 餐桌表
-- =========================================
CREATE TABLE IF NOT EXISTS restaurant_table (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    table_number INT NOT NULL,
    capacity INT NOT NULL,
    available BOOLEAN DEFAULT TRUE,
    restaurant_id BIGINT,
    FOREIGN KEY (restaurant_id) REFERENCES restaurant(id)
);

INSERT INTO restaurant_table(table_number, capacity, available, restaurant_id) VALUES(1, 4, TRUE, 1);
INSERT INTO restaurant_table(table_number, capacity, available, restaurant_id) VALUES(2, 2, TRUE, 1);
INSERT INTO restaurant_table(table_number, capacity, available, restaurant_id) VALUES(1, 6, TRUE, 2);
INSERT INTO restaurant_table(table_number, capacity, available, restaurant_id) VALUES(2, 4, TRUE, 2);
INSERT INTO restaurant_table(table_number, capacity, available, restaurant_id) VALUES(1, 4, TRUE, 3);

-- =========================================
-- 预订表
-- =========================================
CREATE TABLE IF NOT EXISTS reservation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT,
    table_id BIGINT,
    reservation_time TIMESTAMP,
    duration_minutes INT DEFAULT 60,
    status VARCHAR(50) DEFAULT 'PENDING',
    FOREIGN KEY (customer_id) REFERENCES customer(id),
    FOREIGN KEY (table_id) REFERENCES restaurant_table(id)
);

INSERT INTO reservation(customer_id, table_id, reservation_time, duration_minutes, status) 
VALUES(1, 1, '2025-12-03 18:30:00', 90, 'CONFIRMED');
INSERT INTO reservation(customer_id, table_id, reservation_time, duration_minutes, status) 
VALUES(2, 3, '2025-12-03 19:00:00', 60, 'PENDING');
INSERT INTO reservation(customer_id, table_id, reservation_time, duration_minutes, status) 
VALUES(3, 5, '2025-12-03 20:00:00', 120, 'CONFIRMED');
