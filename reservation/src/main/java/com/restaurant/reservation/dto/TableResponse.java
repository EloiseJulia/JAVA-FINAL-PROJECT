package com.restaurant.reservation.dto;

// 用于返回创建成功后的桌位信息
public class TableResponse {

    private Long id;
    private String tableNumber;
    private int capacity;
    private Long restaurantId; // 关联的餐厅ID

    public TableResponse() {
    }

    // 假设您有一个从 Table Entity 转换的构造器（这里只写 DTO 部分）
    public TableResponse(Long id, String tableNumber, int capacity, Long restaurantId) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurantId = restaurantId;
    }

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

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
}