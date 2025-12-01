package main.java.com.restaurant.model.dto.response;

import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data
public class AvailabilityResponse {
    private Long restaurantId;
    private String restaurantName;
    private java.time.LocalDate date;
    private List<TimeSlot> availableTimeSlots;

    @Data
    public static class TimeSlot {
        private LocalTime time;
        private List<TableAvailability> availableTables;

        public TimeSlot(LocalTime time, List<TableAvailability> availableTables) {
            this.time = time;
            this.availableTables = availableTables;
        }
    }

    @Data
    public static class TableAvailability {
        private Long tableId;
        private String tableNumber;
        private Integer capacity;

        public TableAvailability(Long tableId, String tableNumber, Integer capacity) {
            this.tableId = tableId;
            this.tableNumber = tableNumber;
            this.capacity = capacity;
        }
    }
}
