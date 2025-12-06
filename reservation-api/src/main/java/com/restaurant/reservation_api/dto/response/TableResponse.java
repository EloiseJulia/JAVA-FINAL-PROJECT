package com.restaurant.reservation_api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TableResponse {
    private Long id;
    private String tableNumber;
    private Integer capacity;
}
