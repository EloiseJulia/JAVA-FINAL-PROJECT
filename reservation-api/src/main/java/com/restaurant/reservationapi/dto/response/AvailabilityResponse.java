package com.restaurant.reservationapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {
    private Long restaurantId;
    private String restaurantName;
    private LocalDate date;
    private List<TableAvailability> availableTables;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TableAvailability {
        private Long tableId;
        private Integer tableNumber;
        private Integer capacity;
        private List<String> availableTimeSlots;
    }
}
