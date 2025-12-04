package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    @Autowired
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAllRestaurants());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    @GetMapping("/{id}/tables")
    public ResponseEntity<List<TableResponse>> getTablesByRestaurant(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getTablesByRestaurant(id));
    }

    // 嵌套资源端点：获取指定日期的可用时间段
    @GetMapping("/{id}/availability")
    public ResponseEntity<List<LocalTime>> getAvailableTimeSlots(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<LocalTime> availableSlots = restaurantService.getAvailableTimeSlots(id, date);
        return ResponseEntity.ok(availableSlots);
    }

    // 加分项：智能查询 - 根据人数和日期查询可用桌子及时段
    @GetMapping("/{id}/availability/smart")
    public ResponseEntity<Map<String, Object>> getAvailableTablesWithSlots(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @Min(value = 1, message = "Guest count must be at least 1") int guestCount) {

        Map<String, Object> result = restaurantService.getAvailableTablesWithSlots(id, date, guestCount);
        return ResponseEntity.ok(result);
    }
}