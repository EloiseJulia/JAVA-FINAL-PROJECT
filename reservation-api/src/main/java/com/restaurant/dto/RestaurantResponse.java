package com.restaurant.dto;

import com.restaurant.model.Restaurant;
import java.time.LocalTime;

/**
 * DTO for restaurant responses.
 * Does not expose internal relationships like tables list.
 */
public class RestaurantResponse {

    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private int tableCount;

    public RestaurantResponse() {
    }

    public RestaurantResponse(Long id, String name, String address, String phoneNumber,
                              LocalTime openingTime, LocalTime closingTime, int tableCount) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.tableCount = tableCount;
    }

    /**
     * Creates a RestaurantResponse from a Restaurant entity.
     *
     * @param restaurant the restaurant entity
     * @return the restaurant response DTO
     */
    public static RestaurantResponse fromEntity(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                restaurant.getTables() != null ? restaurant.getTables().size() : 0
        );
    }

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }

    public int getTableCount() {
        return tableCount;
    }

    public void setTableCount(int tableCount) {
        this.tableCount = tableCount;
    }
}

