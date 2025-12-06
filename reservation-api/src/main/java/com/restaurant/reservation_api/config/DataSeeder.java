package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalTime;
import java.util.Arrays;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner initDatabase(RestaurantRepository restaurantRepo,
            TableRepository tableRepo,
            CustomerRepository customerRepo) {
        return args -> {
            // 1. 创建餐厅 (ID=1)
            Restaurant restaurant = new Restaurant();
            restaurant.setName("Pasta Paradise");
            restaurant.setAddress("123 Noodle St");
            restaurant.setPhoneNumber("555-0001");
            restaurant.setOpenTime(LocalTime.of(10, 0));
            restaurant.setCloseTime(LocalTime.of(22, 0));
            restaurantRepo.save(restaurant);

            // 2. 创建桌子 (ID=1, ID=2)
            RestaurantTable t1 = new RestaurantTable();
            t1.setTableNumber(1);
            t1.setCapacity(4); // 4人桌
            t1.setRestaurant(restaurant);
            tableRepo.save(t1);

            // 3. 创建客户 (ID=1)
            Customer customer = new Customer();
            customer.setFirstName("John");
            customer.setLastName("Doe");
            customer.setEmail("john@example.com"); // 注意这里的邮箱
            customer.setPhoneNumber("1234567890");
            customerRepo.save(customer);

            System.out.println("✅ 测试数据已准备就绪！");
        };
    }
}
