# Base URL
$baseUrl = "http://localhost:8080"
$adminEmail = "admin@example.com"
$adminPassword = "admin123"

# Function to wait for app
function Wait-ForApp {
    Write-Host "Waiting for backend..."
    for ($i=0; $i -lt 30; $i++) {
        try {
            $response = Invoke-WebRequest -Uri "$baseUrl/swagger-ui.html" -Method Head -ErrorAction Stop
            if ($response.StatusCode -eq 200) { return }
        } catch { Start-Sleep -Seconds 2 }
    }
    throw "Backend failed to start."
}

Wait-ForApp

# 1. Login Admin
Write-Host "Logging in Admin..."
$loginRes = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -Body (@{email=$adminEmail; password=$adminPassword} | ConvertTo-Json) -ContentType "application/json"
$token = $loginRes.token

# 2. Define Restaurants
$restaurants = @(
    @{
        name = "Sushi Zen"
        address = "101 Sakura Way"
        phone = "555-0101"
        openingTime = "11:00:00"
        closingTime = "23:00:00"
        tables = @( @{name="Bar 1"; capacity=1}, @{name="Table A"; capacity=4} )
    },
    @{
        name = "Burger House"
        address = "202 Meat St"
        phone = "555-0202"
        openingTime = "10:00:00"
        closingTime = "22:00:00"
        tables = @( @{name="Booth 1"; capacity=4}, @{name="Booth 2"; capacity=6} )
    },
    @{
        name = "Dragon Wok"
        address = "303 Dim Sum Rd"
        phone = "555-0303"
        openingTime = "11:00:00"
        closingTime = "22:00:00"
        tables = @( @{name="Round 1"; capacity=8}, @{name="Square 1"; capacity=4} )
    }
)

# 3. Create Loop
foreach ($r in $restaurants) {
    try {
        Invoke-RestMethod -Uri "$baseUrl/api/restaurants" -Method Post -Body ($r | ConvertTo-Json -Depth 3) -ContentType "application/json" -Headers @{Authorization = "Bearer $token"}
        Write-Host "Created: $($r.name)"
    } catch {
        Write-Host "Skipping $($r.name) (might already exist or error)"
    }
}
