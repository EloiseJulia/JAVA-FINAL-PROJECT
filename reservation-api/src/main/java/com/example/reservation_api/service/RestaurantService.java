
package com.example.reservation_api.service;

import java.util.List;

import com.example.reservation_api.dto.request.RestaurantRequest;
import com.example.reservation_api.dto.response.RestaurantResponse;
import com.example.reservation_api.dto.response.TableResponse; // <<< 确保这个导入存在

public interface RestaurantService {

    RestaurantResponse createRestaurant(RestaurantRequest request);

    List<RestaurantResponse> getAllRestaurants();

    RestaurantResponse getRestaurantById(Long id);

    // 新增功能: 餐厅桌子管理
    
    /**
     * 根据餐厅ID查询该餐厅下的所有桌子
     * @param restaurantId 餐厅ID
     * @return 该餐厅下的所有桌子列表
     */
    List<TableResponse> getTablesByRestaurantId(Long restaurantId); // <<< 确保这行是正确的

    // 我们暂时只实现创建和查询，更新/删除留到后面
}