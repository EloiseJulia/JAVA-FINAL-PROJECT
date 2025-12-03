package com.restaurant.reservation_api.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class AvailabilityResponse {
    
    private Long restaurantId;
    private String restaurantName;
    private String date;
    private List<AvailableTable> availableTables;
    
    @Data
    public static class AvailableTable {
        private Long tableId;
        private String tableNumber;
        private Integer capacity;
        private String tableType;
    }
}

