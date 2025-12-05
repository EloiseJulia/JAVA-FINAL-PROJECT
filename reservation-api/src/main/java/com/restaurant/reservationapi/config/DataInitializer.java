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
        initializeRestaurantsAndTables();
        initializeCustomers();

        System.out.println("✅ Test data initialization completed");
    }

    private void initializeRestaurantsAndTables() {
        Restaurant restaurant1 = new Restaurant(
                "Delicious Chinese Restaurant",
                "123 Zhangjiang Road, Pudong New Area, Shanghai",
                "021-12345678",
                LocalTime.of(10, 0),
                LocalTime.of(22, 0)
        );
        Restaurant savedRestaurant1 = restaurantRepository.save(restaurant1);

        createTablesForRestaurant(savedRestaurant1, 1);

        Restaurant restaurant2 = new Restaurant(
                "Romantic Western Restaurant",
                "456 Huaihai Road, Xuhui District, Shanghai",
                "021-87654321",
                LocalTime.of(11, 0),
                LocalTime.of(23, 0)
        );
        Restaurant savedRestaurant2 = restaurantRepository.save(restaurant2);

        createTablesForRestaurant(savedRestaurant2, 2);
    }

    private void createTablesForRestaurant(Restaurant restaurant, int restaurantNumber) {
        DiningTable[] tables = {
                new DiningTable(restaurantNumber * 100 + 1, 2),
                new DiningTable(restaurantNumber * 100 + 2, 4),
                new DiningTable(restaurantNumber * 100 + 3, 6),
                new DiningTable(restaurantNumber * 100 + 4, 8),
                new DiningTable(restaurantNumber * 100 + 5, 10)
        };

        for (DiningTable table : tables) {
            table.setRestaurant(restaurant);
            tableRepository.save(table);
        }
    }

    private void initializeCustomers() {
        Customer[] customers = {
                new Customer("Bob", "zhangsan@example.com", "13800138000"),
                new Customer("Alice", "lisi@example.com", "13900139000"),
                new Customer("Tom", "wangwu@example.com", "13600136000"),
                new Customer("John", "zhaoliu@example.com", "13700137000")
        };

        for (Customer customer : customers) {
            customerRepository.save(customer);
        }
    }
}
