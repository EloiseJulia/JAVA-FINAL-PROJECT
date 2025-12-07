package com.restaurant.restaurant_api.dto.response.table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableSummaryResponse {
    private Long id;
    private Integer tableNumber;
    private Integer capacity;
    private String location;
    private Long restaurantId;
    private String restaurantName;
}