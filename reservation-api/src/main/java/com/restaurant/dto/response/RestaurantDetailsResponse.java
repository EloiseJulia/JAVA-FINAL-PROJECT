package com.restaurant.dto.response;

import com.restaurant.entity.Restaurant;
import java.util.List;
import java.util.stream.Collectors;

public class RestaurantDetailsResponse extends RestaurantResponse {

    private final String email;
    private final List<TableResponse> tables;

    public RestaurantDetailsResponse(Restaurant restaurant) {
        super(restaurant);
        this.email = restaurant.getEmail();
        this.tables = restaurant.getTables().stream()
                .map(TableResponse::new)
                .collect(Collectors.toList());
    }

    public String getEmail() {
        return email;
    }

    public List<TableResponse> getTables() {
        return tables;
    }
}