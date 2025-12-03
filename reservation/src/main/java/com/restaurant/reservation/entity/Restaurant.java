package com.restaurant.reservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Restaurant name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{7,15}$", message = "Invalid phone number format")
    private String phoneNumber;

    @NotNull(message = "Opening time is required")
    private LocalTime openTime;

    @NotNull(message = "Closing time is required")
    private LocalTime closeTime;

    // 修正 1/4：将 List<RestaurantTable> 替换为 List<Table>
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Table> tables = new ArrayList<>();

    // --- 新增 Bonus 3 字段 ---
    // 餐厅平均评分（使用 Double 保证精度）
    private Double averageRating = 0.0;

    // 餐厅总点评数
    private Integer reviewCount = 0;
    // -------------------------

    // ---------------------- 构造函数和Getters/Setters----------------------

    public Restaurant() {
    }

    // 修正 2/4：addTable 方法的参数类型
    public void addTable(Table table) {
        this.tables.add(table);
        table.setRestaurant(this);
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

    public LocalTime getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }

    // 修正 3/4：getTables 的返回类型
    public List<Table> getTables() {
        return tables;
    }

    // 修正 4/4：setTables 的参数类型
    public void setTables(List<Table> tables) {
        this.tables = tables;
    }

    // --- 新增 Bonus 3 Getters and Setters ---
    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
    }
    // ------------------------------------------
}