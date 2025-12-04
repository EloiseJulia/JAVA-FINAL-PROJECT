package com.restaurant.reservation_api.dto.request;

import java.time.LocalTime;
import java.util.List;

public class CreateRestaurantRequest {
    private String name;
    private String address;
    private String phone;
    private LocalTime openTime;
    private LocalTime closeTime;
    private List<CreateTableRequest> tables;

    public CreateRestaurantRequest() {
    }

    public CreateRestaurantRequest(String name, String address, String phone, LocalTime openTime,
            LocalTime closeTime, List<CreateTableRequest> tables) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.tables = tables;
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

    public List<CreateTableRequest> getTables() {
        return tables;
    }
}
