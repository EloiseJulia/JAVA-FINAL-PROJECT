// dto/response/ReservationResponse.java
package com.restaurant.reservationapi.dto.response;

import com.restaurant.reservationapi.model.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {
    private Long id;
    private LocalDateTime reservationTime;
    private LocalDateTime endTime; // 新增结束时间字段
    private Integer numberOfGuests;
    private ReservationStatus status;
    private CustomerResponse customer;
    private TableResponse table;
    private RestaurantResponse restaurant;

    // 构造方法
    public ReservationResponse() {
    }

    public ReservationResponse(Long id, LocalDateTime reservationTime, LocalDateTime endTime,
                               Integer numberOfGuests, ReservationStatus status,
                               CustomerResponse customer, TableResponse table,
                               RestaurantResponse restaurant) {
        this.id = id;
        this.reservationTime = reservationTime;
        this.endTime = endTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.customer = customer;
        this.table = table;
        this.restaurant = restaurant;
    }

    // Getter和Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public CustomerResponse getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerResponse customer) {
        this.customer = customer;
    }

    public TableResponse getTable() {
        return table;
    }

    public void setTable(TableResponse table) {
        this.table = table;
    }

    public RestaurantResponse getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(RestaurantResponse restaurant) {
        this.restaurant = restaurant;
    }
}