package com.restaurant.reservation_api.dto.response;

public class TableResponse {
    private Long id;
    private String tableName;
    private Integer capacity;

    public TableResponse() {

    }

    public TableResponse(Long id, String tableName, Integer capacity) {
        this.id = id;
        this.tableName = tableName;
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

}
