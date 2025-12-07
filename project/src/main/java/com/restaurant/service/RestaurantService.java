package com.restaurant.service;

import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RestaurantService {
    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private TableRepository tableRepository;

    //该函数需要餐馆和容量两个参数
    public Table addTable(Long restaurantID,int capacity){
        Restaurant restaurant=restaurantRepository.findById(restaurantID)
        .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        Table table=new Table();
        table.setCapacity(capacity); 
        table.setRestaurant(restaurant);

        return tableRepository.save(table);
    }
}
