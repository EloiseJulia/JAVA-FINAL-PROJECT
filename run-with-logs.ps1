# Run Spring Boot application with full error logging
Set-Location $PSScriptRoot

Write-Host "Cleaning project..." -ForegroundColor Yellow
mvn clean

Write-Host "`nCompiling project..." -ForegroundColor Yellow
mvn compile 2>&1 | Tee-Object -FilePath compile-output.txt

if ($LASTEXITCODE -ne 0) {
    Write-Host "`nCompilation failed! Check compile-output.txt" -ForegroundColor Red
    Get-Content compile-output.txt | Select-Object -Last 50
    exit 1
}

Write-Host "`nStarting Spring Boot application..." -ForegroundColor Yellow
Write-Host "Full output will be saved to run-output.txt" -ForegroundColor Cyan
Write-Host ""

mvn spring-boot:run -X 2>&1 | Tee-Object -FilePath run-output.txt

