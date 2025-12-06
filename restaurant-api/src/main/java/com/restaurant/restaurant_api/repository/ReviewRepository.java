package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.model.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDate;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByRestaurantId(Long restaurantId);

    List<Review> findByCustomerId(Long customerId);

    List<Review> findByCustomerIdAndRestaurantId(Long customerId, Long restaurantId);

    List<Review> findByRestaurant(Restaurant restaurant);

    List<Review> findByCustomer(Customer customer);

    List<Review> findByCustomerAndRestaurantAndReviewDate(Customer customer, Restaurant restaurant, LocalDate today);
}
