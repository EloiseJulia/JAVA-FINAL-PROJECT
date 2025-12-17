# 阿里云服务器部署指南

本指南将帮助你将 Restaurant Reservation System 完整部署到阿里云服务器上。

---

## 📋 前置要求

### 1. 阿里云服务器配置

**推荐配置：**
- **CPU**: 2 核或以上
- **内存**: 4GB 或以上
- **存储**: 40GB 或以上
- **操作系统**: Ubuntu 22.04 LTS 或 CentOS 7+
- **网络**: 公网 IP，开放端口：80, 443, 3000, 8080, 5432

### 2. 服务器软件安装

#### 安装 Docker

```bash
# Ubuntu/Debian
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo usermod -aG docker $USER

# CentOS/RHEL
sudo yum install -y docker
sudo systemctl start docker
sudo systemctl enable docker
sudo usermod -aG docker $USER

# 重新登录以应用用户组更改
```

#### 安装 Docker Compose

```bash
# 方法 1: 使用 pip（推荐）
sudo pip3 install docker-compose

# 方法 2: 下载二进制文件
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# 验证安装
docker --version
docker-compose --version
```

#### 安装 Node.js（用于构建前端）

```bash
# 使用 nvm（推荐）
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.39.0/install.sh | bash
source ~/.bashrc
nvm install 18
nvm use 18

# 或直接安装
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt-get install -y nodejs  # Ubuntu
# 或
sudo yum install -y nodejs  # CentOS
```

---

## 🚀 部署步骤

### 步骤 1: 准备服务器

#### 1.1 连接到服务器

```bash
ssh root@your-server-ip
# 或
ssh your-username@your-server-ip
```

#### 1.2 更新系统

```bash
# Ubuntu
sudo apt update && sudo apt upgrade -y

# CentOS
sudo yum update -y
```

#### 1.3 安装必要工具

```bash
# Ubuntu
sudo apt install -y git curl wget

# CentOS
sudo yum install -y git curl wget
```

---

### 步骤 2: 上传项目代码

#### 方法 A: 使用 Git（推荐）

```bash
# 在服务器上克隆项目
git clone <your-repository-url>
cd java-final-project
```

#### 方法 B: 使用 SCP 上传

```bash
# 在本地执行
scp -r /path/to/java-final-project root@your-server-ip:/opt/
ssh root@your-server-ip
cd /opt/java-final-project
```

---

### 步骤 3: 配置环境变量

```bash
# 复制环境变量示例文件
cp .env.production.example .env.production

# 编辑环境变量（使用你喜欢的编辑器）
nano .env.production
# 或
vim .env.production
```

**重要配置项：**

```bash
# 数据库密码（必须修改！）
DB_PASSWORD=your_strong_password_here

# JWT 密钥（必须修改！生成随机字符串）
JWT_SECRET=$(openssl rand -base64 32)
```

**生成强密码：**

```bash
# 生成随机密码
openssl rand -base64 32

# 生成 JWT Secret
openssl rand -base64 64
```

---

### 步骤 4: 配置阿里云安全组

在阿里云控制台配置安全组规则，开放以下端口：

| 端口 | 协议 | 说明 | 是否必须 |
|------|------|------|----------|
| 80 | TCP | HTTP（前端 + API） | ✅ |
| 443 | TCP | HTTPS（生产环境推荐） | ⚠️ |
| 3000 | TCP | Metabase | ✅ |
| 8080 | TCP | 后端 API（可选，通过 Nginx 代理） | ❌ |
| 5432 | TCP | PostgreSQL（仅内网，可不开放） | ❌ |

**配置步骤：**
1. 登录阿里云控制台
2. 进入 **ECS** → **安全组**
3. 选择你的安全组 → **配置规则** → **添加安全组规则**
4. 添加入方向规则：
   - 端口范围：`80/80`
   - 授权对象：`0.0.0.0/0`
   - 重复添加其他端口

---

### 步骤 5: 执行部署

```bash
# 给部署脚本添加执行权限
chmod +x deploy.sh

# 执行部署
./deploy.sh
```

部署脚本会自动：
1. ✅ 检查依赖（Docker, Docker Compose）
2. ✅ 构建前端（npm install + npm run build）
3. ✅ 停止旧容器
4. ✅ 构建并启动所有服务（PostgreSQL, Metabase, Backend, Nginx）
5. ✅ 等待服务就绪
6. ✅ 显示服务状态和访问地址

---

### 步骤 6: 验证部署

#### 6.1 检查服务状态

```bash
# 查看所有容器状态
docker-compose -f docker-compose.prod.yml ps

# 查看日志
docker-compose -f docker-compose.prod.yml logs -f

# 查看特定服务日志
docker-compose -f docker-compose.prod.yml logs -f backend
docker-compose -f docker-compose.prod.yml logs -f nginx
```

#### 6.2 测试访问

```bash
# 获取服务器 IP
curl ifconfig.me

# 测试前端
curl http://your-server-ip/

# 测试 API
curl http://your-server-ip/api/restaurants

# 测试 Metabase
curl http://your-server-ip:3000
```

#### 6.3 浏览器访问

- **前端**: `http://your-server-ip`
- **API**: `http://your-server-ip/api`
- **Swagger**: `http://your-server-ip/swagger-ui.html`
- **Metabase**: `http://your-server-ip:3000`

---

## 🔧 常见问题排查

### 问题 1: 端口被占用

