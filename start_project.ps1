# 一键启动脚本 (Windows PowerShell)

Write-Host "🚀 Starting Reservation System..." -ForegroundColor Cyan

# 0. Pre-flight Cleanup (Kill previous instances if running)
# This is a simple attempt to free up resources. 
# If ports are occupied by other apps, this might not be enough, but it helps.
Write-Host "--> Checking for existing processes..." -ForegroundColor Gray
Get-Process -Name "java", "node" -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -eq "" } | Stop-Process -Force -ErrorAction SilentlyContinue

# 1. Reset Database (Ensure clean state: 3 restaurants, no duplicates)
$dbPath = "reservation-api/data"
if (Test-Path $dbPath) {
    Write-Host "--> Resetting Database (Deleting old data)..." -ForegroundColor Magenta
    try {
        Remove-Item -Path $dbPath -Recurse -Force -ErrorAction Stop
    } catch {
        Write-Host "Warning: Could not delete database folder. Is the backend still running?" -ForegroundColor Red
    }
}

# 2. Start Backend
Write-Host "--> Starting Backend (Spring Boot)..." -ForegroundColor Yellow
$backendProcess = Start-Process -FilePath "mvn.cmd" -ArgumentList "spring-boot:run" -WorkingDirectory "reservation-api" -PassThru -NoNewWindow

# 3. Wait for Backend to be ready & Run Seed Data
Write-Host "--> Waiting for Backend to Initialize..." -ForegroundColor Gray
# We use the seed script to wait, as it has a built-in check loop
Write-Host "--> Seeding Data (Creating Restaurants)..." -ForegroundColor Yellow
try {
    # Run init_data.ps1. It waits for port 8080 then creates data.
    & "./reservation-api/init_data.ps1"
} catch {
    Write-Host "Error seeding data. Backend might not have started correctly." -ForegroundColor Red
}

# 4. Start Frontend
Write-Host "--> Starting Frontend (Vue)..." -ForegroundColor Yellow
$frontendProcess = Start-Process -FilePath "npm.cmd" -ArgumentList "run", "dev" -WorkingDirectory "reservation-frontend" -PassThru -NoNewWindow

# 5. Open Browser
Write-Host "--> Opening Browser..." -ForegroundColor Green
Start-Process "http://localhost:5173"

# 6. Keep running
Write-Host "`n✅ System is RUNNING!" -ForegroundColor Green
Write-Host "Backend: http://localhost:8080"
Write-Host "Frontend: http://localhost:5173"
Write-Host "Admin:   admin@example.com / admin123"
Write-Host "`n[PRESS ENTER TO STOP SERVERS AND EXIT]" -ForegroundColor Red

Read-Host

# 7. Final Cleanup
Write-Host "Stopping Backend..."
Stop-Process -Id $backendProcess.Id -Force -ErrorAction SilentlyContinue

Write-Host "Stopping Frontend..."
Stop-Process -Id $frontendProcess.Id -Force -ErrorAction SilentlyContinue

Write-Host "Bye! 👋"