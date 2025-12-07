# Spring Boot Application Startup Script
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Restaurant Reservation API" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Change to project directory
Set-Location $PSScriptRoot

# Clean and compile
Write-Host "Cleaning and compiling project..." -ForegroundColor Yellow
mvn clean compile

if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed!" -ForegroundColor Red
    exit 1
}

# Start the application
Write-Host ""
Write-Host "Starting Spring Boot application..." -ForegroundColor Yellow
Write-Host "Application will be available at:" -ForegroundColor Green
Write-Host "  - API Base URL: http://localhost:8080" -ForegroundColor Green
Write-Host "  - Swagger UI: http://localhost:8080/swagger-ui.html" -ForegroundColor Green
Write-Host "  - H2 Console: http://localhost:8080/h2-console" -ForegroundColor Green
Write-Host ""
Write-Host "Press Ctrl+C to stop the application" -ForegroundColor Yellow
Write-Host ""

mvn spring-boot:run

