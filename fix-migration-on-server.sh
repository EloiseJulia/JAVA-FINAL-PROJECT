#!/bin/bash

# 修复 V2 迁移文件并重启服务

set -e

PROJECT_DIR="/opt/java-final-project"
MIGRATION_FILE="$PROJECT_DIR/reservation-api/src/main/resources/db/migration/V2__add_customer_auth_fields.sql"

echo "======== 修复迁移文件 ========"

# 备份原文件
if [ -f "$MIGRATION_FILE" ]; then
    cp "$MIGRATION_FILE" "$MIGRATION_FILE.backup"
    echo "已备份原文件到: $MIGRATION_FILE.backup"
fi

# 创建修复后的迁移文件（简单版本，只包含架构修改）
cat > "$MIGRATION_FILE" << 'EOF'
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
EOF

echo "迁移文件已修复"

echo ""
echo "======== 停止后端服务 ========"
cd "$PROJECT_DIR"
docker-compose -f docker-compose.prod.yml stop backend

echo ""
echo "======== 重新构建后端镜像 ========"
docker-compose -f docker-compose.prod.yml build backend

echo ""
echo "======== 启动后端服务 ========"
docker-compose -f docker-compose.prod.yml up -d backend

echo ""
echo "======== 等待服务启动 ========"
sleep 5

echo ""
echo "======== 检查服务状态 ========"
docker-compose -f docker-compose.prod.yml ps

echo ""
echo "======== 查看后端日志（最后50行） ========"
docker logs reservation-backend --tail 50

echo ""
echo "======== 完成！ ========"
echo "如果看到错误，请检查日志：docker logs reservation-backend --tail 100"


