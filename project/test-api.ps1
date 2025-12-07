#!/usr/bin/env pwsh
# 独立的 API 测试脚本（不启动应用）- 假设服务器已在 http://localhost:8888 运行

$baseUrl = "http://localhost:8888"
$timeout = 3000  # 3 秒

Write-Host "=== 餐厅预订系统 API 端点测试 ===" -ForegroundColor Cyan
Write-Host ""

# 测试 1: 获取所有餐厅
Write-Host "✓ 测试 1: GET /api/restaurants" -ForegroundColor Green
try {
    $resp = Invoke-WebRequest -Uri "$baseUrl/api/restaurants" -UseBasicParsing -ErrorAction Stop -TimeoutSec 10
    $data = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功 (HTTP $($resp.StatusCode))"
    Write-Host "  餐厅数: $($data.Count)"
    $data | ForEach-Object { Write-Host "    - [$($_.id)] $($_.name) | 营业时间: $($_.openTime)~$($_.closeTime)" }
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 2: 获取所有客户
Write-Host "✓ 测试 2: GET /api/customers" -ForegroundColor Green
try {
    $resp = Invoke-WebRequest -Uri "$baseUrl/api/customers" -UseBasicParsing -ErrorAction Stop -TimeoutSec 10
    $data = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功 (HTTP $($resp.StatusCode))"
    Write-Host "  客户数: $($data.Count)"
    $data | Select-Object -First 3 | ForEach-Object { Write-Host "    - [$($_.id)] $($_.name) | 电话: $($_.phone)" }
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 3: 创建新预订
Write-Host "✓ 测试 3: POST /api/reservations" -ForegroundColor Green
try {
    $body = @{
        reservationDate="2025-12-15"
        reservationTime="12:30"
        numberOfGuests=2
        customerId=1
        tableId=1
    } | ConvertTo-Json
    $resp = Invoke-WebRequest -Uri "$baseUrl/api/reservations" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing -ErrorAction Stop -TimeoutSec 10
    $data = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功 (HTTP $($resp.StatusCode))"
    Write-Host "  预订ID: $($data.id) | 日期: $($data.reservationDate) | 时间: $($data.reservationTime) | 客人: $($data.numberOfGuests)"
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 4: 获取特定客户
Write-Host "✓ 测试 4: GET /api/customers/1" -ForegroundColor Green
try {
    $resp = Invoke-WebRequest -Uri "$baseUrl/api/customers/1" -UseBasicParsing -ErrorAction Stop -TimeoutSec 10
    $data = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功 (HTTP $($resp.StatusCode))"
    Write-Host "  客户: $($data.name) | 电话: $($data.phone) | 邮箱: $($data.email)"
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 5: 获取所有预订
Write-Host "✓ 测试 5: GET /api/reservations" -ForegroundColor Green
try {
    $resp = Invoke-WebRequest -Uri "$baseUrl/api/reservations" -UseBasicParsing -ErrorAction Stop -TimeoutSec 10
    $data = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功 (HTTP $($resp.StatusCode))"
    Write-Host "  预订总数: $($data.Count)"
    if ($data.Count -gt 0) {
        Write-Host "  预订列表 (前 3 条):"
        $data | Select-Object -First 3 | ForEach-Object { 
            Write-Host "    - ID:$($_.id) | 日期:$($_.reservationDate) | 时间:$($_.reservationTime) | 客人:$($_.numberOfGuests) | 状态:$($_.status)" 
        }
    }
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 6: 注册新客户
Write-Host "✓ 测试 6: POST /api/customers/register" -ForegroundColor Green
try {
    $body = @{ 
        name="Test User"; 
        phone="13900139000"; 
        email="newuser@example.com" 
    } | ConvertTo-Json
    $resp = Invoke-WebRequest -Uri "$baseUrl/api/customers/register" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing -ErrorAction Stop -TimeoutSec 10
    $data = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功 (HTTP $($resp.StatusCode))"
    Write-Host "  新客户ID: $($data.id) | 名字: $($data.name) | 电话: $($data.phone)"
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 测试 7: 获取特定餐厅
Write-Host "✓ 测试 7: GET /api/restaurants/1" -ForegroundColor Green
try {
    $resp = Invoke-WebRequest -Uri "$baseUrl/api/restaurants/1" -UseBasicParsing -ErrorAction Stop -TimeoutSec 10
    $data = $resp.Content | ConvertFrom-Json
    Write-Host "  状态: ✓ 成功 (HTTP $($resp.StatusCode))"
    Write-Host "  餐厅: $($data.name) | 地址: $($data.address) | 电话: $($data.phone)"
} catch {
    Write-Host "  状态: ✗ 失败 - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "=== 所有测试完成 ===" -ForegroundColor Cyan
