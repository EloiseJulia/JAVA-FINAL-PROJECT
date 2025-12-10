-- Core tables
CREATE TABLE restaurants (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    address      VARCHAR(255) NOT NULL,
    phone        VARCHAR(50)  NOT NULL,
    open_time    TIME         NOT NULL,
    close_time   TIME         NOT NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE restaurant_tables (
    id            BIGSERIAL PRIMARY KEY,
    table_number  VARCHAR(50)  NOT NULL,
    capacity      INTEGER      NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    restaurant_id BIGINT       NOT NULL REFERENCES restaurants(id)
);

CREATE UNIQUE INDEX ux_restaurant_tables_number_per_restaurant
    ON restaurant_tables(restaurant_id, table_number);
CREATE INDEX idx_restaurant_tables_restaurant
    ON restaurant_tables(restaurant_id);

CREATE TABLE customers (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    phone      VARCHAR(100),
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reservations (
    id               BIGSERIAL PRIMARY KEY,
    reservation_date DATE        NOT NULL,
    start_time       TIME        NOT NULL,
    party_size       INTEGER     NOT NULL CHECK (party_size > 0),
    status           VARCHAR(20) NOT NULL CHECK (status IN ('PENDING','CONFIRMED','CANCELLED','COMPLETED')),
    created_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    customer_id      BIGINT      NOT NULL REFERENCES customers(id),
    table_id         BIGINT      NOT NULL REFERENCES restaurant_tables(id)
);

CREATE INDEX idx_reservations_customer_date
    ON reservations(customer_id, reservation_date);
CREATE INDEX idx_reservations_table_date_status
    ON reservations(table_id, reservation_date, status);

CREATE TABLE reviews (
    id             BIGSERIAL PRIMARY KEY,
    rating         INTEGER      NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment        VARCHAR(1000) NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    customer_id    BIGINT       NOT NULL REFERENCES customers(id),
    restaurant_id  BIGINT       NOT NULL REFERENCES restaurants(id),
    reservation_id BIGINT       NOT NULL REFERENCES reservations(id)
);

CREATE INDEX idx_reviews_restaurant
    ON reviews(restaurant_id);
CREATE INDEX idx_reviews_customer
    ON reviews(customer_id);
CREATE UNIQUE INDEX ux_reviews_reservation
    ON reviews(reservation_id);

CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    username   VARCHAR(255) NOT NULL UNIQUE,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(50)  NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
