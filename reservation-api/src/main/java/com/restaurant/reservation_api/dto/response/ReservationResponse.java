package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class ReservationResponse {
    private Long id;
    private Long customerId;
    private Long restaurantId;
    private Long tableId;
    private String restaurantName;
    private LocalDate date;
    private LocalTime time;
    private Integer numGuests;

    private ReservationStatus status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public Integer getNumGuests() {
        return numGuests;
    }

    public void setNumGuests(Integer numGuests) {
        this.numGuests = numGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        ReservationResponse that = (ReservationResponse) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(customerId, that.customerId) &&
                Objects.equals(restaurantId, that.restaurantId) &&
                Objects.equals(tableId, that.tableId) &&
                Objects.equals(restaurantName, that.restaurantName) &&
                Objects.equals(date, that.date) &&
                Objects.equals(time, that.time) &&
                Objects.equals(numGuests, that.numGuests) &&
                status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, customerId, restaurantId, tableId, restaurantName, date, time, numGuests, status);
    }

    @Override
    public String toString() {
        return "ReservationResponse{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", restaurantId=" + restaurantId +
                ", tableId=" + tableId +
                ", restaurantName='" + restaurantName + '\'' +
                ", date=" + date +
                ", time=" + time +
                ", numGuests=" + numGuests +
                ", status=" + status +
                '}';
    }
}