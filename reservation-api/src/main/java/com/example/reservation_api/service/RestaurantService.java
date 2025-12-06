// src/main/java/com/example/reservation_api/service/RestaurantService.java

package com.example.reservation_api.service;

import java.util.List;

import com.example.reservation_api.dto.request.RestaurantRequest;
import com.example.reservation_api.dto.request.TableRequest; // <<< 新增导入
import com.example.reservation_api.dto.response.RestaurantResponse;
import com.example.reservation_api.dto.response.TableResponse; // <<< 新增导入

public interface RestaurantService {

    RestaurantResponse createRestaurant(RestaurantRequest request);

    List<RestaurantResponse> getAllRestaurants();

    RestaurantResponse getRestaurantById(Long id);

    List<TableResponse> getTablesByRestaurantId(Long restaurantId);

    // <<< 核心修复：新增 createTable 方法的定义
    TableResponse createTable(Long restaurantId, TableRequest request);
}