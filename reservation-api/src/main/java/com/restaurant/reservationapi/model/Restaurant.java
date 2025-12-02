package com.restaurant.reservationapi.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "餐厅名称不能为空")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "地址不能为空")
    private String address;

    @NotBlank(message = "电话号码不能为空")
    private String phoneNumber;

    @NotNull(message = "开业时间不能为空")
    @Column(nullable = false)
    private LocalTime openingTime;

    @NotNull(message = "关门时间不能为空")
    @Column(nullable = false)
    private LocalTime closingTime;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DiningTable> tables = new ArrayList<>();

    // 构造方法
    public Restaurant() {}

    public Restaurant(String name, String address, String phoneNumber,
                      LocalTime openingTime, LocalTime closingTime) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

    // Getter和Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public LocalTime getOpeningTime() { return openingTime; }
    public void setOpeningTime(LocalTime openingTime) { this.openingTime = openingTime; }

    public LocalTime getClosingTime() { return closingTime; }
    public void setClosingTime(LocalTime closingTime) { this.closingTime = closingTime; }

    public List<DiningTable> getTables() { return tables; }
    public void setTables(List<DiningTable> tables) { this.tables = tables; }

    public void addTable(DiningTable table) {
        tables.add(table);
        table.setRestaurant(this);
    }
}