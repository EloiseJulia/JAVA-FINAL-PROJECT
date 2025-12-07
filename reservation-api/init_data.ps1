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
try {
    $loginRes = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -Body (@{email=$adminEmail; password=$adminPassword} | ConvertTo-Json) -ContentType "application/json"
    $token = $loginRes.token
    Write-Host "Admin logged in successfully."
} catch {
    Write-Error "Login failed: $_"
    exit 1
}

# 2. Define LA Restaurants
$restaurants = @(
    @{
        name = "Nobu Malibu"
        address = "22706 Pacific Coast Hwy, Malibu"
        phone = "310-317-9140"
        openingTime = "12:00:00"
        closingTime = "22:00:00"
        tables = @( @{name="Ocean View 1"; capacity=2}, @{name="Ocean View 2"; capacity=4}, @{name="Patio 1"; capacity=6} )
    },
    @{
        name = "In-N-Out Burger"
        address = "7009 Sunset Blvd, Hollywood"
        phone = "800-786-1000"
        openingTime = "10:30:00"
        closingTime = "01:00:00"
        tables = @( @{name="Booth 1"; capacity=4}, @{name="Booth 2"; capacity=4}, @{name="Outdoor 1"; capacity=2} )
    },
    @{
        name = "Bestia"
        address = "2121 E 7th Pl, Los Angeles"
        phone = "213-514-5724"
        openingTime = "17:00:00"
        closingTime = "23:00:00"
        tables = @( @{name="Main Dining 1"; capacity=4}, @{name="Main Dining 2"; capacity=2}, @{name="Counter"; capacity=1} )
    },
    @{
        name = "Roscoe's Chicken & Waffles"
        address = "1514 N Gower St, Hollywood"
        phone = "323-466-7453"
        openingTime = "08:00:00"
        closingTime = "22:00:00"
        tables = @( @{name="Table 5"; capacity=4}, @{name="Table 6"; capacity=6} )
    },
    @{
        name = "The Ivy"
        address = "113 N Robertson Blvd, Los Angeles"
        phone = "310-274-8303"
        openingTime = "09:00:00"
        closingTime = "22:00:00"
        tables = @( @{name="Garden 1"; capacity=2}, @{name="Garden 2"; capacity=4} )
    },
    @{
        name = "Tito's Tacos"
        address = "11222 Washington Pl, Culver City"
        phone = "310-391-5780"
        openingTime = "10:00:00"
        closingTime = "20:00:00"
        tables = @( @{name="Picnic Table 1"; capacity=6}, @{name="Picnic Table 2"; capacity=6} )
    }
)

# 3. Create Loop
foreach ($r in $restaurants) {
    try {
        Invoke-RestMethod -Uri "$baseUrl/api/restaurants" -Method Post -Body ($r | ConvertTo-Json -Depth 3) -ContentType "application/json" -Headers @{Authorization = "Bearer $token"}
        Write-Host "Created: $($r.name)"
    } catch {
        # Check if error is 409 (Conflict), ignore it. 
        # But since the API returns void/object on success, we just catch generic errors.
        Write-Host "Skipping $($r.name) (might already exist or error)"
    }
}