package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;

    public DataInitializer(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (restaurantRepository.count() == 0) {
            Restaurant restaurant = new Restaurant();
            restaurant.setName("Pasta Paradise");
            restaurant.setAddress("123 Food Street");
            restaurant.setPhoneNumber("555-0199");
            restaurant.setOpenTime(LocalTime.of(12, 0));
            restaurant.setCloseTime(LocalTime.of(22, 0));

            List<RestaurantTable> tables = new ArrayList<>();

            //add 2 small table (4 seats each) - Table ID 1, 2
            tables.add(createTable(1, 2, restaurant));
            tables.add(createTable(2, 2, restaurant));

            // Add 2 medium-sized tables (4 seats each) - Table ID 3, 4
            tables.add(createTable(3, 4, restaurant));
            tables.add(createTable(4, 4, restaurant));

            // Add 2 large tables (6 seats each) - Table ID 5, 6
            tables.add(createTable(5, 6, restaurant));
            tables.add(createTable(6, 6, restaurant));

            restaurant.setTables(tables);
            restaurantRepository.save(restaurant);
            
            System.out.println("✅ Data initialization complete: Created 6 tables with different capacities");
        }
    }

    private RestaurantTable createTable(Integer number, Integer capacity, Restaurant restaurant) {
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(number);
        table.setCapacity(capacity);
        table.setRestaurant(restaurant);
        return table;
    }
}