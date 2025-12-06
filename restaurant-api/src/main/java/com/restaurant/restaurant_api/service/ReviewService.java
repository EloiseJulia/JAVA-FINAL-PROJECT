package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.model.entity.Review;
import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.model.entity.Restaurant;

import java.util.List;
import java.util.Optional;

public interface ReviewService {

    Review createReview(Review review);

    List<Review> getAllReviews();

    List<Review> getReviewsByRestaurant(Restaurant restaurant);

    List<Review> getReviewsByCustomer(Customer customer);

    Optional<Review> getReviewById(Long reviewId);
}
