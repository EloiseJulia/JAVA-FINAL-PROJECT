package com.restaurant.reservationapi.config;

import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

/**
 * 数据初始化器 - 在应用启动时创建测试数据
 * 仅在数据库为空时执行
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (restaurantRepository.count() > 0) {
            log.info("Database already contains data, skipping initialization");
            return;
        }

        log.info("Initializing test data...");

        // 创建第一个餐厅
        Restaurant restaurant1 = Restaurant.builder()
                .name("The Golden Fork")
                .address("123 Main Street")
                .city("Xi'an")
                .phone("+1-555-0100")
                .openTime(LocalTime.of(11, 0))
                .closeTime(LocalTime.of(22, 0))
                .build();

        RestaurantTable table1 = RestaurantTable.builder()
                .tableNumber("T1")
                .capacity(2)
                .restaurant(restaurant1)
                .build();

        RestaurantTable table2 = RestaurantTable.builder()
                .tableNumber("T2")
                .capacity(4)
                .restaurant(restaurant1)
                .build();

        RestaurantTable table3 = RestaurantTable.builder()
                .tableNumber("T3")
                .capacity(6)
                .restaurant(restaurant1)
                .build();

        restaurant1.getTables().add(table1);
        restaurant1.getTables().add(table2);
        restaurant1.getTables().add(table3);

        // 创建第二个餐厅
        Restaurant restaurant2 = Restaurant.builder()
                .name("Bella Italia")
                .address("456 Oak Avenue")
                .city("Beijing")
                .phone("+1-555-0200")
                .openTime(LocalTime.of(12, 0))
                .closeTime(LocalTime.of(23, 0))
                .build();

        RestaurantTable table4 = RestaurantTable.builder()
                .tableNumber("T1")
                .capacity(2)
                .restaurant(restaurant2)
                .build();

        RestaurantTable table5 = RestaurantTable.builder()
                .tableNumber("T2")
                .capacity(4)
                .restaurant(restaurant2)
                .build();

        restaurant2.getTables().add(table4);
        restaurant2.getTables().add(table5);

        restaurantRepository.save(restaurant1);
        restaurantRepository.save(restaurant2);

        log.info("Test data initialized successfully!");
        log.info("Created {} restaurants with tables", restaurantRepository.count());
    }
}

