package com.restaurant.dto.response;

public class RestaurantSummaryResponse {
    private Long id;
    private String name;
    private String address;

    // Constructors/Getters/Setters (omitted for brevity, similar to above)
    public RestaurantSummaryResponse() {}

    public RestaurantSummaryResponse(Long id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}