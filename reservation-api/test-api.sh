#!/bin/bash

# Restaurant Reservation API - Complete Test Script
# Usage: ./test-api.sh
# Note: This script should be run from the reservation-api directory
# Make sure the application is running: cd reservation-api && mvn spring-boot:run

set -e

BASE_URL="http://localhost:8080/api"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "=========================================="
echo "Restaurant Reservation API - Complete Test Script"
echo "=========================================="
echo ""

# Check if application is running
echo "Checking application status..."
if ! curl -s "$BASE_URL/restaurants" > /dev/null 2>&1; then
    echo -e "${RED}❌ Error: Application is not running!${NC}"
    echo "Please start the application first:"
    echo "  cd reservation-api"
    echo "  mvn spring-boot:run"
    exit 1
fi
echo -e "${GREEN}✅ Application is running${NC}"
echo ""

# Counters
SUCCESS_COUNT=0
FAIL_COUNT=0

# Test function
test_request() {
    local test_name=$1
    local method=$2
    local url=$3
    local headers=$4
    local data=$5
    local expected_status=${6:-200}
    
    echo -n "Test: $test_name ... "
    
    if [ -z "$data" ]; then
        if [ -z "$headers" ]; then
            if [ "$method" = "GET" ] || [ -z "$method" ]; then
                response=$(curl -s -w "\n%{http_code}" "$url")
            else
                response=$(curl -s -w "\n%{http_code}" -X "$method" "$url")
            fi
        else
            if [ "$method" = "GET" ] || [ -z "$method" ]; then
                response=$(curl -s -w "\n%{http_code}" -H "$headers" "$url")
            else
                response=$(curl -s -w "\n%{http_code}" -X "$method" -H "$headers" "$url")
            fi
        fi
    else
        if [ -z "$headers" ]; then
            response=$(curl -s -w "\n%{http_code}" -X "$method" -H "Content-Type: application/json" -d "$data" "$url")
        else
            response=$(curl -s -w "\n%{http_code}" -X "$method" -H "Content-Type: application/json" -H "$headers" -d "$data" "$url")
        fi
    fi
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$http_code" -eq "$expected_status" ]; then
        echo -e "${GREEN}✅ Pass (HTTP $http_code)${NC}"
        SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
        echo "$body" | python3 -m json.tool 2>/dev/null | head -10 || echo "$body" | head -5
    else
        echo -e "${RED}❌ Fail (Expected HTTP $expected_status, Actual HTTP $http_code)${NC}"
        FAIL_COUNT=$((FAIL_COUNT + 1))
        echo "$body" | head -3
    fi
    echo ""
}

# ========== Step 1: Authentication Tests ==========
echo "========== Step 1: Authentication Tests =========="

# User registration - Use timestamp to ensure uniqueness
TIMESTAMP=$(date +%s)
test_request "User Registration" POST "$BASE_URL/auth/register" "" "{\"username\":\"apitestuser$TIMESTAMP\",\"email\":\"apitest$TIMESTAMP@example.com\",\"password\":\"password123\"}" 201

# User login
echo -n "Test: User Login ... "
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}')
TOKEN=$(echo "$LOGIN_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['token'])" 2>/dev/null)

if [ -n "$TOKEN" ]; then
    echo -e "${GREEN}✅ Login successful${NC}"
    echo "Token: ${TOKEN:0:50}..."
    SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
else
    echo -e "${RED}❌ Login failed${NC}"
    FAIL_COUNT=$((FAIL_COUNT + 1))
    exit 1
fi
echo ""

AUTH_HEADER="Authorization: Bearer $TOKEN"

# ========== Step 2: Customer Management Tests ==========
echo "========== Step 2: Customer Management Tests =========="

# Create customer - Use timestamp to ensure uniqueness
TIMESTAMP=$(date +%s)
test_request "Create Customer" POST "$BASE_URL/customers" "" "{\"name\":\"API Test Customer\",\"email\":\"apicustomer$TIMESTAMP@example.com\",\"phone\":\"+1234567890\"}" 201

