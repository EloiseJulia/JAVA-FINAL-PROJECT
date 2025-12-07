package com.restaurant.restaurant_api.dto.response.restaurant;

public class RestaurantSummaryResponse {
    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private String cuisineType;

    public RestaurantSummaryResponse() {
    }

    public RestaurantSummaryResponse(Long id, String name, String address, String phoneNumber, String cuisineType) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.cuisineType = cuisineType;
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

    public String getCuisineType() {
        return cuisineType;
    }

    public void setCuisineType(String cuisineType) {
        this.cuisineType = cuisineType;
    }

    // Builder class
    public static class Builder {
        private Long id;
        private String name;
        private String address;
        private String phoneNumber;
        private String cuisineType;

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

        public Builder cuisineType(String cuisineType) {
            this.cuisineType = cuisineType;
            return this;
        }

        public RestaurantSummaryResponse build() {
            return new RestaurantSummaryResponse(id, name, address, phoneNumber, cuisineType);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}