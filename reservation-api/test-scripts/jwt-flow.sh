#!/usr/bin/env bash
set -euo pipefail

# Register
curl -s -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d '{"email":"jwtuser@example.com","password":"jwtpass123"}' | jq .

# Login and extract token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"email":"jwtuser@example.com","password":"jwtpass123"}' | jq -r '.token.accessToken')
echo "Token: $TOKEN"

# Create customer (maps by email)
curl -s -X POST http://localhost:8080/api/customers -H "Content-Type: application/json" -d '{"name":"JWT User","email":"jwtuser@example.com","phoneNumber":"+15550100999"}' | jq .

# Create restaurant
curl -s -X POST http://localhost:8080/api/restaurants -H "Content-Type: application/json" -d '{"name":"JWT Test Bistro","address":"456 Token Ave","phoneNumber":"+15550200999","description":"JWT test restaurant"}' | jq .

# Add table
curl -s -X POST http://localhost:8080/api/restaurants/1/tables -H "Content-Type: application/json" -d '{"tableNumber":"T2","capacity":4}' | jq .

# Create reservation using token
curl -s -X POST http://localhost:8080/api/reservations -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" -d '{"restaurantId":1,"startTime":"2025-12-07 21:00:00","endTime":"2025-12-07 22:30:00","numberOfGuests":2,"specialRequests":"JWT window seat"}' | jq .
