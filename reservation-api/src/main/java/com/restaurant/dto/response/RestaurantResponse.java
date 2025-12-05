package com.restaurant.dto.response;

import com.restaurant.model.Restaurant;
import com.restaurant.model.DiningTable;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class RestaurantResponse {

    private Long id;
    private String name;
    private String address;
    private String phone;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private List<TableSummary> tables;

    public RestaurantResponse() {
    }

    public RestaurantResponse(Restaurant restaurant) {
        this.id = restaurant.getId();
        this.name = restaurant.getName();
        this.address = restaurant.getAddress();
        this.phone = restaurant.getPhone();
        this.openingTime = restaurant.getOpeningTime();
        this.closingTime = restaurant.getClosingTime();

        if (restaurant.getTables() != null) {
            this.tables = restaurant.getTables().stream()
                    .map(table -> new TableSummary(table)) // 显式lambda表达式
                    .collect(Collectors.toList());
        }
    }

    public static class TableSummary {
        private Long id;
        private String tableNumber;
        private Integer capacity;

        public TableSummary() {
        }

        public TableSummary(DiningTable table) {
            this.id = table.getId();
            this.tableNumber = table.getTableNumber();
            this.capacity = table.getCapacity();
        }

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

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

    // Getters and Setters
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

    public List<TableSummary> getTables() {
        return tables;
    }

    public void setTables(List<TableSummary> tables) {
        this.tables = tables;
    }
}
