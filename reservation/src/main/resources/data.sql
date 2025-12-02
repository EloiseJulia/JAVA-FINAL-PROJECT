INSERT INTO restaurants (name, address, phone, open_time, close_time, created_at)
VALUES ('Demo Restaurant', '123 Main St', '1234567890', '10:00:00', '22:00:00', CURRENT_TIMESTAMP);

INSERT INTO restaurant_tables (table_number, capacity, created_at, restaurant_id)
VALUES ('T1', 4, CURRENT_TIMESTAMP, 1),
       ('T2', 2, CURRENT_TIMESTAMP, 1);

INSERT INTO customers (name, email, phone, created_at)
VALUES ('Alice', 'alice@example.com', '111-222', CURRENT_TIMESTAMP);

INSERT INTO reservations (reservation_date, start_time, party_size, status, created_at, customer_id, table_id)
VALUES (CURRENT_DATE, '12:00:00', 2, 'COMPLETED', CURRENT_TIMESTAMP, 1, 1);

INSERT INTO users (username, email, password, role, created_at)
VALUES ('demo', 'demo@example.com',
        '$2a$10$Dow1OvOFQvyd4InENcy9TeS9TRT6y.bQp.pGX2YeliYg5OtTSHI.e', 'USER', CURRENT_TIMESTAMP);
