package com.restaurant.restaurant_api.dto.response.restaurant;

import java.time.LocalDateTime;

public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private String email;
    private String description;
    private String cuisineType;
    private OperatingHoursResponse operatingHours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RestaurantResponse() {
    }

    public RestaurantResponse(Long id, String name, String address, String phoneNumber, String email,
            String description, String cuisineType, OperatingHoursResponse operatingHours,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.description = description;
        this.cuisineType = cuisineType;
        this.operatingHours = operatingHours;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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

    public OperatingHoursResponse getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(OperatingHoursResponse operatingHours) {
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

    // Builder class
    public static class Builder {
        private Long id;
        private String name;
        private String address;
        private String phoneNumber;
        private String email;
        private String description;
        private String cuisineType;
        private OperatingHoursResponse operatingHours;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder cuisineType(String cuisineType) {
            this.cuisineType = cuisineType;
            return this;
        }

        public Builder operatingHours(OperatingHoursResponse operatingHours) {
            this.operatingHours = operatingHours;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public RestaurantResponse build() {
            return new RestaurantResponse(id, name, address, phoneNumber, email, description, cuisineType,
                    operatingHours, createdAt, updatedAt);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}