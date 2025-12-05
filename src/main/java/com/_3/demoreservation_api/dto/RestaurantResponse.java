package com._3.demoreservation_api.dto;

public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;

    public RestaurantResponse(Long id, String name, String address, String phone) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
}