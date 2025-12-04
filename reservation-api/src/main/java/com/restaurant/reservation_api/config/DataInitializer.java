package com.restaurant.reservation_api.config;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.reservation_api.domain.DiningTable;
import com.restaurant.reservation_api.domain.OpeningHours;
import com.restaurant.reservation_api.domain.Restaurant;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;

@Component
public class DataInitializer implements ApplicationRunner {
    // brief: seed demo data

    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;

    public DataInitializer(RestaurantRepository restaurantRepository, DiningTableRepository diningTableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("[DataInitializer] run invoked, restaurant count=" + restaurantRepository.count());
        if (restaurantRepository.count() > 0) {
            System.out.println("[DataInitializer] skipping data load because restaurants exist");
            return; // already has data
        }

        Restaurant r = new Restaurant();
        r.setName("Demo Resto");
        r.setAddress("123 Example St");
        r.setPhone("+1-800-EXAMPLE");
        r.setDescription("Demo restaurant created by DataInitializer for tests.");

        // opening hours: every weekday 10:00 - 22:00
        for (DayOfWeek d : DayOfWeek.values()) {
            OpeningHours oh = new OpeningHours(d, LocalTime.of(10, 0), LocalTime.of(22, 0));
            r.getOpeningHours().add(oh);
        }

        // create tables and attach to restaurant so cascade persists them
        DiningTable t1 = new DiningTable();
        t1.setName("T1");
        t1.setCapacity(2);
        t1.setRestaurant(r);

        DiningTable t2 = new DiningTable();
        t2.setName("T2");
        t2.setCapacity(4);
        t2.setRestaurant(r);

        r.getTables().add(t1);
        r.getTables().add(t2);

        restaurantRepository.save(r);
        System.out.println("[DataInitializer] inserted demo restaurant and tables");
    }
}
