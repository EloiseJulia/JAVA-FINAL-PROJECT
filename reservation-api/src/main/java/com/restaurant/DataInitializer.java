package com.restaurant;

import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RestaurantRepository repo;

    public DataInitializer(RestaurantRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        Restaurant r = new Restaurant();
        r.setName("Java Bistro");
        r.setAddress("123 Code Street");
        r.setPhoneNumber("555-0199");
        r.setOpeningTime(LocalTime.of(12, 0));
        r.setClosingTime(LocalTime.of(22, 0));

        RestaurantTable t1 = new RestaurantTable();
        t1.setTableNumber(1);
        t1.setCapacity(2);
        t1.setRestaurant(r);

        RestaurantTable t2 = new RestaurantTable();
        t2.setTableNumber(2);
        t2.setCapacity(4);
        t2.setRestaurant(r);

        r.setTables(List.of(t1, t2));
        repo.save(r);
        System.out.println("Data Initialized: Restaurant ID = " + r.getId());
    }
}