# Get customer ID
CUSTOMER_RESPONSE=$(curl -s -X POST "$BASE_URL/customers" \
    -H "Content-Type: application/json" \
    -d "{\"name\":\"Test Customer for Reservations\",\"email\":\"testres$TIMESTAMP@example.com\",\"phone\":\"+1987654321\"}")
CUSTOMER_ID=$(echo "$CUSTOMER_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['id'])" 2>/dev/null)

if [ -n "$CUSTOMER_ID" ]; then
    echo -e "${GREEN}✅ Test customer created successfully, ID: $CUSTOMER_ID${NC}"
    SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
else
    echo -e "${RED}❌ Failed to create customer${NC}"
    FAIL_COUNT=$((FAIL_COUNT + 1))
    CUSTOMER_ID=1
fi
echo ""

# Get customer information
test_request "Get Customer Information" GET "$BASE_URL/customers/$CUSTOMER_ID" "" "" 200

# Test duplicate customer (should fail)
TIMESTAMP=$(date +%s)
CUSTOMER_EMAIL=$(echo "$CUSTOMER_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['email'])" 2>/dev/null)
if [ -n "$CUSTOMER_EMAIL" ]; then
    test_request "Create Duplicate Customer (should fail)" POST "$BASE_URL/customers" "" "{\"name\":\"Duplicate\",\"email\":\"$CUSTOMER_EMAIL\",\"phone\":\"+1987654321\"}" 409
fi

# ========== Step 3: Restaurant Management Tests ==========
echo "========== Step 3: Restaurant Management Tests =========="

test_request "Get All Restaurants" GET "$BASE_URL/restaurants" "" "" 200
test_request "Get Restaurant Details" GET "$BASE_URL/restaurants/1" "" "" 200
test_request "Get Restaurant Tables" GET "$BASE_URL/restaurants/1/tables" "" "" 200

# Check restaurant availability
AVAILABILITY_DATE=$(date -u -v+1d +"%Y-%m-%d" 2>/dev/null || date -d "+1 day" +"%Y-%m-%d" 2>/dev/null || echo "2025-12-20")
test_request "Check Restaurant Availability" GET "$BASE_URL/restaurants/1/availability?date=$AVAILABILITY_DATE" "" "" 200

# Test creating restaurant (requires Admin permission)
test_request "Create Restaurant (Admin Permission)" POST "$BASE_URL/restaurants" "$AUTH_HEADER" '{"name":"Test Restaurant","address":"123 Test St","phone":"+1111111111","openingTime":"10:00:00","closingTime":"22:00:00"}' 201

# ========== Step 4: Reservation Management Tests - Success Scenarios ==========
echo "========== Step 4: Reservation Management Tests - Success Scenarios =========="

# Create reservation
FUTURE_DATE=$(date -u -v+1d +"%Y-%m-%d" 2>/dev/null || date -d "+1 day" +"%Y-%m-%d" 2>/dev/null || echo "2025-12-20")
RESERVATION_TIME="${FUTURE_DATE}T14:00:00"

test_request "Create Reservation" POST "$BASE_URL/reservations" "$AUTH_HEADER" "{\"restaurantId\":1,\"reservationDateTime\":\"$RESERVATION_TIME\",\"numberOfGuests\":2,\"customerId\":$CUSTOMER_ID}" 201

# Get reservation ID
RESERVATION_RESPONSE=$(curl -s -X POST "$BASE_URL/reservations" \
    -H "Content-Type: application/json" \
    -H "$AUTH_HEADER" \
    -d "{\"restaurantId\":1,\"reservationDateTime\":\"${FUTURE_DATE}T16:00:00\",\"numberOfGuests\":2,\"customerId\":$CUSTOMER_ID}")
RESERVATION_ID=$(echo "$RESERVATION_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['id'])" 2>/dev/null)

if [ -n "$RESERVATION_ID" ]; then
    echo -e "${GREEN}✅ Test reservation created successfully, ID: $RESERVATION_ID${NC}"
    SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
