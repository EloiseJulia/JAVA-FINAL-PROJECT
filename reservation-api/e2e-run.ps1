$base = 'http://localhost:8080'
$results = @()
function add-step {
    param($name, $status, $data)
    $results += @{ step = $name; status = $status; data = $data }
    $results | ConvertTo-Json -Depth 10 | Out-File e2e-results.json -Encoding utf8
}

Write-Output "Starting E2E sequence against $base"

# helper to POST JSON
function post-json($uri, $body) {
    $json = $body | ConvertTo-Json -Depth 10
    return Invoke-RestMethod -Method Post -Uri $uri -Body $json -ContentType 'application/json' -ErrorAction Stop
}

# 1 create restaurant
try {
    $body = @{ name='Sunset Dine'; address='123 Ocean Ave'; phone='1234567890'; openingTime='12:00:00'; closingTime='22:00:00'; tables=@(@{tableNumber=1;capacity=2},@{tableNumber=2;capacity=4},@{tableNumber=3;capacity=6}) }
    $r = post-json "$base/api/restaurants" $body
    add-step 'create_restaurant' 'ok' $r
} catch { add-step 'create_restaurant' 'error' ($_.Exception.Message) }

# 2 list restaurants
try { $r = Invoke-RestMethod -Method Get -Uri "$base/api/restaurants" -ErrorAction Stop; add-step 'list_restaurants' 'ok' $r } catch { add-step 'list_restaurants' 'error' ($_.Exception.Message) }

# 3 get restaurant 1
try { $r = Invoke-RestMethod -Method Get -Uri "$base/api/restaurants/1" -ErrorAction Stop; add-step 'get_restaurant_1' 'ok' $r } catch { add-step 'get_restaurant_1' 'error' ($_.Exception.Message) }

# 4 availability
try { $r = Invoke-RestMethod -Method Get -Uri "$base/api/restaurants/1/availability?date=2030-01-01" -ErrorAction Stop; add-step 'availability_2030-01-01' 'ok' $r } catch { add-step 'availability_2030-01-01' 'error' ($_.Exception.Message) }

# 5 create customer Alice
try { $body = @{ name='Alice'; email='alice@example.com'; phone='18800001111' }; $r = post-json "$base/api/customers" $body; add-step 'create_customer_alice' 'ok' $r } catch { add-step 'create_customer_alice' 'error' ($_.Exception.Message) }

# 6 get customer 1
try { $r = Invoke-RestMethod -Method Get -Uri "$base/api/customers/1" -ErrorAction Stop; add-step 'get_customer_1' 'ok' $r } catch { add-step 'get_customer_1' 'error' ($_.Exception.Message) }

# 7 create reservation 1
try { $body = @{ tableId=1; customerId=1; date='2030-01-01'; time='12:00:00'; guests=2 }; $r = post-json "$base/api/reservations" $body; add-step 'create_reservation_1' 'ok' $r } catch { add-step 'create_reservation_1' 'error' ($_.Exception.Message) }

# 8 get reservation 1
try { $r = Invoke-RestMethod -Method Get -Uri "$base/api/reservations/1" -ErrorAction Stop; add-step 'get_reservation_1' 'ok' $r } catch { add-step 'get_reservation_1' 'error' ($_.Exception.Message) }

# 9 confirm reservation 1
try { $r = Invoke-RestMethod -Method Post -Uri "$base/api/reservations/1/confirm" -ErrorAction Stop; add-step 'confirm_reservation_1' 'ok' $r } catch { add-step 'confirm_reservation_1' 'error' ($_.Exception.Message) }

#10 complete reservation 1
try { $r = Invoke-RestMethod -Method Post -Uri "$base/api/reservations/1/complete" -ErrorAction Stop; add-step 'complete_reservation_1' 'ok' $r } catch { add-step 'complete_reservation_1' 'error' ($_.Exception.Message) }

