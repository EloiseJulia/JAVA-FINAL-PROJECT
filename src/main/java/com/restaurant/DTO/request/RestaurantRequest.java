package com.restaurant.DTO.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.List;

public class RestaurantRequest {
    @NotBlank(message = "Restaurant name is required")
    private String name;

    @NotBlank(message = "Restaurant address is required")
    private String address;

    @NotBlank(message = "Contact phone is required")
    private String phone;

    @NotNull(message = "Opening time is required (format: HH:mm:ss)")
    private LocalTime openingTime;

    @NotNull(message = "Closing time is required (format: HH:mm:ss)")
    private LocalTime closingTime;

    @NotNull(message = "Table list cannot be empty")
    private List<TableRequest> tables;

    public static class TableRequest {
        @NotBlank(message = "Table number is required")
        private String tableNumber;

        @NotNull(message = "Table capacity is required")
        private Integer capacity;

        // Getters and Setters
        public String getTableNumber() {
            return tableNumber;
        }

        public void setTableNumber(String tableNumber) {
            this.tableNumber = tableNumber;
        }

        public Integer getCapacity() {
            return capacity;
        }

        public void setCapacity(Integer capacity) {
            this.capacity = capacity;
        }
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

    public List<TableRequest> getTables() {
        return tables;
    }

    public void setTables(List<TableRequest> tables) {
        this.tables = tables;
    }
}