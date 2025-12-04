# API Testing Script
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Restaurant Reservation API Test Suite" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://localhost:8080"

# Wait for application to start
Write-Host "Waiting for application to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 3

try {
    # Test 1: Get all restaurants
    Write-Host "[Test 1] GET /api/restaurants" -ForegroundColor Green
    $response = Invoke-RestMethod -Uri "$baseUrl/api/restaurants" -Method Get
    $response | ConvertTo-Json -Depth 3
    Write-Host "✓ Passed" -ForegroundColor Green
    Write-Host ""

    # Test 2: Get specific restaurant
    Write-Host "[Test 2] GET /api/restaurants/1" -ForegroundColor Green
    $response = Invoke-RestMethod -Uri "$baseUrl/api/restaurants/1" -Method Get
    $response | ConvertTo-Json -Depth 3
    Write-Host "✓ Passed" -ForegroundColor Green
    Write-Host ""

    # Test 3: Check availability
    $futureDate = (Get-Date).AddDays(7).ToString("yyyy-MM-dd")
    Write-Host "[Test 3] GET /api/restaurants/1/availability?date=$futureDate&partySize=2" -ForegroundColor Green
    $response = Invoke-RestMethod -Uri "$baseUrl/api/restaurants/1/availability?date=$futureDate&partySize=2" -Method Get
    $response | ConvertTo-Json -Depth 3
    Write-Host "✓ Passed" -ForegroundColor Green
    Write-Host ""

    # Test 4: Create customer
    Write-Host "[Test 4] POST /api/customers" -ForegroundColor Green
    $customerData = @{
        fullName = "Test User"
        email = "test@example.com"
        phone = "+1-555-9999"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/customers" -Method Post -Body $customerData -ContentType "application/json"
    $customerId = $response.id
    $response | ConvertTo-Json -Depth 3
    Write-Host "✓ Passed - Customer ID: $customerId" -ForegroundColor Green
    Write-Host ""

    # Test 5: Get customer
    Write-Host "[Test 5] GET /api/customers/$customerId" -ForegroundColor Green
    $response = Invoke-RestMethod -Uri "$baseUrl/api/customers/$customerId" -Method Get
    $response | ConvertTo-Json -Depth 3
    Write-Host "✓ Passed" -ForegroundColor Green
    Write-Host ""

    # Test 6: Create reservation
    Write-Host "[Test 6] POST /api/reservations" -ForegroundColor Green
    $reservationData = @{
        customerId = $customerId
        restaurantId = 1
        diningTableId = 1
        date = $futureDate
        startTime = "18:00:00"
        partySize = 2
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/reservations" -Method Post -Body $reservationData -ContentType "application/json"
    $reservationId = $response.id
    $response | ConvertTo-Json -Depth 3
    Write-Host "✓ Passed - Reservation ID: $reservationId" -ForegroundColor Green
    Write-Host ""

    # Test 7: Get reservation
    Write-Host "[Test 7] GET /api/reservations/$reservationId" -ForegroundColor Green
    $response = Invoke-RestMethod -Uri "$baseUrl/api/reservations/$reservationId" -Method Get
    $response | ConvertTo-Json -Depth 3
    Write-Host "✓ Passed" -ForegroundColor Green
    Write-Host ""

    # Test 8: Get customer's reservations
    Write-Host "[Test 8] GET /api/customers/$customerId/reservations" -ForegroundColor Green
    $response = Invoke-RestMethod -Uri "$baseUrl/api/customers/$customerId/reservations" -Method Get
    $response | ConvertTo-Json -Depth 3
    Write-Host "✓ Passed" -ForegroundColor Green
    Write-Host ""

    # Test 9: Cancel reservation
    Write-Host "[Test 9] POST /api/reservations/$reservationId/cancel" -ForegroundColor Green
    Invoke-RestMethod -Uri "$baseUrl/api/reservations/$reservationId/cancel" -Method Post
    Write-Host "✓ Passed - Reservation cancelled" -ForegroundColor Green
    Write-Host ""

    # Test 10: Verify cancellation
    Write-Host "[Test 10] Verify cancellation - GET /api/reservations/$reservationId" -ForegroundColor Green
    $response = Invoke-RestMethod -Uri "$baseUrl/api/reservations/$reservationId" -Method Get
    $response | ConvertTo-Json -Depth 3
    if ($response.status -eq "CANCELLED") {
        Write-Host "✓ Passed - Status is CANCELLED" -ForegroundColor Green
    } else {
        Write-Host "✗ Failed - Status is $($response.status)" -ForegroundColor Red
    }
    Write-Host ""

    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "All tests completed successfully!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Cyan

} catch {
    Write-Host "✗ Test failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Response: $($_.Exception.Response | Out-String)" -ForegroundColor Red
}
