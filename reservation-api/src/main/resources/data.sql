-- src/main/resources/data.sql
-- Restaurant Reservation System - Initial Data
-- All content is in English as requested
-- Clear existing data (if any)
DELETE FROM reservations;
DELETE FROM tables;
DELETE FROM customers;
DELETE FROM restaurants;
-- Insert restaurant data with TIME type
INSERT INTO restaurants (
        name,
        address,
        phone,
        email,
        description,
        opening_time,
        closing_time,
        slot_duration_minutes,
        latitude,
        longitude
    )
VALUES (
        'Ocean Feast Seafood Restaurant',
        '123 Lujiazui Ring Road, Pudong New Area, Shanghai',
        '021-68881234',
        'seafood@example.com',
        'Fresh seafood with ocean view',
        TIME '11:00:00',
        TIME '22:00:00',
        120,
        31.2397,
        121.4999
    ),
    (
        'Old Beijing Hot Pot',
        '456 Wangfujing Street, Dongcheng District, Beijing',
        '010-65158888',
        'hotpot@example.com',
        'Traditional Beijing copper pot hot pot',
        TIME '10:30:00',
        TIME '21:30:00',
        90,
        39.9042,
        116.4074
    ),
    (
        'French Western Restaurant',
        '789 Zhujiang New Town, Tianhe District, Guangzhou',
        '020-38881234',
        'french@example.com',
        'Authentic French cuisine with romantic atmosphere',
        TIME '11:30:00',
        TIME '23:00:00',
        120,
        23.1291,
        113.2644
    );
-- Insert table data for Restaurant 1
INSERT INTO tables (
        table_number,
        description,
        capacity,
        table_type,
        is_available,
        restaurant_id
    )
VALUES (
        'A1',
        'Window seat with river view',
        4,
        'STANDARD',
        true,
        1
    ),
    (
        'A2',
        'Comfortable booth for family dining',
        6,
        'BOOTH',
        true,
        1
    ),
    (
        'B1',
        'Large round table for business banquets',
        10,
        'PRIVATE_ROOM',
        true,
        1
    ),
    (
        'B2',
        'Small private room with good privacy',
        8,
        'PRIVATE_ROOM',
        false,
        1
    ),
    (
        'C1',
        'Bar counter seat for single diners',
        2,
        'BAR',
        true,
        1
    );
-- Insert table data for Restaurant 2
INSERT INTO tables (
        table_number,
        description,
        capacity,
        table_type,
        is_available,
        restaurant_id
    )
VALUES (
        '101',
        'Central round table in main hall',
        6,
        'STANDARD',
        true,
        2
    ),
    (
        '102',
        'Quiet square table against the wall',
        4,
        'STANDARD',
        true,
        2
    ),
    (
        '201',
        'Luxury private room with independent bathroom',
        12,
        'PRIVATE_ROOM',
        true,
        2
    ),
    (
        '202',
        'Private room with Chinese-style decoration',
        8,
        'PRIVATE_ROOM',
        true,
        2
    ),
    (
        '301',
        'Couple table with romantic atmosphere',
        2,
        'SMALL',
        true,
        2
    );
-- Insert table data for Restaurant 3
INSERT INTO tables (
        table_number,
        description,
        capacity,
        table_type,
        is_available,
        restaurant_id
    )
VALUES (
        'T1',
        'French balcony table with open view',
        4,
        'BALCONY',
        true,
        3
    ),
    (
        'T2',
        'Window table with abundant natural light',
        2,
        'WINDOW',
        true,
        3
    ),
    (
        'P1',
        'Private room suitable for dates',
        4,
        'PRIVATE_ROOM',
        true,
        3
    ),
    (
        'P2',
        'VIP private room with sommelier service',
        6,
        'VIP_ROOM',
        true,
        3
    ),
    (
        'B1',
        'Bar area to watch chefs cooking',
        8,
        'BAR',
        false,
        3
    );
-- Insert customer data
INSERT INTO customers (name, phone, email, created_at)
VALUES (
        'John Zhang',
        '13800138001',
        'john.zhang@example.com',
        CURRENT_TIMESTAMP
    ),
    (
        'Lisa Li',
        '13800138002',
        'lisa.li@example.com',
        CURRENT_TIMESTAMP
    ),
    (
        'William Wang',
        '13800138003',
        'william.wang@example.com',
        CURRENT_TIMESTAMP
    ),
    (
        'Zoe Zhao',
        '13800138004',
        'zoe.zhao@example.com',
        CURRENT_TIMESTAMP
    );
-- Insert sample reservation data
INSERT INTO reservations (
        customer_id,
        table_id,
        reservation_time,
        party_size,
        status,
        special_requests,
        created_at,
        updated_at
    )
VALUES (
        1,
        1,
        '2025-12-08 14:30:00',
        4,
        'CONFIRMED',
        'Birthday celebration, need birthday cake',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        2,
        5,
        '2025-12-09 19:00:00',
        2,
        'CONFIRMED',
        'Anniversary dinner, window seat preferred',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        3,
        8,
        '2025-12-10 12:00:00',
        6,
        'PENDING',
        'Business lunch meeting',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        4,
        12,
        '2025-12-11 20:30:00',
        4,
        'CONFIRMED',
        'Vegetarian options required',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );