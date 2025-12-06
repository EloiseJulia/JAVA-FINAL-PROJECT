# 项目运行和测试指南 🧪

## 📋 目录
1. [环境要求](#环境要求)
2. [启动项目](#启动项目)
3. [运行API测试](#运行api测试)
4. [运行单元测试](#运行单元测试)
5. [访问H2数据库控制台](#访问h2数据库控制台)
6. [测试数据准备](#测试数据准备)
7. [常见问题](#常见问题)

---

## 环境要求

- **Java 21** 或更高版本
- **Maven 3.6+**
- **IDE** (推荐 IntelliJ IDEA 或 VS Code)

### 检查环境

```bash
# 检查Java版本
java -version

# 检查Maven版本
mvn -version
```

---

## 启动项目

### 方法1: 使用Maven命令（推荐）

```bash
# 进入项目目录
cd reservation-api

# 启动Spring Boot应用
mvn spring-boot:run
```

### 方法2: 使用IDE

1. 在IDE中打开项目
2. 找到 `ReservationApiApplication.java`
3. 右键点击 → Run 'ReservationApiApplication'

### 验证启动成功

启动成功后，你应该看到类似输出：
```
Started ReservationApiApplication in X.XXX seconds
```

API将在以下地址可用：
- **API Base URL**: `http://localhost:8080`
- **H2 Console**: `http://localhost:8080/h2-console`

---

## 运行API测试

### 🌐 直接在浏览器中测试（最简单！）

**是的，可以直接在浏览器中测试GET请求！**

启动应用后，直接在浏览器地址栏输入以下URL：

#### GET请求（可直接在浏览器测试）

```bash
# 1. 获取所有餐厅
http://localhost:8080/api/restaurants

# 2. 获取特定餐厅（将1替换为实际ID）
http://localhost:8080/api/restaurants/1

# 3. 检查可用性（将1替换为实际餐厅ID，日期格式：YYYY-MM-DD）
http://localhost:8080/api/restaurants/1/availability?date=2025-12-15

# 4. 获取客户信息（将1替换为实际ID）
http://localhost:8080/api/customers/1

# 5. 获取预订信息（将1替换为实际ID）
http://localhost:8080/api/reservations/1

# 6. 获取客户的预订历史（将1替换为实际客户ID）
http://localhost:8080/api/reservations/customer/1
```

**注意**：
- ✅ GET请求可以直接在浏览器中访问
- ✅ **使用测试页面**：打开 `test-api.html` 可以在浏览器中测试所有请求（包括POST/DELETE）
- ❌ 直接在地址栏只能测试GET请求，POST/DELETE需要工具

#### 方法1: 直接在地址栏测试（仅GET请求）

1. **启动应用**：`mvn spring-boot:run`
2. **等待启动完成**：看到 "Started ReservationApiApplication" 消息
3. **打开浏览器**：直接在地址栏输入上面的URL
4. **查看结果**：浏览器会显示JSON格式的响应

#### 方法2: 使用测试页面（推荐！可以测试所有请求）

1. **启动应用**：`mvn spring-boot:run`
2. **打开测试页面**：在浏览器中打开 `test-api.html` 文件
   - 可以直接双击文件，或者
   - 在浏览器地址栏输入：`file:///你的项目路径/reservation-api/test-api.html`
3. **点击测试按钮**：页面上的每个端点都有测试按钮
4. **查看结果**：结果会显示在按钮下方

**测试页面功能**：
- ✅ 测试所有GET请求
- ✅ 测试所有POST请求（创建客户、创建预订）
- ✅ 测试DELETE请求（取消预订）
- ✅ 实时显示响应结果
- ✅ 友好的界面，无需安装任何工具

---

### 使用VS Code REST Client

1. **安装REST Client扩展**
   - 在VS Code中搜索并安装 "REST Client" 扩展

2. **打开测试文件**
   - 打开 `api-tests.http` 文件

3. **运行测试**
   - 点击每个请求上方的 `Send Request` 链接
   - 或者使用快捷键 `Ctrl+Alt+R` (Windows) / `Cmd+Alt+R` (Mac)

### 使用IntelliJ IDEA HTTP Client

1. **打开测试文件**
   - 打开 `api-tests.http` 文件

2. **运行测试**
   - 点击每个请求旁边的绿色运行按钮 ▶️
   - 或者使用快捷键 `Ctrl+Enter`

### 使用curl命令

```bash
# 示例：创建客户
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "phoneNumber": "1234567890"
  }'

# 示例：获取所有餐厅
curl http://localhost:8080/api/restaurants

# 示例：创建预订
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "restaurantId": 1,
    "date": "2025-12-15",
    "time": "19:00",
    "guestCount": 4
  }'
```

### 使用Postman

1. 导入 `api-tests.http` 文件到Postman
2. 或者手动创建请求：
   - Base URL: `http://localhost:8080`
   - 按照 `api-tests.http` 中的请求格式创建

---

## 运行单元测试

### 运行所有测试

```bash
cd reservation-api
mvn test
```

### 运行特定测试类

```bash
mvn test -Dtest=ReservationApiApplicationTests
```

### 在IDE中运行

- **IntelliJ IDEA**: 右键点击测试类 → Run
- **VS Code**: 使用Java Test Runner扩展

---

## 访问H2数据库控制台

1. **启动应用后**，在浏览器中访问：
   ```
   http://localhost:8080/h2-console
   ```

2. **重要：在H2控制台页面填写连接信息**：
   - **JDBC URL**: `jdbc:h2:mem:restaurantdb` ⚠️ **必须手动输入，不要使用默认值**
   - **User Name**: `sa`
   - **Password**: (留空，不填任何内容)

3. **点击Connect**，即可查看数据库表和数据

### ⚠️ 常见问题：Database not found 错误

如果看到错误 `Database "C:/Users/xxx/test" not found`：

**原因**：H2控制台的JDBC URL字段可能有默认值或之前的值

**解决方法**：
1. **清空JDBC URL字段**（删除所有内容）
2. **手动输入**：`jdbc:h2:mem:restaurantdb`
3. 确保User Name是 `sa`
4. Password留空
5. 点击Connect

**注意**：
- 必须使用 `jdbc:h2:mem:restaurantdb`（内存数据库）
- 不要使用文件路径如 `jdbc:h2:file:...` 或 `jdbc:h2:~/test`
- `mem:` 表示内存数据库，应用重启后数据会清空

### 常用SQL查询

```sql
-- 查看所有餐厅
SELECT * FROM restaurants;

-- 查看所有客户
SELECT * FROM customers;

-- 查看所有预订
SELECT * FROM reservations;

-- 查看所有桌子
SELECT * FROM restaurant_tables;

-- 查看预订详情（包含关联信息）
SELECT r.id, r.reservation_date, r.reservation_time, r.guest_count, r.status,
       c.name as customer_name, t.table_number
FROM reservations r
JOIN customers c ON r.customer_id = c.id
JOIN restaurant_tables t ON r.table_id = t.id;
```

---

## 测试数据准备

### 重要提示

由于使用H2内存数据库，**每次重启应用，数据都会清空**。

### 方法1: 使用API创建测试数据

按照以下顺序创建测试数据：

1. **创建客户**
   ```http
   POST http://localhost:8080/api/customers
   {
     "name": "John Doe",
     "phoneNumber": "1234567890"
   }
   ```

2. **创建餐厅和桌子**
   - 注意：当前API没有创建餐厅的端点
   - 你需要通过H2控制台手动插入，或者添加数据初始化脚本

### 方法2: 使用SQL脚本初始化数据

创建 `src/main/resources/data.sql` 文件：

```sql
-- 插入餐厅
INSERT INTO restaurants (name, address, phone, opening_time, closing_time) 
VALUES 
  ('Fine Dining Restaurant', '123 Main St', '1234567890', '10:00:00', '22:00:00'),
  ('Casual Bistro', '456 Oak Ave', '0987654321', '11:00:00', '21:00:00');

-- 插入桌子（假设restaurant_id=1）
INSERT INTO restaurant_tables (table_number, capacity, table_type, restaurant_id)
VALUES 
  ('T-01', 4, 'STANDARD_TABLE', 1),
  ('T-02', 2, 'SMALL_TABLE', 1),
  ('T-03', 6, 'LARGE_ROUND', 1),
  ('T-04', 4, 'STANDARD_TABLE', 1),
  ('T-05', 8, 'LARGE_ROUND', 1);
```

然后在 `application.properties` 中添加：
```properties
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true
```

---

## 测试场景说明

### Happy Path测试（测试1-12）

按顺序执行，测试正常流程：
1. 创建客户
2. 查看客户
3. 查看餐厅
4. 检查可用性
5. 创建预订
6. 查看预订
7. 取消预订

### 业务规则测试（测试13-16）

测试业务规则验证：
- **测试13**: 双重预订（应该返回409 Conflict）
- **测试14**: 过去日期预订（应该返回400 Bad Request）
- **测试15**: 超过桌子容量（应该返回400 Bad Request）
- **测试16**: 取消已取消的预订（应该返回409 Conflict）
- **测试16b**: 营业时间外预订（应该返回400 Bad Request）

### 验证错误测试（测试17-21）

测试输入验证：
- 缺失字段
- 无效电话号码
- 空名称
- 负数或零的客人数

### 资源未找到测试（测试22-26）

测试404错误处理：
- 不存在的餐厅
- 不存在的客户
- 不存在的预订

---

## 常见问题

### 问题1: 端口8080已被占用

**解决方案**:
```bash
# Windows: 查找占用端口的进程
netstat -ano | findstr :8080

# 杀死进程（替换PID）
taskkill /PID <PID> /F

# 或者修改 application.properties
server.port=8081
```

### 问题2: Java版本不匹配

**错误信息**: `Unsupported class file major version`

**解决方案**:
- 确保使用Java 21
- 检查 `JAVA_HOME` 环境变量
- 在IDE中设置正确的Java版本

### 问题3: Maven依赖下载失败

**解决方案**:
```bash
# 清理并重新下载依赖
mvn clean install -U
```

### 问题4: 数据库连接失败

**检查**:
1. 应用是否已启动
2. H2控制台URL是否正确
3. JDBC URL是否为 `jdbc:h2:mem:restaurantdb`

### 问题5: API测试返回404

**可能原因**:
1. 应用未启动
2. 端点路径错误
3. 请求方法错误（GET/POST/DELETE）

**检查**:
```bash
# 测试应用是否运行
curl http://localhost:8080/api/restaurants
```

---

## 测试检查清单

在提交项目前，确保：

- [ ] 应用能够成功启动
- [ ] 所有Happy Path测试通过
- [ ] 所有业务规则测试返回正确的错误码
- [ ] 所有验证错误测试返回400
- [ ] 所有404测试返回404
- [ ] H2控制台可以访问
- [ ] 单元测试通过（如果有）

---

## 快速测试命令

```bash
# 1. 编译项目
mvn clean compile

# 2. 运行单元测试
mvn test

# 3. 启动应用
mvn spring-boot:run

# 4. 在另一个终端测试API
curl http://localhost:8080/api/restaurants
```

---

**祝测试顺利！** 🚀

