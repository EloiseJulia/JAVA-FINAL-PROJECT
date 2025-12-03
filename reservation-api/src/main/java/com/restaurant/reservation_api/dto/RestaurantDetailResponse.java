package com.restaurant.reservation_api.dto;

import java.util.List;

public class RestaurantDetailResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private List<DiningTableResponse> tables;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<DiningTableResponse> getTables() {
        return tables;
    }

    public void setTables(List<DiningTableResponse> tables) {
        this.tables = tables;
    }

    public RestaurantDetailResponse() {

    }

    public RestaurantDetailResponse(Long id, String name, String address, String phone,
            List<DiningTableResponse> tables) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.tables = tables;
    }
}
