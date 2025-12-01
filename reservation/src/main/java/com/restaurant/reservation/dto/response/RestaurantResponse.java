package com.restaurant.reservation.dto.response;

import java.time.LocalTime;
import java.util.List;

public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private LocalTime openTime;
    private LocalTime closeTime;
    private List<TableResponse> tables;

    public RestaurantResponse(Long id,
                              String name,
                              String address,
                              String phone,
                              LocalTime openTime,
                              LocalTime closeTime,
                              List<TableResponse> tables) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.tables = tables;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public List<TableResponse> getTables() {
        return tables;
    }
}