else
    echo -e "${YELLOW}⚠️  Unable to get reservation ID, using default ID: 1${NC}"
    RESERVATION_ID=1
fi
echo ""

# Get reservation details
test_request "Get Reservation Details" GET "$BASE_URL/reservations/$RESERVATION_ID" "$AUTH_HEADER" "" 200

# Get customer reservation history
test_request "Get Customer Reservation History" GET "$BASE_URL/reservations/customers/$CUSTOMER_ID" "$AUTH_HEADER" "" 200

# ========== Step 5: Reservation Management Tests - Error Scenarios ==========
echo "========== Step 5: Reservation Management Tests - Error Scenarios =========="

# Test past date
test_request "Reserve Past Date (should fail)" POST "$BASE_URL/reservations" "$AUTH_HEADER" '{"restaurantId":1,"reservationDateTime":"2020-01-01T12:00:00","numberOfGuests":2,"customerId":'$CUSTOMER_ID'}' 400

# Test exceeding capacity
test_request "Exceed Table Capacity (should fail)" POST "$BASE_URL/reservations" "$AUTH_HEADER" "{\"restaurantId\":1,\"reservationDateTime\":\"${FUTURE_DATE}T18:00:00\",\"numberOfGuests\":10,\"customerId\":$CUSTOMER_ID}" 400

# Test outside operating hours
test_request "Reserve Outside Operating Hours (should fail)" POST "$BASE_URL/reservations" "$AUTH_HEADER" "{\"restaurantId\":1,\"reservationDateTime\":\"${FUTURE_DATE}T23:00:00\",\"numberOfGuests\":2,\"customerId\":$CUSTOMER_ID}" 400

# Test double booking - Create a reservation first, get tableId, then try to create another reservation at the same table and time
DOUBLE_BOOK_RESERVATION_RESPONSE=$(curl -s -X POST "$BASE_URL/reservations" \
    -H "Content-Type: application/json" \
    -H "$AUTH_HEADER" \
    -d "{\"restaurantId\":1,\"reservationDateTime\":\"${FUTURE_DATE}T19:00:00\",\"numberOfGuests\":2,\"customerId\":$CUSTOMER_ID}")
DOUBLE_BOOK_TABLE_ID=$(echo "$DOUBLE_BOOK_RESERVATION_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['tableId'])" 2>/dev/null)
DOUBLE_BOOK_TIME="${FUTURE_DATE}T19:00:00"

if [ -n "$DOUBLE_BOOK_TABLE_ID" ]; then
    # Now try to create another reservation at the same table and time (should conflict)
    # Note: Since the system automatically assigns, we need to test conflicts through API availability checks
    # Or directly test booking the same time on a table that already has a reservation
    echo -n "Test: Double Booking Test (same table same time) ... "
    DOUBLE_BOOK_RESULT=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/reservations" \
        -H "Content-Type: application/json" \
        -H "$AUTH_HEADER" \
        -d "{\"restaurantId\":1,\"reservationDateTime\":\"$DOUBLE_BOOK_TIME\",\"numberOfGuests\":2,\"customerId\":$CUSTOMER_ID}")
    DOUBLE_BOOK_HTTP_CODE=$(echo "$DOUBLE_BOOK_RESULT" | tail -n1)
    DOUBLE_BOOK_BODY=$(echo "$DOUBLE_BOOK_RESULT" | sed '$d')
    
    # If the system assigns another table (201), or conflicts (409), both are acceptable behaviors
    # But the real conflict test should be 409
    if [ "$DOUBLE_BOOK_HTTP_CODE" -eq 409 ]; then
        echo -e "${GREEN}✅ Pass (HTTP 409 - Conflict)${NC}"
        SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
    elif [ "$DOUBLE_BOOK_HTTP_CODE" -eq 201 ]; then
        # System intelligently assigned another table, check if it's a different table
        NEW_TABLE_ID=$(echo "$DOUBLE_BOOK_BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['tableId'])" 2>/dev/null)
        if [ "$NEW_TABLE_ID" != "$DOUBLE_BOOK_TABLE_ID" ]; then
            echo -e "${GREEN}✅ Pass (HTTP 201 - System intelligently assigned another table)${NC}"
            SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
        else
            echo -e "${RED}❌ Fail (Expected conflict, but assigned same table)${NC}"
            FAIL_COUNT=$((FAIL_COUNT + 1))
        fi
    else
        echo -e "${RED}❌ Fail (Expected HTTP 409 or 201, Actual HTTP $DOUBLE_BOOK_HTTP_CODE)${NC}"
        FAIL_COUNT=$((FAIL_COUNT + 1))
    fi
    echo ""
