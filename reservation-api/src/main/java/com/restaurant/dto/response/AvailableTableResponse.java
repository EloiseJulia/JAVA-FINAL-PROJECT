// dto/response/AvailableTableResponse.java
package com.restaurant.dto.response;

public class AvailableTableResponse {
    
    private Long tableId;
    private String tableNumber;
    private int capacity;
    
    // Getters and Setters
    public Long getTableId() { return tableId; }
    public void setTableId(Long tableId) { this.tableId = tableId; }
    
    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }
    
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}