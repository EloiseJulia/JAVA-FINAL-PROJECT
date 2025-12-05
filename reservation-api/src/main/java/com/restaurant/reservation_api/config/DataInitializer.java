package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.TimeSlot;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.TimeSlotRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.Arrays;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(
        RestaurantRepository restaurantRepository,
        DiningTableRepository diningTableRepository,
        TimeSlotRepository timeSlotRepository
    ) {
        return args -> {
            if (timeSlotRepository.count() == 0) {
                initializeTimeSlots(timeSlotRepository);
            }
            
            if (restaurantRepository.count() == 0) {
                initializeRestaurants(restaurantRepository, diningTableRepository);
            }
        };
    }

    private void initializeTimeSlots(TimeSlotRepository timeSlotRepository) {
        Arrays.asList(
            createTimeSlot(36000L, "10:00", 90, "Brunch"),
            createTimeSlot(64800L, "18:00", 120, "Dinner"),
            createTimeSlot(72000L, "20:00", 120, "Late Dinner"),
            createTimeSlot(43200L, "12:00", 120, "Lunch"),
            createTimeSlot(50400L, "14:00", 120, "Afternoon")
        ).forEach(timeSlotRepository::save);
    }

    private TimeSlot createTimeSlot(Long id, String startTimeStr, int duration, String label) {
        TimeSlot slot = new TimeSlot();
        slot.setId(id);
        slot.setStartTime(LocalTime.parse(startTimeStr));
        slot.setDurationMinutes(duration);
        slot.setLabel(label);
        return slot;
    }

    private void initializeRestaurants(
        RestaurantRepository restaurantRepository,
        DiningTableRepository diningTableRepository
    ) {
        Restaurant restaurant1 = createRestaurant(
            "La Belle Époque", 
            "123 Rue de Paris, Paris", 
            "+33 1 23 45 67 89",
            "Mon-Sun: 11:30-23:00"
        );
        restaurantRepository.save(restaurant1);
        
        createAndSaveTables(diningTableRepository, restaurant1, 1L, 10);
        
        Restaurant restaurant2 = createRestaurant(
            "Golden Dragon", 
            "456 Nanjing Road, Shanghai", 
            "+86 21 1234 5678",
            "Mon-Sun: 11:00-22:30"
        );
        restaurantRepository.save(restaurant2);
        
        createAndSaveTables(diningTableRepository, restaurant2, 11L, 8);
    }

    private Restaurant createRestaurant(String name, String address, String phone, String hours) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setAddress(address);
        restaurant.setPhoneNumber(phone);
        restaurant.setOpeningHours(hours);
        restaurant.setCreatedAt(LocalDateTime.now());
        return restaurant;
    }

    private void createAndSaveTables(
        DiningTableRepository diningTableRepository, 
        Restaurant restaurant, 
        Long startId, 
        int count
    ) {
        for (int i = 0; i < count; i++) {
            DiningTable table = new DiningTable();
            table.setRestaurant(restaurant);
            table.setTableNumber("T" + (startId + i));
            table.setCapacity(i % 3 == 0 ? 2 : (i % 3 == 1 ? 4 : 6));
            diningTableRepository.save(table);
        }
    }
}