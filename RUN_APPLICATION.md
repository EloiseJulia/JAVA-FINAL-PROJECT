# 如何运行和访问应用

## 启动应用

在项目根目录 (`reservation-api/reservation-api`) 执行：

```powershell
mvn spring-boot:run
```

或者使用提供的启动脚本：

```powershell
.\start-app.ps1
```

## 访问应用界面

应用启动后（大约需要10-30秒），可以通过以下方式访问：

### 1. Swagger UI（推荐 - 可视化API文档和测试界面）

在浏览器中打开：
```
http://localhost:8080/swagger-ui.html
```

**Swagger UI 功能：**
- 📋 查看所有API端点
- 🧪 直接在浏览器中测试API
- 📖 查看API文档和参数说明
- 🔐 测试JWT认证功能

### 2. H2 数据库控制台

在浏览器中打开：
```
http://localhost:8080/h2-console
```

**连接信息：**
- JDBC URL: `jdbc:h2:mem:reservationdb`
- Username: `sa`
- Password: (留空)

### 3. API 端点直接访问

**获取所有餐厅：**
```
http://localhost:8080/api/restaurants
```

**获取餐厅详情：**
```
http://localhost:8080/api/restaurants/1
```

**检查可用性：**
```
http://localhost:8080/api/restaurants/1/availability?date=2024-12-10
```

## 测试应用

### 使用 REST Client (VSCode)

项目包含 `api-tests.http` 文件，可以在VSCode中使用 REST Client 扩展运行测试。

### 使用 Swagger UI

1. 打开 `http://localhost:8080/swagger-ui.html`
2. 点击 "Authorize" 按钮
3. 先注册用户：`POST /api/auth/register`
4. 登录获取token：`POST /api/auth/login`
5. 将token粘贴到 "Authorize" 对话框中
6. 测试各个API端点

## 应用启动成功的标志

看到以下日志表示应用已成功启动：

```
Started ReservationApiApplication in X.XXX seconds
```

## 停止应用

在运行应用的终端中按 `Ctrl+C`

