// src/main/java/com/example/reservation_api/controller/RestaurantController.java

package com.example.reservation_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.reservation_api.dto.request.RestaurantRequest;
import com.example.reservation_api.dto.response.RestaurantResponse;
import com.example.reservation_api.dto.response.TableResponse; // <<< 新增导入
import com.example.reservation_api.service.RestaurantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    // POST /api/v1/restaurants - 创建餐厅
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        // HTTP 201 Created 状态码
        return new ResponseEntity<>(response, HttpStatus.CREATED); 
    }

    // GET /api/v1/restaurants - 查询所有餐厅
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        // HTTP 200 OK 状态码
        return ResponseEntity.ok(restaurants); 
    }

    // GET /api/v1/restaurants/{id} - 查询单个餐厅详情
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurantById(id);

        // 暂时手动处理 404，后续通过 GlobalExceptionHandler 统一处理
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
    
    // <<< 新增功能：查询特定餐厅的所有桌子
    @GetMapping("/{restaurantId}/tables")
    public ResponseEntity<List<TableResponse>> getRestaurantTables(@PathVariable Long restaurantId) {
        List<TableResponse> tables = restaurantService.getTablesByRestaurantId(restaurantId);
        
        // Service 层会处理餐厅不存在的情况，这里只需要返回查询到的桌子列表
        return ResponseEntity.ok(tables);
    }
}