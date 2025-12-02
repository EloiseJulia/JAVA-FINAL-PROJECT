package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;

    public DataInitializer(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // if the database is empty,then add something
        if (restaurantRepository.count() == 0) {
            Restaurant restaurant = new Restaurant();
            restaurant.setName("Pasta Paradise");
            restaurant.setAddress("123 Food Street");
            restaurant.setPhoneNumber("555-0199");
            restaurant.setOpenTime(LocalTime.of(12, 0)); // 12:00 open
            restaurant.setCloseTime(LocalTime.of(22, 0)); // 22:00 close

            RestaurantTable t1 = new RestaurantTable();
            t1.setTableNumber(1);
            t1.setCapacity(4);
            t1.setRestaurant(restaurant);

            RestaurantTable t2 = new RestaurantTable();
            t2.setTableNumber(2);
            t2.setCapacity(2);
            t2.setRestaurant(restaurant);

            restaurant.setTables(List.of(t1, t2));

            restaurantRepository.save(restaurant);
            System.out.println("✅ 测试数据已加载：创建了一家餐厅和两张桌子！");
        }
    }
}