package com.restaurant.config;

import com.restaurant.entity.*;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    
    @Override
    public void run(String... args) {
        log.info("initial showing data");
        
        
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Star Restaurant");
        restaurant.setAddress("BeiJing 111Street NO.1");
        restaurant.setPhone("+86-10-8888-6666");
        restaurant.setOpeningTime(LocalTime.of(11, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
        restaurant.setTimeSlotDuration(60);
        
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        
        
        createTable(savedRestaurant, "A1", 2);
        createTable(savedRestaurant, "A2", 2);
        createTable(savedRestaurant, "B1", 4);
        createTable(savedRestaurant, "B2", 4);
        createTable(savedRestaurant, "C1", 6);
        createTable(savedRestaurant, "VIP1", 8);
        
        
        Customer customer = new Customer();
        customer.setName("star");
        customer.setEmail("star@example.com");
        customer.setPhone("+86-138-0011-2233");
        customer.setRegistrationDate(LocalDateTime.now());
        
        customerRepository.save(customer);
        
        log.info("initial data success");
        log.info("restaurantID: {}", savedRestaurant.getId());
        log.info("customerID: {}", customer.getId());
    }
    
    private void createTable(Restaurant restaurant, String tableNumber, int capacity) {
        RestaurantTable table = new RestaurantTable();
        table.setRestaurant(restaurant);
        table.setTableNumber(tableNumber);
        table.setCapacity(capacity);
        table.setActive(true);
        tableRepository.save(table);
    }
}