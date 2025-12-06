package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    /**
     * 兼容 api-tests.http：通过 JSON 请求体创建餐厅
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Restaurant> create(@Valid @RequestBody CreateRestaurantRequest req) {
        LocalTime open;
        LocalTime close;
        try {
            open = LocalTime.parse(req.getOpenTime());
            close = LocalTime.parse(req.getCloseTime());
        } catch (DateTimeParseException e) {
            // 回退为 HH:mm:ss 之外格式时的提示
            throw new IllegalArgumentException("Invalid time format, expected HH:mm:ss", e);
        }
        if (!open.isBefore(close)) {
            throw new IllegalArgumentException("openTime must be before closeTime");
        }
        return ResponseEntity
                .ok(restaurantService.create(req.getName(), req.getAddress(), req.getPhone(), open, close));
    }

    /**
     * 兼容 api-tests.http：通过 JSON 请求体添加餐桌
     */
    @PostMapping(path = "/{id}/tables", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DiningTable> addTable(@PathVariable Long id, @Valid @RequestBody AddTableRequest req) {
        String name = "Table " + req.getTableNumber();
        return ResponseEntity.ok(restaurantService.addTable(id, req.getTableNumber(), name, req.getCapacity()));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<List<DiningTable>> availability(@PathVariable Long id,
            @RequestParam(name = "date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            // 兼容参数名 time（api-tests.http）与原先的 start - 可选
            @RequestParam(name = "time", required = false) String timeStr,
            @RequestParam(name = "slotHours", defaultValue = "2") int slotHours) {
        LocalTime time = null;
        if (timeStr != null && !timeStr.isBlank()) {
            time = LocalTime.parse(timeStr);
        } else {
            time = LocalTime.MIDNIGHT;
        }
        return ResponseEntity.ok(restaurantService.findAvailableTables(id, date, time, slotHours));
    }

    // 请求体 DTO
    public static class CreateRestaurantRequest {
        @jakarta.validation.constraints.NotBlank
        private String name;
        private String address;
        private String phone;
        @jakarta.validation.constraints.NotBlank
        private String openTime; // HH:mm:ss
        @jakarta.validation.constraints.NotBlank
        private String closeTime; // HH:mm:ss

        public String getName() {
            return name;
        }

        public String getAddress() {
            return address;
        }

        public String getPhone() {
            return phone;
        }

        public String getOpenTime() {
            return openTime;
        }

        public String getCloseTime() {
            return closeTime;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public void setOpenTime(String openTime) {
            this.openTime = openTime;
        }

        public void setCloseTime(String closeTime) {
            this.closeTime = closeTime;
        }
    }

    public static class AddTableRequest {
        @jakarta.validation.constraints.Min(1)
        private int tableNumber;
        @jakarta.validation.constraints.Min(1)
        private int capacity;

        public int getTableNumber() {
            return tableNumber;
        }

        public int getCapacity() {
            return capacity;
        }

        public void setTableNumber(int tableNumber) {
            this.tableNumber = tableNumber;
        }

        public void setCapacity(int capacity) {
            this.capacity = capacity;
        }
    }
}
