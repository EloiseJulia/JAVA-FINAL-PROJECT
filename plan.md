# 部署与收尾计划

## 本地准备
- 安装并登录 Docker Desktop（已安装则跳过）；安装 Node/npm（用于前端锁定依赖）。
- 复制环境示例：`cd reservation && cp .env.docker.example .env.docker`（按需调整 DB/JWT/CORS）。
- 生成前端锁文件：`cd reservation/frontend && npm install`（产出 package-lock.json，便于 CI 缓存与可重复构建）。

## 本地验证
- 后端测试：`cd reservation && mvn test`（确保 Flyway/H2 配置正常）。
- 前端构建：`cd reservation/frontend && VITE_API_BASE=http://localhost:8090 npm run build`（验证编译通过）。
- 可选：本地一键容器起服务 `cd reservation && docker compose up -d --build`，检查 http://localhost:8090 与 http://localhost:4173。

## 后端部署（Render 容器 + 托管 Postgres）
1) 在 Render 创建 Postgres 实例，记录 host/port/db/user/pass。
2) 生成并推送镜像（两种方式，择一）：
   - 本地脚本：`cd reservation && ./scripts/build-and-push-backend.ps1 -Image <dockerhub-username>/reservation-backend:latest -Push`
   - GitHub 打 tag 触发自动推送：推送标签 `v1.0.0`，Docker Release workflow 会构建并推送到 `REGISTRY_REPO`。
3) 在 Render 新建 Web Service（Docker）：
   - Dockerfile: `reservation/Dockerfile`（或直接填写镜像名）
   - 端口：8090
   - 环境变量：
     - `SPRING_PROFILES_ACTIVE=postgres`
     - `DB_URL=jdbc:postgresql://<host>:<port>/<db>`
     - `DB_USERNAME=<user>`、`DB_PASSWORD=<pass>`
     - `SECURITY_JWT_SECRET=<Base64 32-byte>`
     - `SECURITY_CORS_ALLOWED_ORIGINS=https://<frontend-domain>`
     - `SERVER_PORT=8090`
4) 部署后取后端公网 URL，留给前端与 CORS。

## 前端部署（Netlify）
1) 连接代码仓库，根目录使用 `netlify.toml`（base=frontend，publish=dist）。
2) 环境变量：`VITE_API_BASE=https://<render-backend-url>`.
3) 构建命令：`npm run build`；发布目录：`dist`。
4) 部署完成后获得前端域名；如自定义域，配置 DNS 并在后端 CORS 中加入该域名。

## 后端+前端部署（阿里云云服务器 ECS）
- 准备：有一台公网 ECS（含公网 IP），开放 80/443/8090/4173 端口（安全组放通），安装 Docker（可选 Docker Compose）。
- 数据库：
  - 选项 A：使用阿里云 RDS PostgreSQL，更省心。创建实例后，拿到连接串（host/port/db/user/pass）。
  - 选项 B：在 ECS 用 Docker 跑 Postgres（注意数据卷持久化）：`docker run -d --name app-db -e POSTGRES_DB=restaurantdb -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=xxxx -p 5432:5432 postgres:16`
- 后端部署（两种方式）：
  - 方式 1：直接用 docker-compose（需先推镜像或本地 build）：
    ```bash
    cd reservation
    # 若用本地镜像：docker build -t yourname/reservation-backend:latest .
    # 拉取镜像示例：docker pull yourname/reservation-backend:latest
    DB_URL=jdbc:postgresql://<rds_host>:<port>/<db> \
    DB_USERNAME=<user> DB_PASSWORD=<pass> \
    SECURITY_JWT_SECRET=<Base64 32B> \
    SECURITY_CORS_ALLOWED_ORIGINS=https://<your-frontend-domain> \
    SERVER_PORT=8090 \
    APP_DB_HOST=<db_host> APP_DB_PORT=<db_port> APP_DB_NAME=<db> APP_DB_USER=<user> APP_DB_PASSWORD=<pass> \
    docker compose up -d backend  # 如果用 compose 里的 Postgres，先 up -d app-db，再 backend
    ```
  - 方式 2：单容器运行：
    ```bash
    docker run -d --name reservation-backend -p 8090:8090 \
      -e SPRING_PROFILES_ACTIVE=postgres \
      -e DB_URL=jdbc:postgresql://<db_host>:<port>/<db> \
      -e DB_USERNAME=<user> -e DB_PASSWORD=<pass> \
      -e SECURITY_JWT_SECRET=<Base64 32B> \
      -e SECURITY_CORS_ALLOWED_ORIGINS=https://<your-frontend-domain> \
      yourname/reservation-backend:latest
    ```
