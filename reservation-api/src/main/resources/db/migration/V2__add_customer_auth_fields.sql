ALTER TABLE customers ADD COLUMN password_hash VARCHAR(255);
ALTER TABLE customers ADD COLUMN role VARCHAR(50);

UPDATE customers
SET password_hash = '$2a$10$2y8dKIEVKf6iIYkWf9dXfeD5uYlREQI8i/zQSVvzJeY9qCAdMdz3a', -- "password"
    role = 'CUSTOMER'
WHERE password_hash IS NULL;

ALTER TABLE customers ALTER COLUMN password_hash SET NOT NULL;
ALTER TABLE customers ALTER COLUMN role SET NOT NULL;


