package com.restaurant.dto.response;

import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int numberOfGuests;

    // 关键修复点：确保 API 返回的状态是 String 类型
    private String status;

    private CustomerSummaryResponse customer;
    private TableSummaryResponse table;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public String getStatus() { // Getter 返回 String
        return status;
    }

    public void setStatus(String status) { // Setter 接受 String
        this.status = status;
    }

    public CustomerSummaryResponse getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerSummaryResponse customer) {
        this.customer = customer;
    }

    public TableSummaryResponse getTable() {
        return table;
    }

    public void setTable(TableSummaryResponse table) {
        this.table = table;
    }
}