- 前端部署：
  - 方案 A：静态文件放 Nginx（ECS）：
    ```bash
    cd reservation/frontend
    VITE_API_BASE=https://<backend-domain> npm run build
    # 把 dist/ 拷贝到 /usr/share/nginx/html 或自定义目录
    docker run -d --name reservation-frontend -p 80:80 -v /path/to/dist:/usr/share/nginx/html:ro nginx:1.27
    ```
  - 方案 B：继续用 compose 里的 frontend 服务（当前 compose 暴露 4173，可映射到 80）：`docker compose up -d frontend` 并在安全组放通 4173 或改映射 `- "80:4173"`.
- HTTPS：建议在 ECS 配置 Nginx 反代，申请免费证书（阿里云证书服务或 certbot），前端/后端域名都走 443，并在后端 CORS 加入 `https://<your-domain>`.
- 环境变量清单（阿里云场景）：同前文，重点：`DB_URL/DB_USERNAME/DB_PASSWORD`（指向 RDS），`SECURITY_CORS_ALLOWED_ORIGINS`（前端域名），`SECURITY_JWT_SECRET`。
- 自定义域名：在域名解析添加 A 记录指向 ECS 公网 IP，前端/后端可用不同子域。CORS 中加入前端域名。

## GitHub Actions 与 Secrets
- CI（ci.yml）：无需额外 secrets。
- 手动部署（deploy.yml）：必需 `REGISTRY_USERNAME`、`REGISTRY_TOKEN`，可选 `REGISTRY_HOST`（默认 docker.io）、`NETLIFY_AUTH_TOKEN`、`NETLIFY_SITE_ID`（若启用 Netlify 部署），`REGISTRY_REPO` 用于 docker-release。
- 标签发布（docker-release.yml）：推送 `v*` 标签自动构建并推镜像，需同上 registry secrets。

## 环境变量清单（复核）
- 后端：`SPRING_PROFILES_ACTIVE`、`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`SECURITY_JWT_SECRET`、`SECURITY_JWT_EXP_MINUTES`（可选）、`SECURITY_CORS_ALLOWED_ORIGINS`、`SERVER_PORT`、`TZ`（可选）。
- 前端：`VITE_API_BASE`。

## 数据库与迁移
- Flyway 自动迁移：应用启动时运行 `V1__init_schema.sql`、`V2__seed_data.sql`，生产库建议保留 Flyway 版本表 `flyway_schema_history`。
- 若连接已存在库且非空，可使用 `spring.flyway.baseline-on-migrate=true`（已在 postgres profile），首次迁移会标记当前为 baseline。
- 备份与维护：Render 提供定期快照，重要变更前可手动快照。

## 运行后验证
- 后端：调用 `/api/auth/register`（期待 409 若种子用户存在）和 `/api/restaurants`，确认 200。
- 前端：在 Netlify 域名访问，确保列表加载正常、登录/注册/预订表单与后端交互成功。

## 排障速查
- CORS 403：检查 `SECURITY_CORS_ALLOWED_ORIGINS` 是否包含前端域，逗号分隔。
- 连接失败：核对 Render Postgres 主机/端口/凭证，确认安全组允许。
- JWT 报错：确保 `SECURITY_JWT_SECRET` 是 Base64 编码的 32 字节密钥。
- 时区偏移：设置容器 `TZ` 与数据库时区一致，或统一使用 UTC。
