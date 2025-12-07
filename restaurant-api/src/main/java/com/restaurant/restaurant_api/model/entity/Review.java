package com.restaurant.restaurant_api.model.entity;

import com.restaurant.restaurant_api.exception.ValidationException;
import com.restaurant.restaurant_api.exception.error.ErrorMessages;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer rating;

    @Column(length = 2000)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @Column(name = "review_date")
    private LocalDate reviewDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Review() {
    }

    public Review(Integer rating, String comment, Customer customer, Restaurant restaurant,
            Reservation reservation, LocalDate reviewDate) {
        setRating(rating);
        this.comment = comment;
        this.customer = customer;
        this.restaurant = restaurant;
        this.reservation = reservation;
        this.reviewDate = reviewDate != null ? reviewDate : LocalDate.now();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() {
        return id;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {

        if (rating != null && (rating < 1 || rating > 5)) {
            throw new ValidationException(ErrorMessages.RATING_OUT_OF_RANGE);
        }
        this.rating = rating;
        this.updatedAt = LocalDateTime.now();
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
        this.updatedAt = LocalDateTime.now();
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
        this.updatedAt = LocalDateTime.now();
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
        this.updatedAt = LocalDateTime.now();
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDate getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(LocalDate reviewDate) {
        this.reviewDate = reviewDate;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // ==================== BUSINESS METHODS ====================

    /**
     * Check if review is associated with a completed reservation
     */
    public boolean isBasedOnReservation() {
        return reservation != null;
    }

    /**
     * Check if the associated reservation is completed
     */
    public boolean isReservationCompleted() {
        if (reservation == null) {
            return false;
        }
        // Assuming Reservation has a status field
        return "COMPLETED".equals(reservation.getStatus());
    }

    /**
     * Validate review consistency
     */
    public boolean isValid() {
        if (rating == null || rating < 1 || rating > 5) {
            return false;
        }
        if (customer == null || restaurant == null) {
            return false;
        }
        if (reviewDate != null && reviewDate.isAfter(LocalDate.now())) {
            return false;
        }
        return true;
    }

    /**
     * Get truncated comment for summary view
     */
    public String getTruncatedComment(int maxLength) {
        if (comment == null) {
            return "";
        }
        if (comment.length() <= maxLength) {
            return comment;
        }
        return comment.substring(0, maxLength) + "...";
    }

    // ==================== HELPER METHODS ====================

    /**
     * Initialize review date if not set
     */
    public void initializeReviewDate() {
        if (this.reviewDate == null) {
            this.reviewDate = LocalDate.now();
        }
    }

    // ==================== LIFECYCLE METHODS ====================

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
        if (this.reviewDate == null) {
            this.reviewDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ==================== TO STRING ====================

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", rating=" + rating +
                ", customerId=" + (customer != null ? customer.getId() : null) +
                ", restaurantId=" + (restaurant != null ? restaurant.getId() : null) +
                ", reviewDate=" + reviewDate +
                ", createdAt=" + createdAt +
                '}';
    }
}