package com.restaurant.restaurant_api.service.impl;

import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.ValidationException;
import com.restaurant.restaurant_api.model.entity.Review;
import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.repository.ReviewRepository;
import com.restaurant.restaurant_api.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;

    @Autowired
    public ReviewServiceImpl(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public Review createReview(Review review) {
        // Validate the review content is not empty
        if (review.getComment() == null || review.getComment().trim().isEmpty()) {
            throw new ValidationException("Review content cannot be empty");
        }

        // Validate the rating is between 1 and 5
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new ValidationException("Rating must be between 1 and 5");
        }

        // Ensure the reviewDate is set to today's date
        review.setReviewDate(LocalDate.now());

        // Check if the customer has already reviewed the restaurant today
        Customer customer = review.getCustomer();
        Restaurant restaurant = review.getRestaurant();
        LocalDate today = LocalDate.now();

        List<Review> existingReviews = reviewRepository.findByCustomerAndRestaurantAndReviewDate(customer, restaurant,
                today);
        if (!existingReviews.isEmpty()) {
            throw new ConflictException("You can only review a restaurant once per day");
        }

        // Save the review to the database
        return reviewRepository.save(review);
    }

    @Override
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    @Override
    public List<Review> getReviewsByRestaurant(Restaurant restaurant) {
        return reviewRepository.findByRestaurant(restaurant);
    }

    @Override
    public List<Review> getReviewsByCustomer(Customer customer) {
        return reviewRepository.findByCustomer(customer);
    }

    @Override
    public Optional<Review> getReviewById(Long reviewId) {
        return reviewRepository.findById(reviewId);
    }
}
