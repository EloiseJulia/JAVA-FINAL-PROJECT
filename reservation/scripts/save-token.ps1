# Usage:
#   .\scripts\save-token.ps1 -Username apiuser1 -Password Password123! -BaseUrl http://localhost:8090 -HttpFile api-tests.http
# Purpose: call login to get a token and update the first "@token =" line in api-tests.http (insert if missing).

param(
    [string]$Username = "apiuser1",
    [string]$Password = "Password123!",
    [string]$BaseUrl = "http://localhost:8090",
    [string]$HttpFile = "api-tests.http"
)

$ErrorActionPreference = "Stop"

# Ensure user exists (ignore 409 if already registered)
$registerBody = @{ username = $Username; email = "$Username@example.com"; password = $Password } | ConvertTo-Json -Depth 5
try {
    Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/auth/register" -ContentType "application/json" -Body $registerBody -TimeoutSec 10 | Out-Null
} catch {
    # 409 is expected if user already exists; rethrow other errors
    if (-not $_.Exception.Response -or $_.Exception.Response.StatusCode.value__ -ne 409) { throw }
}

# Login and get token
$loginBody = @{ username = $Username; password = $Password } | ConvertTo-Json -Depth 5
$loginResp = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/auth/login" -ContentType "application/json" -Body $loginBody -TimeoutSec 10
if (-not $loginResp.token) {
    throw "Login response missing token. Actual response: $($loginResp | ConvertTo-Json -Depth 5)"
}
$token = $loginResp.token

# Locate http file
$httpPath = Resolve-Path $HttpFile
$lines = Get-Content $httpPath
$updated = $false

# Replace/insert @token line
$lines = $lines | ForEach-Object {
    if ($_ -match '^\s*@token\s*=') {
        $updated = $true
        "@token = $token"
    } else {
        $_
    }
}

if (-not $updated) {
    $lines = @("@token = $token") + $lines
}

$lines | Set-Content $httpPath -Encoding UTF8
Write-Output "Updated @token in $httpPath"
