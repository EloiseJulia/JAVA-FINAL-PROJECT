package com.restaurant.reservation_api.dto.response;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;

    private String phoneNumber;

    private LocalTime openTime;

    private LocalTime closeTime;

    private List<RestaurantTableResponse> tables;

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

    public LocalTime getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }

    public List<RestaurantTableResponse> getTables() {
        return tables;
    }

    public void setTables(List<RestaurantTableResponse> tables) {
        this.tables = tables;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        RestaurantResponse that = (RestaurantResponse) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(address, that.address) &&
                Objects.equals(phoneNumber, that.phoneNumber) &&
                Objects.equals(openTime, that.openTime) &&
                Objects.equals(closeTime, that.closeTime) &&
                Objects.equals(tables, that.tables);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, address, phoneNumber, openTime, closeTime, tables);
    }

    @Override
    public String toString() {
        return "RestaurantResponse{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", openTime=" + openTime +
                ", closeTime=" + closeTime +
                ", tables=" + tables +
                '}';
    }
}