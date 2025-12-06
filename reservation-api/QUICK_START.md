# 快速启动指南 🚀

## 如果应用打不开，按以下步骤排查：

### 1. 检查应用是否启动

```bash
# 进入项目目录
cd reservation-api

# 启动应用
mvn spring-boot:run
```

**等待看到这行消息**：
```
Started ReservationApiApplication in X.XXX seconds
```

### 2. 检查端口是否被占用

如果8080端口被占用，你会看到错误。解决方法：

**Windows PowerShell**:
```powershell
# 查找占用8080端口的进程
netstat -ano | findstr :8080

# 杀死进程（替换PID为实际进程ID）
taskkill /PID <PID> /F
```

**或者修改端口**（在 `application.properties` 中添加）:
```properties
server.port=8081
```

### 3. 访问应用

**应用启动成功后**，在浏览器中访问：

- **API测试**: `http://localhost:8080/api/restaurants`
- **H2控制台**: `http://localhost:8080/h2-console`

### 4. H2控制台连接

打开 `http://localhost:8080/h2-console` 后：

1. **JDBC URL**: 清空字段，手动输入 `jdbc:h2:mem:restaurantdb`
2. **User Name**: `sa`
3. **Password**: 留空
4. 点击 **Connect**

### 5. 常见错误解决

#### 错误1: "无法访问此网站"
- ✅ 检查应用是否已启动
- ✅ 检查端口是否正确（默认8080）
- ✅ 检查防火墙设置

#### 错误2: "Port 8080 already in use"
- ✅ 关闭占用端口的程序
- ✅ 或修改 `server.port=8081`

#### 错误3: "Database not found"
- ✅ 确保JDBC URL是 `jdbc:h2:mem:restaurantdb`
- ✅ 不要使用文件路径
- ✅ 清空JDBC URL字段后重新输入

#### 错误4: 编译错误
```bash
# 清理并重新编译
mvn clean compile

# 如果还有错误，查看详细错误信息
mvn clean compile -X
```

### 6. 测试应用是否运行

打开浏览器，访问：
```
http://localhost:8080/api/restaurants
```

如果看到 `[]` 或JSON数据，说明应用正常运行！

### 7. 使用测试页面

1. 启动应用
2. 双击打开 `test-api.html` 文件
3. 在页面上测试所有API

---

## 如果还是不行

1. **检查Java版本**:
   ```bash
   java -version
   ```
   应该是 Java 21

2. **检查Maven版本**:
   ```bash
   mvn -version
   ```

3. **重新下载依赖**:
   ```bash
   mvn clean install -U
   ```

4. **查看完整错误日志**:
   ```bash
   mvn spring-boot:run
   ```
   查看完整的错误信息

---

**需要帮助？** 告诉我具体的错误信息！