else
    echo -e "${YELLOW}⚠️  Unable to test double booking (failed to create initial reservation)${NC}"
    echo ""
fi

# ========== Step 6: Validation Error Tests ==========
echo "========== Step 6: Validation Error Tests =========="

# Invalid email
test_request "Invalid Email Format (should fail)" POST "$BASE_URL/customers" "" '{"name":"Invalid","email":"invalid-email","phone":"+1234567890"}' 400

# Missing fields
test_request "Missing Required Fields (should fail)" POST "$BASE_URL/customers" "" '{"name":"Incomplete"}' 400

# Invalid reservation data
test_request "Negative Guest Count (should fail)" POST "$BASE_URL/reservations" "$AUTH_HEADER" "{\"restaurantId\":1,\"reservationDateTime\":\"${FUTURE_DATE}T14:00:00\",\"numberOfGuests\":-1,\"customerId\":$CUSTOMER_ID}" 400

# ========== Step 7: 404 Error Tests ==========
echo "========== Step 7: 404 Error Tests =========="

test_request "Non-existent Restaurant (should 404)" GET "$BASE_URL/restaurants/999" "" "" 404
test_request "Non-existent Customer (should 404)" GET "$BASE_URL/customers/999" "" "" 404
test_request "Non-existent Reservation (should 404)" GET "$BASE_URL/reservations/999" "$AUTH_HEADER" "" 404

# ========== Step 8: Cancel Reservation Tests ==========
echo "========== Step 8: Cancel Reservation Tests =========="

# First create a cancellable reservation
CANCEL_RESERVATION_RESPONSE=$(curl -s -X POST "$BASE_URL/reservations" \
    -H "Content-Type: application/json" \
    -H "$AUTH_HEADER" \
    -d "{\"restaurantId\":1,\"reservationDateTime\":\"${FUTURE_DATE}T20:00:00\",\"numberOfGuests\":2,\"customerId\":$CUSTOMER_ID}")
CANCEL_RESERVATION_ID=$(echo "$CANCEL_RESERVATION_RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['id'])" 2>/dev/null)

if [ -n "$CANCEL_RESERVATION_ID" ]; then
    test_request "Cancel Reservation" PUT "$BASE_URL/reservations/$CANCEL_RESERVATION_ID/cancel" "$AUTH_HEADER" "" 200
else
    echo -e "${YELLOW}⚠️  Unable to create reservation for cancel test${NC}"
fi

# ========== Step 9: Review System Tests ==========
echo "========== Step 9: Review System Tests =========="

# Note: Reviews require reservation status to be COMPLETED, here we only test the endpoints
test_request "Get Restaurant Reviews" GET "$BASE_URL/reviews/restaurants/1" "" "" 200
test_request "Get Customer Reviews" GET "$BASE_URL/reviews/customers/$CUSTOMER_ID" "" "" 200

# ========== Test Summary ==========
echo "=========================================="
echo "Test Summary"
echo "=========================================="
echo -e "${GREEN}✅ Success: $SUCCESS_COUNT${NC}"
echo -e "${RED}❌ Failed: $FAIL_COUNT${NC}"
echo "Total Tests: $((SUCCESS_COUNT + FAIL_COUNT))"
echo ""

if [ $FAIL_COUNT -eq 0 ]; then
    echo -e "${GREEN}🎉 All tests passed!${NC}"
    exit 0
else
    echo -e "${YELLOW}⚠️  $FAIL_COUNT test(s) failed${NC}"
    exit 1
fi

