package com.restaurant.config;

import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.entity.Customer;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import com.restaurant.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.Arrays;

@Configuration
public class DataInitializer {

    @Bean
    @Transactional
    public CommandLineRunner initData(
            RestaurantRepository restaurantRepository,
            TableRepository tableRepository,
            CustomerRepository customerRepository) {

        return args -> {
            createSampleRestaurants(restaurantRepository, tableRepository);
            createSampleCustomers(customerRepository);
        };
    }

    private void createSampleRestaurants(
            RestaurantRepository restaurantRepository,
            TableRepository tableRepository) {

        if (restaurantRepository.count() == 0) {
            Restaurant restaurant1 = createRestaurant(
                    "美味中餐厅",
                    "北京市朝阳区建国路88号",
                    "010-88886666",
                    LocalTime.of(10, 30),
                    LocalTime.of(22, 0));

            Restaurant restaurant2 = createRestaurant(
                    "法式西餐厅",
                    "上海市黄浦区南京东路100号",
                    "021-66668888",
                    LocalTime.of(11, 0),
                    LocalTime.of(23, 0));

            restaurantRepository.saveAll(Arrays.asList(restaurant1, restaurant2));
            createTablesForRestaurant(tableRepository, restaurant1, 1);
            createTablesForRestaurant(tableRepository, restaurant2, 2);
        }
    }

    private Restaurant createRestaurant(String name, String address,
            String phone, LocalTime opening,
            LocalTime closing) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setAddress(address);
        restaurant.setPhone(phone);
        restaurant.setOpeningTime(opening);
        restaurant.setClosingTime(closing);
        return restaurant;
    }

    private void createTablesForRestaurant(TableRepository tableRepository,
            Restaurant restaurant,
            int restaurantNumber) {
        String[] tableNumbers = { "A01", "A02", "B01", "B02", "C01", "V01" };
        Integer[] capacities = { 2, 2, 4, 4, 6, 8 };

        for (int i = 0; i < tableNumbers.length; i++) {
            RestaurantTable table = new RestaurantTable();
            table.setTableNumber(restaurantNumber + "-" + tableNumbers[i]);
            table.setCapacity(capacities[i]);
            table.setRestaurant(restaurant);
            tableRepository.save(table);
        }
    }

    private void createSampleCustomers(CustomerRepository customerRepository) {
        if (customerRepository.count() == 0) {
            Customer customer1 = createCustomer("张三", "zhangsan@email.com", "13800138000");
            Customer customer2 = createCustomer("李四", "lisi@email.com", "13900139000");
            Customer customer3 = createCustomer("王五", "wangwu@email.com", "13700137000");

            customerRepository.saveAll(Arrays.asList(customer1, customer2, customer3));
        }
    }

    private Customer createCustomer(String name, String email, String phone) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        customer.setPhone(phone);
        return customer;
    }
}