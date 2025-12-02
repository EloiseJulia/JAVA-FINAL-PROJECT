package com.restaurant.reservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
// 建议：如果您的数据库表名是 reservation，这里不需要 @Table 注解
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Reservation date is required")
    private LocalDate reservationDate;

    @NotNull(message = "Reservation time is required")
    private LocalTime reservationTime;

    @Min(value = 1, message = "Guest count must be at least 1")
    @NotNull(message = "Guest count is required")
    private Integer guestCount;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    private ReservationStatus status = ReservationStatus.PENDING;

    // 多对一关系：属于一个客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // 多对一关系：属于一张桌子
    // 修正：将 RestaurantTable 替换为 Table
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private Table table; // <-- 修正 1/3

    public Reservation() {
    }

    // ... (Getter/Setter 保持不变，只需修改类型)

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    // 修正：Getter 类型修正为 Table
    public Table getTable() { // <-- 修正 2/3
        return table;
    }

    // 修正：Setter 参数类型修正为 Table
    public void setTable(Table table) { // <-- 修正 3/3
        this.table = table;
    }

    // ... (其他 Getter/Setter 保持不变)
}