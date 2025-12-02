package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class RestaurantResponse {

    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private LocalTime openTime;
    private LocalTime closeTime;
    private List<TableDto> tables; // 使用内部类 DTO，避免直接暴露 Entity

    // 构造函数：从 Entity 转换到 DTO
    public RestaurantResponse(Restaurant restaurant) {
        this.id = restaurant.getId();
        this.name = restaurant.getName();
        this.address = restaurant.getAddress();
        this.phoneNumber = restaurant.getPhoneNumber();
        this.openTime = restaurant.getOpenTime();
        this.closeTime = restaurant.getCloseTime();
        this.tables = restaurant.getTables().stream()
                .map(TableDto::new)
                .collect(Collectors.toList());
    }

    // 内部类：简单的桌子信息
    public static class TableDto {
        private Long id;
        private Integer tableNumber;
        private Integer capacity;

        public TableDto(RestaurantTable table) {
            this.id = table.getId();
            this.tableNumber = table.getTableNumber();
            this.capacity = table.getCapacity();
        }

        // Getters for TableDto
        public Long getId() { return id; }
        public Integer getTableNumber() { return tableNumber; }
        public Integer getCapacity() { return capacity; }
    }

    // Getters for RestaurantResponse
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public LocalTime getOpenTime() { return openTime; }
    public LocalTime getCloseTime() { return closeTime; }
    public List<TableDto> getTables() { return tables; }
}