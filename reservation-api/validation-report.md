# Validation Report

Executed on: 12/03/2025 20:01:34

[1] Status: 200
{"id":1,"name":"Alice","email":"alice@example.com","phone":null}

[2] Status: 200
{"id":2,"name":"Bob","email":"bob@example.com","phone":null}

[3] Status: 200
{"id":1,"name":"Ocean View","address":"123 Beach Rd","phone":"+123456789","openTime":"12:00:00","closeTime":"22:00:00","tables":[]}

[4] Status: 200
[]

[5] Status: 200
[]

[6] Status: 200
{"id":1,"tableNumber":1,"name":"Table 1","capacity":4}

[7] Status: 200
{"id":2,"tableNumber":2,"name":"Table 2","capacity":2}

[8] Status: 201
{"id":1,"table":{"id":1,"tableNumber":1,"name":"Table 1","capacity":4},"customer":{"id":1,"name":"Alice","email":"alice@example.com","phone":null},"reservationTime":"2025-12-04T14:00:00","guests":2,"status":"PENDING"}

[9] Status: 409
{"error":"Conflict","message":"table already booked","status":409}

[10] Status: 201
{"id":2,"table":{"id":2,"tableNumber":2,"name":"Table 2","capacity":2},"customer":{"id":1,"name":"Alice","email":"alice@example.com","phone":null},"reservationTime":"2025-12-04T14:00:00","guests":2,"status":"PENDING"}

[11] Status: 409
{"error":"Conflict","message":"capacity exceeded","status":409}

[12] Status: 200
{"id":1,"table":{"id":1,"tableNumber":1,"name":"Table 1","capacity":4},"customer":{"id":1,"name":"Alice","email":"alice@example.com","phone":null},"reservationTime":"2025-12-04T14:00:00","guests":2,"status":"CANCELLED"}

[13] Status: 409
{"error":"Conflict","message":"only pending can be confirmed","status":409}

[14] Status: 409
{"error":"Conflict","message":"only confirmed can be completed","status":409}

[15] Status: 200
[{"id":1,"table":{"id":1,"tableNumber":1,"name":"Table 1","capacity":4},"customer":{"id":1,"name":"Alice","email":"alice@example.com","phone":null},"reservationTime":"2025-12-04T14:00:00","guests":2,"status":"CANCELLED"},{"id":2,"table":{"id":2,"tableNumber":2,"name":"Table 2","capacity":2},"customer":{"id":1,"name":"Alice","email":"alice@example.com","phone":null},"reservationTime":"2025-12-04T14:00:00","guests":2,"status":"PENDING"}]

[16] Status: 409
{"error":"Conflict","message":"past time not allowed","status":409}

[17] Status: 201
{"id":3,"table":{"id":1,"tableNumber":1,"name":"Table 1","capacity":4},"customer":{"id":1,"name":"Alice","email":"alice@example.com","phone":null},"reservationTime":"2025-12-03T23:00:00","guests":2,"status":"PENDING"}

[18] Status: 400
{"error":"Bad Request","message":"reservationTime: 不能为null","status":400}

[19] Status: 200
{"id":1,"table":{"id":1,"tableNumber":1,"name":"Table 1","capacity":4},"customer":{"id":1,"name":"Alice","email":"alice@example.com","phone":null},"reservationTime":"2025-12-04T14:00:00","guests":2,"status":"CANCELLED"}

[20] Status: 200
{"id":1,"table":{"id":1,"tableNumber":1,"name":"Table 1","capacity":4},"customer":{"id":1,"name":"Alice","email":"alice@example.com","phone":null},"reservationTime":"2025-12-04T14:00:00","guests":2,"status":"CANCELLED"}

[21] Status: 500
{"error":"Internal Server Error","message":"Unexpected error","status":500}

