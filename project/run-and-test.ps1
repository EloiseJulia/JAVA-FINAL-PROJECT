#!/usr/bin/env pwsh
# 启动应用并测试 API 

$projectPath = "c:\Users\chenyili\Desktop\java-final-project\java-final-project"
cd $projectPath

Write-Host "启动 Spring Boot 应用..." -ForegroundColor Yellow
$process = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -NoNewWindow -PassThru

Write-Host "等待应用启动..." -ForegroundColor Yellow
Start-Sleep -Seconds 8

Write-Host "=== 餐厅预订系统 API 测试 ===" -ForegroundColor Cyan
Write-Host ""

# 测试 1: 获取所有餐厅
Write-Host "✓ 测试 1: GET /api/restaurants" -ForegroundColor Green
try {
    $r = (Invoke-WebRequest -Uri http://localhost:8888/api/restaurants -UseBasicParsing -ErrorAction Stop).Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功"
    Write-Host "  餐厅数: $($r.Count)"
    $r | ForEach-Object { Write-Host "    - $($_.name) (ID: $($_.id))" }
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 2: 获取所有客户
Write-Host "✓ 测试 2: GET /api/customers" -ForegroundColor Green
try {
    $c = (Invoke-WebRequest -Uri http://localhost:8888/api/customers -UseBasicParsing -ErrorAction Stop).Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功"
    Write-Host "  客户数: $($c.Count)"
    $c | Select-Object -First 3 | ForEach-Object { Write-Host "    - $($_.name) ($($_.phone))" }
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 3: 创建预订
Write-Host "✓ 测试 3: POST /api/reservations" -ForegroundColor Green
try {
    $res_body = @{
        reservationDate="2025-12-15"
        reservationTime="12:30"
        numberOfGuests=2
        customerId=1
        tableId=1
    } | ConvertTo-Json
    $resp = Invoke-WebRequest -Uri http://localhost:8888/api/reservations -Method POST -Body $res_body -ContentType "application/json" -UseBasicParsing -ErrorAction Stop
    $reservation = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功 (HTTP $($resp.StatusCode))"
    Write-Host "  预订ID: $($reservation.id), 日期: $($reservation.reservationDate), 时间: $($reservation.reservationTime)"
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 4: 获取特定客户
Write-Host "✓ 测试 4: GET /api/customers/1" -ForegroundColor Green
try {
    $resp = Invoke-WebRequest -Uri http://localhost:8888/api/customers/1 -UseBasicParsing -ErrorAction Stop
    $customer = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功"
    Write-Host "  客户: $($customer.name), 电话: $($customer.phone), 邮箱: $($customer.email)"
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 5: 获取所有预订
Write-Host "✓ 测试 5: GET /api/reservations" -ForegroundColor Green
try {
    $resp = Invoke-WebRequest -Uri http://localhost:8888/api/reservations -UseBasicParsing -ErrorAction Stop
    $reservations = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功"
    Write-Host "  预订总数: $($reservations.Count)"
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "=== 测试完成 ===" -ForegroundColor Cyan
Write-Host "应用运行中... (Ctrl+C 停止)" -ForegroundColor Yellow
Wait-Process -Id $process.Id
