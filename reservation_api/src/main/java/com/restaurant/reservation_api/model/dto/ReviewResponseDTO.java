package com.restaurant.reservation_api.model.dto;

import com.restaurant.reservation_api.model.entity.Review;
import java.time.LocalDateTime;

public class ReviewResponseDTO {
    private Long id;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
    private String customerName;  
    private String restaurantName;

    public ReviewResponseDTO(Review review) {
        this.id = review.getId();
        this.rating = review.getRating();
        this.comment = review.getComment();
        this.createdAt = review.getCreatedAt();
        
        // 扁平化关联对象，只取名字
        if (review.getCustomer() != null) {
            this.customerName = review.getCustomer().getFirstName() + " " + review.getCustomer().getLastName();
        }
        if (review.getRestaurant() != null) {
            this.restaurantName = review.getRestaurant().getName();
        }
    }

    public Long getId() { return id; }
    public Integer getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getCustomerName() { return customerName; }
    public String getRestaurantName() { return restaurantName; }
    
}