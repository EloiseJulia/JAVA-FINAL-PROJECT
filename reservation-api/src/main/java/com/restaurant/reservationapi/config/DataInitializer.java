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

        // 第三个餐厅：卫斯理汉堡（Wesley Burger）
        Restaurant restaurant3 = Restaurant.builder()
                .name("卫斯理汉堡 Wesley Burger")
                .address("99 Campus Road")
                .city("Xi'an")
                .phone("+86-29-8888-0001")
                .openTime(LocalTime.of(10, 0))
                .closeTime(LocalTime.of(22, 30))
                .build();

        RestaurantTable wb1 = RestaurantTable.builder()
                .tableNumber("B1")
                .capacity(2)
                .restaurant(restaurant3)
                .build();
        RestaurantTable wb2 = RestaurantTable.builder()
                .tableNumber("B2")
                .capacity(2)
                .restaurant(restaurant3)
                .build();
        RestaurantTable wb3 = RestaurantTable.builder()
                .tableNumber("B3")
                .capacity(4)
                .restaurant(restaurant3)
                .build();
        RestaurantTable wb4 = RestaurantTable.builder()
                .tableNumber("B4")
                .capacity(4)
                .restaurant(restaurant3)
                .build();
        RestaurantTable wb5 = RestaurantTable.builder()
                .tableNumber("B5")
                .capacity(6)
                .restaurant(restaurant3)
                .build();

        restaurant3.getTables().add(wb1);
        restaurant3.getTables().add(wb2);
        restaurant3.getTables().add(wb3);
        restaurant3.getTables().add(wb4);
        restaurant3.getTables().add(wb5);

        // 第四个餐厅：鸟剑居酒屋（Bird & Blade Izakaya）
        Restaurant restaurant4 = Restaurant.builder()
                .name("鸟剑居酒屋 Bird & Blade Izakaya")
                .address("7 Sakura Lane")
                .city("Chengdu")
                .phone("+86-28-7777-0002")
                .openTime(LocalTime.of(17, 0))
                .closeTime(LocalTime.of(1, 0))
                .build();

        RestaurantTable iz1 = RestaurantTable.builder()
                .tableNumber("C1")
                .capacity(2)
                .restaurant(restaurant4)
                .build();
        RestaurantTable iz2 = RestaurantTable.builder()
                .tableNumber("C2")
                .capacity(2)
                .restaurant(restaurant4)
                .build();
        RestaurantTable iz3 = RestaurantTable.builder()
                .tableNumber("C3")
                .capacity(4)
                .restaurant(restaurant4)
                .build();
        RestaurantTable iz4 = RestaurantTable.builder()
                .tableNumber("C4")
                .capacity(4)
                .restaurant(restaurant4)
                .build();
        RestaurantTable iz5 = RestaurantTable.builder()
                .tableNumber("C5")
                .capacity(6)
                .restaurant(restaurant4)
                .build();
        RestaurantTable iz6 = RestaurantTable.builder()
                .tableNumber("C6")
                .capacity(8)
                .restaurant(restaurant4)
                .build();

        restaurant4.getTables().add(iz1);
        restaurant4.getTables().add(iz2);
        restaurant4.getTables().add(iz3);
        restaurant4.getTables().add(iz4);
        restaurant4.getTables().add(iz5);
        restaurant4.getTables().add(iz6);

        // 第五个餐厅：麦当劳（McDonald's）
        Restaurant restaurant5 = Restaurant.builder()
                .name("麦当劳 McDonald's")
                .address("1 City Plaza")
                .city("Shanghai")
                .phone("+86-21-6666-0003")
                .openTime(LocalTime.of(8, 0))
                .closeTime(LocalTime.of(23, 0))
                .build();

        RestaurantTable mc1 = RestaurantTable.builder()
                .tableNumber("M1")
                .capacity(2)
                .restaurant(restaurant5)
                .build();
        RestaurantTable mc2 = RestaurantTable.builder()
                .tableNumber("M2")
                .capacity(2)
                .restaurant(restaurant5)
                .build();
        RestaurantTable mc3 = RestaurantTable.builder()
                .tableNumber("M3")
                .capacity(4)
                .restaurant(restaurant5)
                .build();
        RestaurantTable mc4 = RestaurantTable.builder()
                .tableNumber("M4")
                .capacity(4)
                .restaurant(restaurant5)
                .build();
        RestaurantTable mc5 = RestaurantTable.builder()
                .tableNumber("M5")
                .capacity(6)
                .restaurant(restaurant5)
                .build();

        restaurant5.getTables().add(mc1);
        restaurant5.getTables().add(mc2);
        restaurant5.getTables().add(mc3);
        restaurant5.getTables().add(mc4);
        restaurant5.getTables().add(mc5);

        // 第六个餐厅：蓝蛙（Blue Frog）
        Restaurant restaurant6 = Restaurant.builder()
                .name("蓝蛙 Blue Frog")
                .address("18 Riverside Avenue")
                .city("Shenzhen")
                .phone("+86-755-5555-0004")
                .openTime(LocalTime.of(11, 0))
                .closeTime(LocalTime.of(0, 0))
                .build();

        RestaurantTable bf1 = RestaurantTable.builder()
                .tableNumber("F1")
                .capacity(2)
                .restaurant(restaurant6)
                .build();
        RestaurantTable bf2 = RestaurantTable.builder()
                .tableNumber("F2")
                .capacity(4)
                .restaurant(restaurant6)
                .build();
        RestaurantTable bf3 = RestaurantTable.builder()
                .tableNumber("F3")
                .capacity(4)
                .restaurant(restaurant6)
                .build();
        RestaurantTable bf4 = RestaurantTable.builder()
                .tableNumber("F4")
                .capacity(6)
                .restaurant(restaurant6)
                .build();
        RestaurantTable bf5 = RestaurantTable.builder()
                .tableNumber("F5")
                .capacity(8)
                .restaurant(restaurant6)
                .build();

        restaurant6.getTables().add(bf1);
        restaurant6.getTables().add(bf2);
        restaurant6.getTables().add(bf3);
        restaurant6.getTables().add(bf4);
        restaurant6.getTables().add(bf5);

        // 第七个餐厅：泥靴（Mud Boots Bistro）
        Restaurant restaurant7 = Restaurant.builder()
                .name("泥靴 Mud Boots Bistro")
                .address("3 Garden Street")
                .city("Hangzhou")
                .phone("+86-571-5555-0005")
                .openTime(LocalTime.of(9, 30))
                .closeTime(LocalTime.of(21, 30))
                .build();

        RestaurantTable nb1 = RestaurantTable.builder()
                .tableNumber("N1")
                .capacity(2)
                .restaurant(restaurant7)
                .build();
        RestaurantTable nb2 = RestaurantTable.builder()
                .tableNumber("N2")
                .capacity(3)
                .restaurant(restaurant7)
                .build();
        RestaurantTable nb3 = RestaurantTable.builder()
                .tableNumber("N3")
                .capacity(4)
                .restaurant(restaurant7)
                .build();
        RestaurantTable nb4 = RestaurantTable.builder()
                .tableNumber("N4")
                .capacity(4)
                .restaurant(restaurant7)
                .build();
        RestaurantTable nb5 = RestaurantTable.builder()
                .tableNumber("N5")
                .capacity(6)
                .restaurant(restaurant7)
                .build();

        restaurant7.getTables().add(nb1);
        restaurant7.getTables().add(nb2);
        restaurant7.getTables().add(nb3);
        restaurant7.getTables().add(nb4);
        restaurant7.getTables().add(nb5);

        restaurantRepository.save(restaurant1);
        restaurantRepository.save(restaurant2);
        restaurantRepository.save(restaurant3);
        restaurantRepository.save(restaurant4);
        restaurantRepository.save(restaurant5);
        restaurantRepository.save(restaurant6);
        restaurantRepository.save(restaurant7);

        log.info("Test data initialized successfully!");
        log.info("Created {} restaurants with tables", restaurantRepository.count());
    }
}

