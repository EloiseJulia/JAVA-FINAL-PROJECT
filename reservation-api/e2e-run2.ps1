$base='http://localhost:8080'
$results = @()
function saveNow(){
    $results | ConvertTo-Json -Depth 10 | Set-Content -Path e2e-results.json -Encoding UTF8
}

function add {
    param($step, $status, $payload)
    $results += @{ step=$step; status=$status; payload=$payload }
    saveNow
}

Write-Output "E2E start against $base"

# helper
function doPost($uri,$body){
    $json = $body | ConvertTo-Json -Depth 10
    return Invoke-RestMethod -Method Post -Uri $uri -Body $json -ContentType 'application/json' -ErrorAction Stop
}

# sequence
$steps = @(
    @{name='create_restaurant'; action={ doPost("$base/api/restaurants", @{ name='Sunset Dine'; address='123 Ocean Ave'; phone='1234567890'; openingTime='12:00:00'; closingTime='22:00:00'; tables=@(@{tableNumber=1;capacity=2},@{tableNumber=2;capacity=4},@{tableNumber=3;capacity=6}) }) }},
    @{name='list_restaurants'; action={ Invoke-RestMethod -Method Get -Uri "$base/api/restaurants" -ErrorAction Stop }},
    @{name='get_restaurant_1'; action={ Invoke-RestMethod -Method Get -Uri "$base/api/restaurants/1" -ErrorAction Stop }},
    @{name='availability_2030-01-01'; action={ Invoke-RestMethod -Method Get -Uri "$base/api/restaurants/1/availability?date=2030-01-01" -ErrorAction Stop }},
    @{name='create_customer_alice'; action={ doPost("$base/api/customers", @{ name='Alice'; email='alice@example.com'; phone='18800001111' }) }},
    @{name='get_customer_1'; action={ Invoke-RestMethod -Method Get -Uri "$base/api/customers/1" -ErrorAction Stop }},
    @{name='create_reservation_1'; action={ doPost("$base/api/reservations", @{ tableId=1; customerId=1; date='2030-01-01'; time='12:00:00'; guests=2 }) }},
    @{name='get_reservation_1'; action={ Invoke-RestMethod -Method Get -Uri "$base/api/reservations/1" -ErrorAction Stop }},
    @{name='confirm_reservation_1'; action={ Invoke-RestMethod -Method Post -Uri "$base/api/reservations/1/confirm" -ErrorAction Stop }},
    @{name='complete_reservation_1'; action={ Invoke-RestMethod -Method Post -Uri "$base/api/reservations/1/complete" -ErrorAction Stop }},
    @{name='cancel_reservation_1'; action={ Invoke-RestMethod -Method Post -Uri "$base/api/reservations/1/cancel" -ErrorAction Stop }},
    @{name='create_reservation_2'; action={ doPost("$base/api/reservations", @{ tableId=2; customerId=1; date='2030-01-02'; time='14:00:00'; guests=3 }) }},
    @{name='cancel_reservation_2'; action={ Invoke-RestMethod -Method Post -Uri "$base/api/reservations/2/cancel" -ErrorAction Stop }},
    @{name='customer_history_1'; action={ Invoke-RestMethod -Method Get -Uri "$base/api/reservations/customer/1" -ErrorAction Stop }},
    @{name='double_booking'; action={ doPost("$base/api/reservations", @{ tableId=1; customerId=1; date='2030-01-01'; time='12:00:00'; guests=2 }) }},
    @{name='exceed_capacity'; action={ doPost("$base/api/reservations", @{ tableId=1; customerId=1; date='2030-01-05'; time='14:00:00'; guests=5 }) }},
    @{name='past_reservation'; action={ doPost("$base/api/reservations", @{ tableId=1; customerId=1; date='2020-01-01'; time='12:00:00'; guests=2 }) }},
    @{name='outside_hours_before'; action={ doPost("$base/api/reservations", @{ tableId=1; customerId=1; date='2030-01-01'; time='10:00:00'; guests=2 }) }},
    @{name='outside_hours_after'; action={ doPost("$base/api/reservations", @{ tableId=1; customerId=1; date='2030-01-01'; time='23:00:00'; guests=2 }) }},
    @{name='table_not_found'; action={ doPost("$base/api/reservations", @{ tableId=999; customerId=1; date='2030-01-01'; time='14:00:00'; guests=2 }) }},
    @{name='customer_not_found'; action={ doPost("$base/api/reservations", @{ tableId=1; customerId=999; date='2030-01-01'; time='16:00:00'; guests=2 }) }},
    @{name='invalid_email'; action={ doPost("$base/api/customers", @{ name='Bob'; email='invalid-email'; phone='18800002222' }) }},
    @{name='missing_fields'; action={ doPost("$base/api/customers", @{ name=''; email='test@example.com' }) }}
)

foreach($s in $steps){
    Start-Sleep -Milliseconds 300
    try{
        $resp = & $s.action
        add $s.name 'ok' $resp
        Write-Output "$($s.name) OK"
    } catch {
        $err = $_.Exception.Message
        add $s.name 'error' $err
        Write-Output "$($s.name) ERROR: $err"
    }
}

Write-Output 'E2E complete'
$results | ConvertTo-Json -Depth 10 | Set-Content -Path e2e-results.json -Encoding UTF8
Write-Output 'Saved e2e-results.json'