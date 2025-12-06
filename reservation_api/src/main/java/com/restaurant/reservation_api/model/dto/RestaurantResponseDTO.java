package com.restaurant.reservation_api.model.dto;

import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.RestaurantTable;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class RestaurantResponseDTO {
    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private LocalTime openTime;
    private LocalTime closeTime;
    private List<RestaurantTableDTO> tables;

    public RestaurantResponseDTO(Restaurant restaurant) {
        this.id = restaurant.getId();
        this.name = restaurant.getName();
        this.address = restaurant.getAddress();
        this.phoneNumber = restaurant.getPhoneNumber();
        this.openTime = restaurant.getOpenTime();
        this.closeTime = restaurant.getCloseTime();
        
        // 将实体 Table 转换为 DTO Table
        if (restaurant.getTables() != null) {
            this.tables = restaurant.getTables().stream()
                    .map(RestaurantTableDTO::new)
                    .collect(Collectors.toList());
        }
    }

    // 内部类：简化的桌子信息
    public static class RestaurantTableDTO {
        private Long id;
        private Integer tableNumber;
        private Integer capacity;

        public RestaurantTableDTO(RestaurantTable table) {
            this.id = table.getId();
            this.tableNumber = table.getTableNumber();
            this.capacity = table.getCapacity();
        }
        
        // Getters
        public Long getId() { return id; }
        public Integer getTableNumber() { return tableNumber; }
        public Integer getCapacity() { return capacity; }
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public LocalTime getOpenTime() { return openTime; }
    public LocalTime getCloseTime() { return closeTime; }
    public List<RestaurantTableDTO> getTables() { return tables; }
}