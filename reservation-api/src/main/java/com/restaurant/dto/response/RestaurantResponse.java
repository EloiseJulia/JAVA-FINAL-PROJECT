// dto/response/RestaurantResponse.java
package com.restaurant.dto.response;

import java.time.LocalTime;
import java.util.List;

public class RestaurantResponse {
    
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String email;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private int tableCount;
    private List<TableResponse> tables;
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalTime getOpeningTime() { return openingTime; }
    public void setOpeningTime(LocalTime openingTime) { this.openingTime = openingTime; }
    
    public LocalTime getClosingTime() { return closingTime; }
    public void setClosingTime(LocalTime closingTime) { this.closingTime = closingTime; }
    
    public int getTableCount() { return tableCount; }
    public void setTableCount(int tableCount) { this.tableCount = tableCount; }
    
    public List<TableResponse> getTables() { return tables; }
    public void setTables(List<TableResponse> tables) { this.tables = tables; }
}