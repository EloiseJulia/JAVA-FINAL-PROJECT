$base = 'http://localhost:8080'
$results = @()
function save(){ $results | ConvertTo-Json -Depth 10 | Set-Content -Path e2e-results.json -Encoding UTF8 }
function add($step,$status,$data){ $results += @{ step=$step; status=$status; data=$data }; save }
function postJson($uri,$body){ $json = $body | ConvertTo-Json -Depth 10; return Invoke-RestMethod -Method Post -Uri $uri -Body $json -ContentType 'application/json' -ErrorAction Stop }

Write-Output "E2E (linear) start against $base"

# 1 create restaurant
try{ $r = postJson ("$base/api/restaurants") @{ name='Sunset Dine'; address='123 Ocean Ave'; phone='1234567890'; openingTime='12:00:00'; closingTime='22:00:00'; tables=@(@{tableNumber=1;capacity=2},@{tableNumber=2;capacity=4},@{tableNumber=3;capacity=6}) }; add 'create_restaurant' 'ok' $r } catch { add 'create_restaurant' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

# 2 list restaurants
try{ $r = Invoke-RestMethod -Method Get -Uri "$base/api/restaurants" -ErrorAction Stop; add 'list_restaurants' 'ok' $r } catch { add 'list_restaurants' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

# 3 get restaurant 1
try{ $r = Invoke-RestMethod -Method Get -Uri "$base/api/restaurants/1" -ErrorAction Stop; add 'get_restaurant_1' 'ok' $r } catch { add 'get_restaurant_1' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

# 4 availability
try{ $r = Invoke-RestMethod -Method Get -Uri "$base/api/restaurants/1/availability?date=2030-01-01" -ErrorAction Stop; add 'availability_2030-01-01' 'ok' $r } catch { add 'availability_2030-01-01' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

# 5 create customer Alice
try{ $r = postJson ("$base/api/customers") @{ name='Alice'; email='alice@example.com'; phone='18800001111' }; add 'create_customer_alice' 'ok' $r } catch { add 'create_customer_alice' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

# 6 get customer 1
try{ $r = Invoke-RestMethod -Method Get -Uri "$base/api/customers/1" -ErrorAction Stop; add 'get_customer_1' 'ok' $r } catch { add 'get_customer_1' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

# 7 create reservation 1
try{ $r = postJson ("$base/api/reservations") @{ tableId=1; customerId=1; date='2030-01-01'; time='12:00:00'; guests=2 }; add 'create_reservation_1' 'ok' $r } catch { add 'create_reservation_1' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

# 8 get reservation 1
try{ $r = Invoke-RestMethod -Method Get -Uri "$base/api/reservations/1" -ErrorAction Stop; add 'get_reservation_1' 'ok' $r } catch { add 'get_reservation_1' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

# 9 confirm reservation 1
try{ $r = Invoke-RestMethod -Method Post -Uri "$base/api/reservations/1/confirm" -ErrorAction Stop; add 'confirm_reservation_1' 'ok' $r } catch { add 'confirm_reservation_1' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#10 complete reservation 1
try{ $r = Invoke-RestMethod -Method Post -Uri "$base/api/reservations/1/complete" -ErrorAction Stop; add 'complete_reservation_1' 'ok' $r } catch { add 'complete_reservation_1' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#11 cancel reservation 1
try{ $r = Invoke-RestMethod -Method Post -Uri "$base/api/reservations/1/cancel" -ErrorAction Stop; add 'cancel_reservation_1' 'ok' $r } catch { add 'cancel_reservation_1' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#12 create reservation 2
try{ $r = postJson ("$base/api/reservations") @{ tableId=2; customerId=1; date='2030-01-02'; time='14:00:00'; guests=3 }; add 'create_reservation_2' 'ok' $r } catch { add 'create_reservation_2' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#13 cancel reservation 2
try{ $r = Invoke-RestMethod -Method Post -Uri "$base/api/reservations/2/cancel" -ErrorAction Stop; add 'cancel_reservation_2' 'ok' $r } catch { add 'cancel_reservation_2' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#14 customer history
try{ $r = Invoke-RestMethod -Method Get -Uri "$base/api/reservations/customer/1" -ErrorAction Stop; add 'customer_history_1' 'ok' $r } catch { add 'customer_history_1' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#15 double booking
try{ $r = postJson ("$base/api/reservations") @{ tableId=1; customerId=1; date='2030-01-01'; time='12:00:00'; guests=2 }; add 'double_booking' 'ok' $r } catch { add 'double_booking' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#16 exceed capacity
try{ $r = postJson ("$base/api/reservations") @{ tableId=1; customerId=1; date='2030-01-05'; time='14:00:00'; guests=5 }; add 'exceed_capacity' 'ok' $r } catch { add 'exceed_capacity' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#17 past reservation
try{ $r = postJson ("$base/api/reservations") @{ tableId=1; customerId=1; date='2020-01-01'; time='12:00:00'; guests=2 }; add 'past_reservation' 'ok' $r } catch { add 'past_reservation' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#18 outside hours before
try{ $r = postJson ("$base/api/reservations") @{ tableId=1; customerId=1; date='2030-01-01'; time='10:00:00'; guests=2 }; add 'outside_hours_before' 'ok' $r } catch { add 'outside_hours_before' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#19 outside hours after
try{ $r = postJson ("$base/api/reservations") @{ tableId=1; customerId=1; date='2030-01-01'; time='23:00:00'; guests=2 }; add 'outside_hours_after' 'ok' $r } catch { add 'outside_hours_after' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#20 table not found
try{ $r = postJson ("$base/api/reservations") @{ tableId=999; customerId=1; date='2030-01-01'; time='14:00:00'; guests=2 }; add 'table_not_found' 'ok' $r } catch { add 'table_not_found' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#21 customer not found
try{ $r = postJson ("$base/api/reservations") @{ tableId=1; customerId=999; date='2030-01-01'; time='16:00:00'; guests=2 }; add 'customer_not_found' 'ok' $r } catch { add 'customer_not_found' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#22 invalid email
try{ $r = postJson ("$base/api/customers") @{ name='Bob'; email='invalid-email'; phone='18800002222' }; add 'invalid_email' 'ok' $r } catch { add 'invalid_email' 'error' $_.Exception.Message }
Start-Sleep -Milliseconds 300

#23 missing fields
try{ $r = postJson ("$base/api/customers") @{ name=''; email='test@example.com' }; add 'missing_fields' 'ok' $r } catch { add 'missing_fields' 'error' $_.Exception.Message }

Write-Output 'E2E linear finished'
$results | ConvertTo-Json -Depth 10 | Set-Content -Path e2e-results.json -Encoding UTF8
Write-Output 'saved e2e-results.json'