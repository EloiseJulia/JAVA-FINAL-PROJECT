package com.restaurant.reservationapi.config;

import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import com.restaurant.reservationapi.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Override
    public void run(String... args) throws Exception {
        // 初始化餐厅数据
        initializeRestaurantsAndTables();
        // 初始化顾客数据
        initializeCustomers();

        System.out.println("✅ 测试数据初始化完成");
    }

    private void initializeRestaurantsAndTables() {
        // 创建第一个餐厅
        Restaurant restaurant1 = new Restaurant(
                "美味中餐厅",
                "上海市浦东新区张江路123号",
                "021-12345678",
                LocalTime.of(10, 0),  // 10:00开门
                LocalTime.of(22, 0)   // 22:00关门
        );
        Restaurant savedRestaurant1 = restaurantRepository.save(restaurant1);

        // 为第一个餐厅创建桌子
        createTablesForRestaurant(savedRestaurant1, 1);

        // 创建第二个餐厅
        Restaurant restaurant2 = new Restaurant(
                "浪漫西餐厅",
                "上海市徐汇区淮海路456号",
                "021-87654321",
                LocalTime.of(11, 0),  // 11:00开门
                LocalTime.of(23, 0)   // 23:00关门
        );
        Restaurant savedRestaurant2 = restaurantRepository.save(restaurant2);

        // 为第二个餐厅创建桌子
        createTablesForRestaurant(savedRestaurant2, 2);
    }

    private void createTablesForRestaurant(Restaurant restaurant, int restaurantNumber) {
        // 创建不同容量的桌子
        DiningTable[] tables = {
                new DiningTable(restaurantNumber * 100 + 1, 2),  // 2人桌
                new DiningTable(restaurantNumber * 100 + 2, 4),  // 4人桌
                new DiningTable(restaurantNumber * 100 + 3, 6),  // 6人桌
                new DiningTable(restaurantNumber * 100 + 4, 8),  // 8人桌
                new DiningTable(restaurantNumber * 100 + 5, 10)  // 10人桌
        };

        for (DiningTable table : tables) {
            table.setRestaurant(restaurant);
            tableRepository.save(table);
        }
    }

    private void initializeCustomers() {
        // 创建测试顾客
        Customer[] customers = {
                new Customer("张三", "zhangsan@example.com", "13800138000"),
                new Customer("李四", "lisi@example.com", "13900139000"),
                new Customer("王五", "wangwu@example.com", "13600136000"),
                new Customer("赵六", "zhaoliu@example.com", "13700137000")
        };

        for (Customer customer : customers) {
            customerRepository.save(customer);
        }
    }
}