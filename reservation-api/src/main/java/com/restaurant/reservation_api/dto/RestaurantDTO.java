package com.restaurant.reservation_api.dto;

import lombok.Value;
import java.time.LocalTime;
import java.util.List;

@Value
public class RestaurantDTO {
    Long id;
    String name;
    String address;
    LocalTime openingTime;
    LocalTime closingTime;
    List<TableDTO> tables;
}