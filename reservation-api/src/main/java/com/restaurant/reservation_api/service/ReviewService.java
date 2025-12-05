package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Review;
import com.restaurant.reservation_api.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private CustomerService customerService;

    public Review addReview(Review review) {
        // Validate restaurant exists
        Restaurant restaurant = restaurantService.getRestaurantById(review.getRestaurant().getId());
        review.setRestaurant(restaurant);

        // Validate customer exists
        Customer customer = customerService.getCustomerById(review.getCustomer().getId());
        review.setCustomer(customer);

        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByRestaurantId(Long restaurantId) {
        restaurantService.getRestaurantById(restaurantId); // Validate restaurant exists
        return reviewRepository.findByRestaurantId(restaurantId);
    }

    public List<Review> getReviewsByCustomerId(Long customerId) {
        customerService.getCustomerById(customerId); // Validate customer exists
        return reviewRepository.findByCustomerId(customerId);
    }
}
