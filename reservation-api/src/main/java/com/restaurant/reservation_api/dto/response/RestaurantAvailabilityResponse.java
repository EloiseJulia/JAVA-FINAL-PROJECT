package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.util.List;

public class RestaurantAvailabilityResponse {
    private Long restaurantId;
    private String restaurantName;
    private LocalDate date;
    private List<AvailableTableResponse> availableTables;

    private RestaurantAvailabilityResponse(Builder builder) {
        this.restaurantId = builder.restaurantId;
        this.restaurantName = builder.restaurantName;
        this.date = builder.date;
        this.availableTables = builder.availableTables;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long restaurantId;
        private String restaurantName;
        private LocalDate date;
        private List<AvailableTableResponse> availableTables;

        public Builder restaurantId(Long restaurantId) {
            this.restaurantId = restaurantId;
            return this;
        }

        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }

        public Builder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public Builder availableTables(List<AvailableTableResponse> availableTables) {
            this.availableTables = availableTables;
            return this;
        }

        public RestaurantAvailabilityResponse build() {
            return new RestaurantAvailabilityResponse(this);
        }
    }

    // Getter
    public Long getRestaurantId() {
        return restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<AvailableTableResponse> getAvailableTables() {
        return availableTables;
    }

    public static class AvailableTableResponse {
        private Long tableId;
        private Integer tableNumber;
        private Integer capacity;
        private List<String> availableTimeSlots;

        private AvailableTableResponse(Builder builder) {
            this.tableId = builder.tableId;
            this.tableNumber = builder.tableNumber;
            this.capacity = builder.capacity;
            this.availableTimeSlots = builder.availableTimeSlots;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Long tableId;
            private Integer tableNumber;
            private Integer capacity;
            private List<String> availableTimeSlots;

            public Builder tableId(Long tableId) {
                this.tableId = tableId;
                return this;
            }

            public Builder tableNumber(Integer tableNumber) {
                this.tableNumber = tableNumber;
                return this;
            }

            public Builder capacity(Integer capacity) {
                this.capacity = capacity;
                return this;
            }

            public Builder availableTimeSlots(List<String> availableTimeSlots) {
                this.availableTimeSlots = availableTimeSlots;
                return this;
            }

            public AvailableTableResponse build() {
                return new AvailableTableResponse(this);
            }
        }

        // Getters
        public Long getTableId() {
            return tableId;
        }

        public Integer getTableNumber() {
            return tableNumber;
        }

        public Integer getCapacity() {
            return capacity;
        }

        public List<String> getAvailableTimeSlots() {
            return availableTimeSlots;
        }
    }
}
