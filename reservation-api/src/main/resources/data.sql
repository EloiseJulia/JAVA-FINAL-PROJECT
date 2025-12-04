-- 修正后的 data.sql
-- 注意：表名应该完全按照 JPA 生成的表名来写（通常是实体类名的小写）

-- 先创建表（通过 JPA），然后再插入数据
-- 这里只插入数据，表结构由 JPA 自动创建

-- 插入餐厅（使用 ASCII 字符避免编码问题）
INSERT INTO restaurant (name, address, phone, opening_time, closing_time)
VALUES ('Le Petit Bistro', '123 Champs-Elysees, Paris', '+33123456789', '11:30:00', '22:00:00');

-- 插入桌子（注意：表名是 restaurant_table，这是 RestaurantTable 实体对应的表名）
INSERT INTO restaurant_table (table_number, capacity, restaurant_id)
VALUES 
(1, 4, 1),
(2, 6, 1),
(3, 2, 1),
(4, 8, 1);

-- 插入一个测试客户
INSERT INTO customer (name, email, phone)
VALUES ('张三', 'zhangsan@example.com', '13800138000');