package com.restaurant.reservationapi.dto.response;

import java.time.LocalTime;
import java.util.List;

public class AvailabilityResponse {
    private Long restaurantId;
    private String restaurantName;
    private String date;
    private List<TimeSlot> availableSlots;

    public static class TimeSlot {
        private LocalTime time;
        private List<TableAvailability> availableTables;

        public LocalTime getTime() {
            return time;
        }

        public void setTime(LocalTime time) {
            this.time = time;
        }

        public List<TableAvailability> getAvailableTables() {
            return availableTables;
        }

        public void setAvailableTables(List<TableAvailability> availableTables) {
            this.availableTables = availableTables;
        }
    }

    public static class TableAvailability {
        private Long tableId;
        private Integer tableNumber;
        private int capacity;

        public Long getTableId() {
            return tableId;
        }

        public void setTableId(Long tableId) {
            this.tableId = tableId;
        }

        public Integer getTableNumber() {
            return tableNumber;
        }

        public void setTableNumber(Integer tableNumber) {
            this.tableNumber = tableNumber;
        }

        public int getCapacity() {
            return capacity;
        }

        public void setCapacity(int capacity) {
            this.capacity = capacity;
        }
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public List<TimeSlot> getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(List<TimeSlot> availableSlots) {
        this.availableSlots = availableSlots;
    }
}
