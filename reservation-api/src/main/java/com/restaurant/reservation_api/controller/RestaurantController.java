package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantTableResponse;
import com.restaurant.reservation_api.service.RestaurantService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// 餐厅控制器：处理餐厅列表、详情和桌子可用性查询（GET 端点公开访问）
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // 获取所有餐厅列表（MANAGER 只能看到自己管理的餐厅，公开端点）
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(responses);
    }

    // 获取餐厅详细信息（包括所有桌子，MANAGER 只能访问自己管理的餐厅，公开端点）
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantDetails(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurantDetails(id);
        return ResponseEntity.ok(response);
    }

    // 查询指定日期和时间的桌子可用性（返回所有桌子的可用状态，MANAGER 只能查询自己餐厅，公开端点）
    @GetMapping("/{id}/availability")
    public ResponseEntity<List<RestaurantTableResponse>> getAvailableTables(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time) {

        List<RestaurantTableResponse> tables = restaurantService.getAvailableTables(id, date, time);
        return ResponseEntity.ok(tables);
    }
}