```bash
# 查看端口占用
sudo netstat -tulpn | grep :80
sudo netstat -tulpn | grep :8080

# 停止占用端口的服务
sudo systemctl stop apache2  # Ubuntu
sudo systemctl stop httpd    # CentOS
```

### 问题 2: Docker 权限问题

```bash
# 将当前用户添加到 docker 组
sudo usermod -aG docker $USER

# 重新登录或执行
newgrp docker
```

### 问题 3: 前端无法连接后端

检查 `frontend/src/services/api.js` 中的 `baseURL` 配置，确保使用相对路径或正确的生产环境 URL。

### 问题 4: 数据库连接失败

```bash
# 检查 PostgreSQL 容器
docker exec restaurant-postgres psql -U postgres -c "SELECT version();"

# 检查环境变量
docker exec reservation-backend env | grep DB_
```

### 问题 5: Metabase 无法连接数据库

1. 在 Metabase 界面 (`http://your-server-ip:3000`) 配置数据库连接：
   - **Host**: `postgres`（容器名）
   - **Port**: `5432`
   - **Database**: `restaurantdb`
   - **Username**: `postgres`
   - **Password**: 你的 `DB_PASSWORD`

---

## 📊 数据库迁移

### 导出本地数据库

```bash
# 在本地执行
pg_dump -h localhost -p 5433 -U postgres -d restaurantdb > backup.sql
```

### 导入到服务器

```bash
# 在服务器上执行
docker exec -i restaurant-postgres psql -U postgres -d restaurantdb < backup.sql
```

---

## 🔄 更新部署

```bash
# 1. 拉取最新代码
git pull

# 2. 重新构建前端
cd frontend
npm install
npm run build
cd ..

# 3. 重启服务
docker-compose -f docker-compose.prod.yml up -d --build

# 4. 查看日志
docker-compose -f docker-compose.prod.yml logs -f
```

---

## 🛡️ 生产环境优化建议

### 1. 使用 HTTPS

**使用 Let's Encrypt 免费 SSL 证书：**

```bash
# 安装 Certbot
sudo apt install certbot python3-certbot-nginx  # Ubuntu
sudo yum install certbot python3-certbot-nginx  # CentOS

# 获取证书
sudo certbot --nginx -d your-domain.com

# 自动续期
sudo certbot renew --dry-run
```

### 2. 配置防火墙

```bash
# Ubuntu (UFW)
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw allow 3000/tcp
sudo ufw enable

# CentOS (firewalld)
sudo firewall-cmd --permanent --add-service=ssh
sudo firewall-cmd --permanent --add-service=http
sudo firewall-cmd --permanent --add-service=https
sudo firewall-cmd --permanent --add-port=3000/tcp
sudo firewall-cmd --reload
```

### 3. 设置自动启动

Docker Compose 的 `restart: unless-stopped` 已经配置了自动重启，但你可以确保 Docker 服务开机自启：

```bash
sudo systemctl enable docker
```

### 4. 监控和日志

```bash
# 设置日志轮转
sudo nano /etc/logrotate.d/docker-containers

# 内容：
/var/lib/docker/containers/*/*.log {
    rotate 7
    daily
    compress
    size=1M
    missingok
    delaycompress
    copytruncate
}
```

### 5. 备份策略

```bash
# 创建备份脚本
cat > backup.sh << 'EOF'
#!/bin/bash
BACKUP_DIR="/backup/restaurant"
DATE=$(date +%Y%m%d_%H%M%S)

mkdir -p $BACKUP_DIR

# 备份数据库
docker exec restaurant-postgres pg_dump -U postgres restaurantdb > $BACKUP_DIR/db_$DATE.sql

# 备份 Metabase 数据
docker cp metabase:/metabase-data $BACKUP_DIR/metabase_$DATE

# 删除 7 天前的备份
find $BACKUP_DIR -type f -mtime +7 -delete
EOF

chmod +x backup.sh

# 添加到 crontab（每天凌晨 2 点备份）
crontab -e
# 添加：0 2 * * * /path/to/backup.sh
```

---

## 📝 维护命令

```bash
# 查看服务状态
docker-compose -f docker-compose.prod.yml ps

# 查看日志
docker-compose -f docker-compose.prod.yml logs -f

# 重启服务
docker-compose -f docker-compose.prod.yml restart

# 停止服务
docker-compose -f docker-compose.prod.yml stop

# 启动服务
docker-compose -f docker-compose.prod.yml start

# 完全停止并删除容器
docker-compose -f docker-compose.prod.yml down

# 停止并删除容器和卷（⚠️ 会删除数据）
docker-compose -f docker-compose.prod.yml down -v
```

---

## 🎯 部署检查清单

- [ ] 服务器配置满足要求
- [ ] Docker 和 Docker Compose 已安装
- [ ] Node.js 已安装（用于构建前端）
- [ ] 项目代码已上传到服务器
- [ ] `.env.production` 已配置（密码已修改）
- [ ] 阿里云安全组已配置（端口已开放）
- [ ] 部署脚本已执行
- [ ] 所有服务正常运行
- [ ] 前端可以访问
- [ ] API 可以访问
- [ ] Metabase 可以访问
- [ ] 数据库连接正常
- [ ] HTTPS 已配置（生产环境）

---

## 📞 获取帮助

如果遇到问题：

1. 查看日志：`docker-compose -f docker-compose.prod.yml logs -f`
2. 检查服务状态：`docker-compose -f docker-compose.prod.yml ps`
3. 查看容器日志：`docker logs <container-name>`
4. 检查网络连接：`docker network ls` 和 `docker network inspect`

---

**最后更新**: 2025-12-16

