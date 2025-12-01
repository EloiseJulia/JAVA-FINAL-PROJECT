package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.Restaurant;
import java.time.LocalTime;

public class RestaurantResponse {

    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private String openTime;
    private String closeTime;

    // ---------------------- 构造函数和Getters/Setters ----------------------

    public RestaurantResponse() {
    }

    // 从 Entity 转换的构造函数 (用于 Service 层)
    public RestaurantResponse(Restaurant restaurant) {
        this.id = restaurant.getId();
        this.name = restaurant.getName();
        this.address = restaurant.getAddress();
        this.phoneNumber = restaurant.getPhoneNumber();
        this.openTime = restaurant.getOpenTime().toString();
        this.closeTime = restaurant.getCloseTime().toString();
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

    public String getOpenTime() {
        return openTime;
    }

    public void setOpenTime(String openTime) {
        this.openTime = openTime;
    }

    public String getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(String closeTime) {
        this.closeTime = closeTime;
    }
}