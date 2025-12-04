package com.restaurant.reservation_api.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.List;

public class RestaurantResponse {

    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private List<TableInfo> tables;
    private List<OpeningHoursInfo> openingHours;
    private Integer totalTables;
    private Integer totalCapacity;

    // Nested DTOs
    public static class TableInfo {
        private Long id;
        private String tableNumber;
        private Integer capacity;

        public TableInfo() {
        }

        public TableInfo(Long id, String tableNumber, Integer capacity) {
            this.id = id;
            this.tableNumber = tableNumber;
            this.capacity = capacity;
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

        public Integer getCapacity() {
            return capacity;
        }

        public void setCapacity(Integer capacity) {
            this.capacity = capacity;
        }
    }

    public static class OpeningHoursInfo {
        private String dayOfWeek;
        private String openTime;
        private String closeTime;
        private Boolean isHoliday;
        private String holidayName;

        public OpeningHoursInfo() {
        }

        public OpeningHoursInfo(String dayOfWeek, String openTime, String closeTime,
                Boolean isHoliday, String holidayName) {
            this.dayOfWeek = dayOfWeek;
            this.openTime = openTime;
            this.closeTime = closeTime;
            this.isHoliday = isHoliday;
            this.holidayName = holidayName;
        }

        public String getDayOfWeek() {
            return dayOfWeek;
        }

        public void setDayOfWeek(String dayOfWeek) {
            this.dayOfWeek = dayOfWeek;
        }

        public String getOpenTime() {
            return openTime;
        }

        public void setOpenTime(String openTime) {
            this.openTime = openTime;
        }

        public String getCloseTime() {
            return closeTime;
        }

        public void setCloseTime(String closeTime) {
            this.closeTime = closeTime;
        }

        public Boolean getIsHoliday() {
            return isHoliday;
        }

        public void setIsHoliday(Boolean isHoliday) {
            this.isHoliday = isHoliday;
        }

        public String getHolidayName() {
            return holidayName;
        }

        public void setHolidayName(String holidayName) {
            this.holidayName = holidayName;
        }
    }

    // Constructors
    public RestaurantResponse() {
    }

    public RestaurantResponse(Long id, String name, String address, String phoneNumber,
            String description, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<TableInfo> getTables() {
        return tables;
    }

    public void setTables(List<TableInfo> tables) {
        this.tables = tables;
        if (tables != null) {
            this.totalTables = tables.size();
            this.totalCapacity = tables.stream()
                    .mapToInt(TableInfo::getCapacity)
                    .sum();
        }
    }

    public List<OpeningHoursInfo> getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(List<OpeningHoursInfo> openingHours) {
        this.openingHours = openingHours;
    }

    public Integer getTotalTables() {
        return totalTables;
    }

    public void setTotalTables(Integer totalTables) {
        this.totalTables = totalTables;
    }

    public Integer getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(Integer totalCapacity) {
        this.totalCapacity = totalCapacity;
    }
}