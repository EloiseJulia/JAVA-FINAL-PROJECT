package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DataLoader {
    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;

    public DataLoader(RestaurantRepository restaurantRepository, CustomerRepository customerRepository) {
        this.restaurantRepository = restaurantRepository;
        this.customerRepository = customerRepository;
    }

    // Default Data For Testing
    @PostConstruct
    public void load() {
        Restaurant restaurant = new Restaurant("New new Hotpot", "Zhejiang Wenzhou", "010-0000", LocalTime.of(12, 0),
                LocalTime.of(22, 0));
        TableEntity t1 = new TableEntity("T1", 2);
        TableEntity t2 = new TableEntity("T2", 4);
        restaurant.addTable(t1);
        restaurant.addTable(t2);
        restaurantRepository.save(restaurant);

        Customer customer = new Customer("Alice", "alice@example.com", "123456789");
        customerRepository.save(customer);
    }
}
