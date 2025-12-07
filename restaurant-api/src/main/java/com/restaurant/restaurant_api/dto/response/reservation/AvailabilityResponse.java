package com.restaurant.restaurant_api.dto.response.reservation;

import java.time.LocalDateTime;
import java.util.List;

public class AvailabilityResponse {
    private Long restaurantId;
    private String restaurantName;
    private LocalDateTime requestedDateTime;
    private int numberOfGuests;
    private boolean isAvailable;
    private List<TableAvailability> availableTables;
    private String message;

    public AvailabilityResponse() {
    }

    public AvailabilityResponse(Long restaurantId, String restaurantName, LocalDateTime requestedDateTime,
            int numberOfGuests, boolean isAvailable, List<TableAvailability> availableTables,
            String message) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.requestedDateTime = requestedDateTime;
        this.numberOfGuests = numberOfGuests;
        this.isAvailable = isAvailable;
        this.availableTables = availableTables;
        this.message = message;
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

    public LocalDateTime getRequestedDateTime() {
        return requestedDateTime;
    }

    public void setRequestedDateTime(LocalDateTime requestedDateTime) {
        this.requestedDateTime = requestedDateTime;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public List<TableAvailability> getAvailableTables() {
        return availableTables;
    }

    public void setAvailableTables(List<TableAvailability> availableTables) {
        this.availableTables = availableTables;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Builder class
    public static class Builder {
        private Long restaurantId;
        private String restaurantName;
        private LocalDateTime requestedDateTime;
        private int numberOfGuests;
        private boolean isAvailable;
        private List<TableAvailability> availableTables;
        private String message;

        public Builder restaurantId(Long restaurantId) {
            this.restaurantId = restaurantId;
            return this;
        }

        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }

        public Builder requestedDateTime(LocalDateTime requestedDateTime) {
            this.requestedDateTime = requestedDateTime;
            return this;
        }

        public Builder numberOfGuests(int numberOfGuests) {
            this.numberOfGuests = numberOfGuests;
            return this;
        }

        public Builder isAvailable(boolean isAvailable) {
            this.isAvailable = isAvailable;
            return this;
        }

        public Builder availableTables(List<TableAvailability> availableTables) {
            this.availableTables = availableTables;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public AvailabilityResponse build() {
            return new AvailabilityResponse(restaurantId, restaurantName, requestedDateTime, numberOfGuests,
                    isAvailable, availableTables, message);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Inner class representing available table information
     */
    public static class TableAvailability {
        private Long tableId;
        private String tableNumber;
        private int capacity;
        private String description;
        private boolean fitsExactly; // true if capacity == numberOfGuests
        private boolean hasExtraCapacity; // true if capacity > numberOfGuests

        public TableAvailability() {
        }

        public TableAvailability(Long tableId, String tableNumber, int capacity, String description,
                boolean fitsExactly, boolean hasExtraCapacity) {
            this.tableId = tableId;
            this.tableNumber = tableNumber;
            this.capacity = capacity;
            this.description = description;
            this.fitsExactly = fitsExactly;
            this.hasExtraCapacity = hasExtraCapacity;
        }

        public Long getTableId() {
            return tableId;
        }

        public void setTableId(Long tableId) {
            this.tableId = tableId;
        }

        public String getTableNumber() {
            return tableNumber;
        }

        public void setTableNumber(String tableNumber) {
            this.tableNumber = tableNumber;
        }

        public int getCapacity() {
            return capacity;
        }

        public void setCapacity(int capacity) {
            this.capacity = capacity;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public boolean isFitsExactly() {
            return fitsExactly;
        }

        public void setFitsExactly(boolean fitsExactly) {
            this.fitsExactly = fitsExactly;
        }

        public boolean isHasExtraCapacity() {
            return hasExtraCapacity;
        }

        public void setHasExtraCapacity(boolean hasExtraCapacity) {
            this.hasExtraCapacity = hasExtraCapacity;
        }

        // Builder class for TableAvailability
        public static class Builder {
            private Long tableId;
            private String tableNumber;
            private int capacity;
            private String description;
            private boolean fitsExactly;
            private boolean hasExtraCapacity;

            public Builder tableId(Long tableId) {
                this.tableId = tableId;
                return this;
            }

            public Builder tableNumber(String tableNumber) {
                this.tableNumber = tableNumber;
                return this;
            }

            public Builder capacity(int capacity) {
                this.capacity = capacity;
                return this;
            }

            public Builder description(String description) {
                this.description = description;
                return this;
            }

            public Builder fitsExactly(boolean fitsExactly) {
                this.fitsExactly = fitsExactly;
                return this;
            }

            public Builder hasExtraCapacity(boolean hasExtraCapacity) {
                this.hasExtraCapacity = hasExtraCapacity;
                return this;
            }

            public TableAvailability build() {
                return new TableAvailability(tableId, tableNumber, capacity, description, fitsExactly,
                        hasExtraCapacity);
            }
        }

        public static Builder builder() {
            return new Builder();
        }
    }
}