package com.restaurant.restaurant_api.dto.response.table;

public class TableResponse {
    private Long id;
    private Integer tableNumber;
    private Integer capacity;
    private String location;
    private String description;
    private Long restaurantId;
    private String restaurantName;

    public TableResponse() {
    }

    public TableResponse(Long id, Integer tableNumber, Integer capacity, String location, String description,
            Long restaurantId, String restaurantName) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.location = location;
        this.description = description;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    // Builder class
    public static class Builder {
        private Long id;
        private Integer tableNumber;
        private Integer capacity;
        private String location;
        private String description;
        private Long restaurantId;
        private String restaurantName;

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

        public Builder location(String location) {
            this.location = location;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder restaurantId(Long restaurantId) {
            this.restaurantId = restaurantId;
            return this;
        }

        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }

        public TableResponse build() {
            return new TableResponse(id, tableNumber, capacity, location, description, restaurantId, restaurantName);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}