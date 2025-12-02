package com.restaurant.reservation_api.dto.response;

import java.time.LocalTime;
import java.util.List;

public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private LocalTime openingTime;
    private LocalTime closingTime;
    // TableResponse dto
    private List<TableResponse> tables;

    private RestaurantResponse(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.address = builder.address;
        this.phoneNumber = builder.phoneNumber;
        this.openingTime = builder.openingTime;
        this.closingTime = builder.closingTime;
        this.tables = builder.tables;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String name;
        private String address;
        private String phoneNumber;
        private LocalTime openingTime;
        private LocalTime closingTime;
        private List<TableResponse> tables;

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

        public Builder openingTime(LocalTime openingTime) {
            this.openingTime = openingTime;
            return this;
        }

        public Builder closingTime(LocalTime closingTime) {
            this.closingTime = closingTime;
            return this;
        }

        public Builder tables(List<TableResponse> tables) {
            this.tables = tables;
            return this;
        }

        public RestaurantResponse build() {
            return new RestaurantResponse(this);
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public List<TableResponse> getTables() {
        return tables;
    }
}