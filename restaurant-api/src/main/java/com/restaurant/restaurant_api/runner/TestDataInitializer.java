// src/main/java/com/restaurant/runner/TestDataInitializer.java
package com.restaurant.restaurant_api.runner;

import com.restaurant.restaurant_api.model.Restaurant;
import com.restaurant.restaurant_api.model.ReservationTable;
import com.restaurant.restaurant_api.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class TestDataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;

    public TestDataInitializer(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public void run(String... args) {
        if (restaurantRepository.count() == 0) {
            Restaurant restaurant = new Restaurant();
            restaurant.setName("Bistro Paris");
            restaurant.setAddress("123 Main St, Paris");
            restaurant.setPhone("+33123456789");
            restaurant.setOpeningTime(LocalTime.of(10, 0));
            restaurant.setClosingTime(LocalTime.of(22, 0));

            // 添加3张测试餐桌
            ReservationTable t1 = new ReservationTable();
            t1.setTableNumber("A1");
            t1.setCapacity(2);
            restaurant.addTable(t1);

            ReservationTable t2 = new ReservationTable();
            t2.setTableNumber("A2");
            t2.setCapacity(4);
            restaurant.addTable(t2);

            ReservationTable t3 = new ReservationTable();
            t3.setTableNumber("B1");
            t3.setCapacity(6);
            restaurant.addTable(t3);

            restaurantRepository.save(restaurant);
            System.out.println("✅ 测试餐厅已初始化 (ID=1)，含3张餐桌");
        }
    }
}