# Reservation API – 本地运行与测试指南

项目使用 Spring Boot（端口 8090）和内存型 H2 数据库。按以下步骤：用 Spring Boot Dashboard 启动、脚本写入 token、逐条执行 `api-tests.http`。

## 1) 启动应用（Spring Boot Dashboard）
1. 在 VS Code 打开项目根目录 `reservation/`。
2. 用 Spring Boot Dashboard（或 IDE 运行）启动 `reservation-0.0.1-SNAPSHOT`，端口 `8090`。  
   - H2 为内存库，每次启动会重建表/数据。  
   - 若用终端：`java -jar target/reservation-0.0.1-SNAPSHOT.jar --server.port=8090`。

## 2) 写入 token 到 `api-tests.http`
在项目根目录终端执行：
```powershell
.\scripts\save-token.ps1 -Username apiuser1 -Password Password123! -BaseUrl http://localhost:8090 -HttpFile api-tests.http
```
脚本会：
- 先注册用户（存在则忽略 409）。
- 登录并把最新 token 写入 `api-tests.http` 的 `@token` 行。

## 3) 逐条执行 HTTP 请求
- 在 VS Code REST Client 打开 `api-tests.http`。
- 自上而下执行：
  1) 注册（已有返回 409 正常）
  2) 登录（写入 token，若已运行脚本可跳过）
  3) 业务接口（可用性、预订等）依次执行。
- 每段已标注期望状态码（如 `(expect 200)` / `(expect 409)`）。

## 4) 常见问题
- 401/403：重新跑脚本刷新 token，确认服务运行在 8090。
- 500：立刻查看日志尾部堆栈：
  ```powershell
  Get-Content run-live.log -Tail 200
  ```
  然后重新注册/登录再测。
- H2 重置：每次重启需先执行注册和登录再跑其它请求。
