package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;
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
    public ResponseEntity<Restaurant> create(@RequestBody CreateRestaurantRequest req) {
        LocalTime open;
        LocalTime close;
        try {
            open = LocalTime.parse(req.getOpenTime());
            close = LocalTime.parse(req.getCloseTime());
        } catch (DateTimeParseException e) {
            // 回退为 HH:mm:ss 之外格式时的提示
            throw new IllegalArgumentException("Invalid time format, expected HH:mm:ss", e);
        }
        return ResponseEntity
                .ok(restaurantService.create(req.getName(), req.getAddress(), req.getPhone(), open, close));
    }

    /**
     * 兼容 api-tests.http：通过 JSON 请求体添加餐桌
     */
    @PostMapping(path = "/{id}/tables", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DiningTable> addTable(@PathVariable Long id, @RequestBody AddTableRequest req) {
        // 现有服务方法需要 name，api-tests 提供 tableNumber 与 capacity。
        // 采用可读名称拼接，确保最小改动。
        String name = "Table " + req.getTableNumber();
        return ResponseEntity.ok(restaurantService.addTable(id, name, req.getCapacity()));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<List<DiningTable>> availability(@PathVariable Long id,
            @RequestParam(name = "date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            // 兼容参数名 time（api-tests.http）与原先的 start
            @RequestParam(name = "time") @DateTimeFormat(pattern = "HH:mm") LocalTime time,
            @RequestParam(name = "slotHours", defaultValue = "2") int slotHours) {
        return ResponseEntity.ok(restaurantService.findAvailableTables(id, date, time, slotHours));
    }

    // 请求体 DTO
    public static class CreateRestaurantRequest {
        private String name;
        private String address;
        private String phone;
        private String openTime; // HH:mm:ss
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
        private int tableNumber;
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
