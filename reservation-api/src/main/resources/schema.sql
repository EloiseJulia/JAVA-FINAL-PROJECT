CREATE TABLE restaurants (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             name VARCHAR(255) NOT NULL,
                             address VARCHAR(255) NOT NULL,
                             opening_time TIME,
                             closing_time TIME
);

CREATE TABLE tables (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        restaurant_id BIGINT NOT NULL,
                        table_number VARCHAR(50) NOT NULL,
                        capacity INT NOT NULL,
                        FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
                        UNIQUE (restaurant_id, table_number)
);

CREATE TABLE customers (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           full_name VARCHAR(255) NOT NULL,
                           email VARCHAR(255) NOT NULL UNIQUE,
                           phone_number VARCHAR(255)
);

CREATE TABLE reservations (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              customer_id BIGINT NOT NULL,
                              table_id BIGINT NOT NULL,
                              reservation_time TIMESTAMP NOT NULL,
                              reservation_end_time TIMESTAMP NOT NULL,
                              number_of_guests INT NOT NULL CHECK (number_of_guests >= 1),
                              status VARCHAR(20) NOT NULL,
                              created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                              FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
                              FOREIGN KEY (table_id) REFERENCES tables(id) ON DELETE CASCADE
);