#11 cancel reservation 1 (expected fail)
try { $r = Invoke-RestMethod -Method Post -Uri "$base/api/reservations/1/cancel" -ErrorAction Stop; add-step 'cancel_reservation_1' 'ok' $r } catch { add-step 'cancel_reservation_1' 'error' ($_.Exception.Message) }

#12 create reservation 2
try { $body = @{ tableId=2; customerId=1; date='2030-01-02'; time='14:00:00'; guests=3 }; $r = post-json "$base/api/reservations" $body; add-step 'create_reservation_2' 'ok' $r } catch { add-step 'create_reservation_2' 'error' ($_.Exception.Message) }

#13 cancel reservation 2
try { $r = Invoke-RestMethod -Method Post -Uri "$base/api/reservations/2/cancel" -ErrorAction Stop; add-step 'cancel_reservation_2' 'ok' $r } catch { add-step 'cancel_reservation_2' 'error' ($_.Exception.Message) }

#14 customer history
try { $r = Invoke-RestMethod -Method Get -Uri "$base/api/reservations/customer/1" -ErrorAction Stop; add-step 'customer_history_1' 'ok' $r } catch { add-step 'customer_history_1' 'error' ($_.Exception.Message) }

#15 double booking attempt
try { $body = @{ tableId=1; customerId=1; date='2030-01-01'; time='12:00:00'; guests=2 }; $r = post-json "$base/api/reservations" $body; add-step 'double_booking' 'ok' $r } catch { add-step 'double_booking' 'error' ($_.Exception.Message) }

#16 exceed capacity
try { $body = @{ tableId=1; customerId=1; date='2030-01-05'; time='14:00:00'; guests=5 }; $r = post-json "$base/api/reservations" $body; add-step 'exceed_capacity' 'ok' $r } catch { add-step 'exceed_capacity' 'error' ($_.Exception.Message) }

#17 past reservation
try { $body = @{ tableId=1; customerId=1; date='2020-01-01'; time='12:00:00'; guests=2 }; $r = post-json "$base/api/reservations" $body; add-step 'past_reservation' 'ok' $r } catch { add-step 'past_reservation' 'error' ($_.Exception.Message) }

#18 outside hours before
try { $body = @{ tableId=1; customerId=1; date='2030-01-01'; time='10:00:00'; guests=2 }; $r = post-json "$base/api/reservations" $body; add-step 'outside_hours_before' 'ok' $r } catch { add-step 'outside_hours_before' 'error' ($_.Exception.Message) }

#19 outside hours after
try { $body = @{ tableId=1; customerId=1; date='2030-01-01'; time='23:00:00'; guests=2 }; $r = post-json "$base/api/reservations" $body; add-step 'outside_hours_after' 'ok' $r } catch { add-step 'outside_hours_after' 'error' ($_.Exception.Message) }

#20 table not found
try { $body = @{ tableId=999; customerId=1; date='2030-01-01'; time='14:00:00'; guests=2 }; $r = post-json "$base/api/reservations" $body; add-step 'table_not_found' 'ok' $r } catch { add-step 'table_not_found' 'error' ($_.Exception.Message) }

#21 customer not found
try { $body = @{ tableId=1; customerId=999; date='2030-01-01'; time='16:00:00'; guests=2 }; $r = post-json "$base/api/reservations" $body; add-step 'customer_not_found' 'ok' $r } catch { add-step 'customer_not_found' 'error' ($_.Exception.Message) }

#22 invalid email
try { $body = @{ name='Bob'; email='invalid-email'; phone='18800002222' }; $r = post-json "$base/api/customers" $body; add-step 'invalid_email' 'ok' $r } catch { add-step 'invalid_email' 'error' ($_.Exception.Message) }

#23 missing fields
try { $body = @{ name=''; email='test@example.com' }; $r = post-json "$base/api/customers" $body; add-step 'missing_fields' 'ok' $r } catch { add-step 'missing_fields' 'error' ($_.Exception.Message) }

Write-Output 'E2E_SCRIPT_FINISHED'
$results | ConvertTo-Json -Depth 10 | Out-File e2e-results.json -Encoding utf8
