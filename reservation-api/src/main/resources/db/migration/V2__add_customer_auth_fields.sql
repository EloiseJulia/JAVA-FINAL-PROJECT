-- 添加 Customer 认证字段

-- 1. 添加 Customer 认证字段
ALTER TABLE customers ADD COLUMN IF NOT EXISTS password_hash VARCHAR(255);
ALTER TABLE customers ADD COLUMN IF NOT EXISTS role VARCHAR(50);

-- 2. 为现有用户设置默认值
UPDATE customers
SET password_hash = '$2a$10$2y8dKIEVKf6iIYkWf9dXfeD5uYlREQI8i/zQSVvzJeY9qCAdMdz3a',
    role = 'CUSTOMER'
WHERE password_hash IS NULL;

-- 3. 添加非空约束
ALTER TABLE customers ALTER COLUMN password_hash SET NOT NULL;
ALTER TABLE customers ALTER COLUMN role SET NOT NULL;