package com.restaurant.reservation_api.dto.response;

// Create for simplify information response
public class RestaurantSummaryResponse {
    private Long id;
    private String name;
    private String address;

    private RestaurantSummaryResponse(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.address = builder.address;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String name;
        private String address;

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

        public RestaurantSummaryResponse build() {
            return new RestaurantSummaryResponse(this);
        }
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }
}