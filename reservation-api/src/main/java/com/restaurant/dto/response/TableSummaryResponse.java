// dto/response/TableSummaryResponse.java
package com.restaurant.dto.response;

public class TableSummaryResponse {
    
    private Long id;
    private String tableNumber;
    private int capacity;
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }
    
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}