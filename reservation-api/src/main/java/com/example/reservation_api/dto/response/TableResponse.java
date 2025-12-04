package com.example.reservation_api.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TableResponse {
    private Long id;
    private Integer tableNumber;
    private Integer capacity;
}