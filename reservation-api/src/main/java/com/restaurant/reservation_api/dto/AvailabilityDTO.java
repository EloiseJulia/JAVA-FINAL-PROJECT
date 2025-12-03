package com.restaurant.reservation_api.dto;

import lombok.Value;
import java.util.List;

@Value
public class AvailabilityDTO {
    List<TableDTO> availableTables;
}