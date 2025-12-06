package com.restaurant.reservation_api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AvailableTableResponse {
    private Long tableId;
    private String tableNumber;
    private Integer capacity;
    private String restaurantName;
}
