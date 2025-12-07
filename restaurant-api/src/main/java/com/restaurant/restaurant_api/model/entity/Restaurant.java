package com.restaurant.restaurant_api.model.entity;

import com.restaurant.restaurant_api.model.embeddable.OperatingHours;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String phone;

    @Column(unique = true)
    private String email;

    @Column(length = 1000)
    private String description;

    private String cuisineType;

    @Embedded
    private OperatingHours operatingHours;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RestaurantTable> tables = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Reservation> reservations = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Review> reviews = new ArrayList<>();

    public Restaurant() {
    }

    public Restaurant(String name, String address, String phone, String email,
            String description, String cuisineType, OperatingHours operatingHours) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.description = description;
        this.cuisineType = cuisineType;
        this.operatingHours = operatingHours;
        this.createdAt = LocalDateTime.now();
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCuisineType() {
        return cuisineType;
    }

    public void setCuisineType(String cuisineType) {
        this.cuisineType = cuisineType;
    }

    public OperatingHours getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(OperatingHours operatingHours) {
        this.operatingHours = operatingHours;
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

    public List<RestaurantTable> getTables() {
        return tables;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    // ==================== HELPER METHODS ====================

    /**
     * Add table to restaurant and set bidirectional relationship
     */
    public void addTable(RestaurantTable table) {
        tables.add(table);
        table.setRestaurant(this);
    }

    /**
     * Remove table from restaurant
     */
    public void removeTable(RestaurantTable table) {
        tables.remove(table);
        table.setRestaurant(null);
    }

    /**
     * Add reservation to restaurant
     */
    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
        reservation.setRestaurant(this);
    }

    /**
     * Remove reservation from restaurant
     */
    public void removeReservation(Reservation reservation) {
        reservations.remove(reservation);
        reservation.setRestaurant(null);
    }

    /**
     * Add review to restaurant
     */
    public void addReview(Review review) {
        reviews.add(review);
        review.setRestaurant(this);
    }

    /**
     * Remove review from restaurant
     */
    public void removeReview(Review review) {
        reviews.remove(review);
        review.setRestaurant(null);
    }

    // ==================== BUSINESS METHODS ====================

    /**
     * Check if restaurant is open on a specific day
     */
    public boolean isOpenOn(String dayOfWeek) {
        return operatingHours != null && operatingHours.isOpenOn(dayOfWeek);
    }

    /**
     * Check if restaurant is open at a specific time
     */
    public boolean isOpenAt(String dayOfWeek, String time) {
        return operatingHours != null && operatingHours.isWithinHours(dayOfWeek, time);
    }

    /**
     * Get average rating from all reviews
     */
    public Double getAverageRating() {
        if (reviews == null || reviews.isEmpty()) {
            return 0.0;
        }

        double sum = reviews.stream()
                .mapToDouble(Review::getRating)
                .sum();
        return sum / reviews.size();
    }

    /**
     * Get total number of reviews
     */
    public int getReviewCount() {
        return reviews != null ? reviews.size() : 0;
    }

    /**
     * Get total capacity of all tables
     */
    public int getTotalCapacity() {
        if (tables == null || tables.isEmpty()) {
            return 0;
        }

        return tables.stream()
                .mapToInt(RestaurantTable::getCapacity)
                .sum();
    }

    // ==================== LIFECYCLE METHODS ====================

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ==================== TO STRING ====================

    @Override
    public String toString() {
        return "Restaurant{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", cuisineType='" + cuisineType + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}