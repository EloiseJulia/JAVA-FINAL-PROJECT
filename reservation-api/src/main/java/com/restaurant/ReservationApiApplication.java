package com.restaurant;

import java.time.LocalTime;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;  // 更新import

import com.restaurant.model.entity.Customer;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.RestaurantTable;  // 更新import
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;

import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class ReservationApiApplication {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository restaurantTableRepository;  // 更新
    private final CustomerRepository customerRepository;

    public ReservationApiApplication(RestaurantRepository restaurantRepository,
                                     RestaurantTableRepository restaurantTableRepository,  // 更新
                                     CustomerRepository customerRepository) {
        this.restaurantRepository = restaurantRepository;
        this.restaurantTableRepository = restaurantTableRepository;
        this.customerRepository = customerRepository;
    }

    public static void main(String[] args) {
        SpringApplication.run(ReservationApiApplication.class, args);
    }

    @PostConstruct
    public void initData() {
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Test Restaurant");
        restaurant.setAddress("123 Test St");
        restaurant.setOpeningTime(LocalTime.of(12, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
        restaurant = restaurantRepository.save(restaurant);

        RestaurantTable table1 = new RestaurantTable();  // 更新
        table1.setTableNumber(1);
        table1.setCapacity(4);
        table1.setRestaurant(restaurant);
        restaurantTableRepository.save(table1);  // 更新

        RestaurantTable table2 = new RestaurantTable();  // 更新
        table2.setTableNumber(2);
        table2.setCapacity(6);
        table2.setRestaurant(restaurant);
        restaurantTableRepository.save(table2);  // 更新

        Customer customer = new Customer();
        customer.setName("Test User");
        customer.setEmail("test@example.com");
        customerRepository.save(customer);
    }
}