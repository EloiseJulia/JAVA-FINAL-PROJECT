package com.restaurant.model.dto.response;

import lombok.Data;
import java.time.LocalTime;

@Data
public class RestaurantSummaryResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private LocalTime openingTime;
    private LocalTime closingTime;

    public static RestaurantSummaryResponse from(com.restaurant.model.entity.Restaurant restaurant) {
        RestaurantSummaryResponse response = new RestaurantSummaryResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhone(restaurant.getPhone());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());
        return response;
    }
}
