-- V6: Add MANAGER role and link users to restaurants

-- Add MANAGER role
INSERT INTO roles (name)
SELECT 'MANAGER'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'MANAGER');

-- Add restaurant_id column to users table for manager-restaurant association
ALTER TABLE users
ADD COLUMN restaurant_id BIGINT;

-- Add foreign key constraint
ALTER TABLE users
ADD CONSTRAINT fk_user_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (id) ON DELETE SET NULL;

-- Add index for performance
CREATE INDEX idx_users_restaurant ON users (restaurant_id);

