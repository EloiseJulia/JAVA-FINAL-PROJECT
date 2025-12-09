package com.restaurant.reservation_api.dto.response;

import java.util.Objects;

public class RestaurantTableResponse {
    private Long id;
    private Integer tableNumber;
    private Integer capacity;
    private boolean available;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        RestaurantTableResponse that = (RestaurantTableResponse) o;
        return available == that.available &&
                Objects.equals(id, that.id) &&
                Objects.equals(tableNumber, that.tableNumber) &&
                Objects.equals(capacity, that.capacity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tableNumber, capacity, available);
    }

    @Override
    public String toString() {
        return "RestaurantTableResponse{" +
                "id=" + id +
                ", tableNumber=" + tableNumber +
                ", capacity=" + capacity +
                ", available=" + available +
                '}';
    }
}