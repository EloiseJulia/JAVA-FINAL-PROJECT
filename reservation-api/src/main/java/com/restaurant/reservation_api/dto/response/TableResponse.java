package com.restaurant.reservation_api.dto.response;

public class TableResponse {
    private Long id;
    private Integer tableNumber;
    private Integer capacity;
    private Long restaurantId;

    private TableResponse(Builder builder) {
        this.id = builder.id;
        this.tableNumber = builder.tableNumber;
        this.capacity = builder.capacity;
        this.restaurantId = builder.restaurantId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Integer tableNumber;
        private Integer capacity;
        private Long restaurantId;

        public Builder id(Long id) {
            this.id = id;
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

        public Builder restaurantId(Long restaurantId) {
            this.restaurantId = restaurantId;
            return this;
        }

        public TableResponse build() {
            return new TableResponse(this);
        }
    }

    // Getters
    public Long getId() {
        return id;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }
}