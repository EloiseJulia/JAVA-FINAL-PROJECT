package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.Restaurant;
import java.time.LocalTime; // 必须导入 LocalTime

public class RestaurantResponse {

    private Long id;
    private String name;
    private String address;
    private String phoneNumber;

    // 修正：将 String 改为 LocalTime
    private LocalTime openTime;
    private LocalTime closeTime;

    // ---------------------- 构造函数和Getters/Setters ----------------------

    public RestaurantResponse() {
    }

    // 如果您在 Service 层使用构造函数转换，可以使用这个：
    public RestaurantResponse(Restaurant restaurant) {
        this.id = restaurant.getId();
        this.name = restaurant.getName();
        this.address = restaurant.getAddress();
        this.phoneNumber = restaurant.getPhoneNumber();
        // 直接赋值 LocalTime 对象
        this.openTime = restaurant.getOpenTime();
        this.closeTime = restaurant.getCloseTime();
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

    // Getters and Setters 必须与 LocalTime 匹配
    public LocalTime getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalTime openTime) { // 参数类型修正为 LocalTime
        this.openTime = openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(LocalTime closeTime) { // 参数类型修正为 LocalTime
        this.closeTime = closeTime;
    }
}