// model/Reservation.java
package com.restaurant.reservationapi.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {

    // 常量定义
    public static final int RESERVATION_DURATION_HOURS = 2;
    public static final int MIN_GUESTS = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Future(message = "预订时间必须是未来时间")
    @NotNull(message = "预订时间不能为空")
    @Column(nullable = false)
    private LocalDateTime reservationTime;

    // 新增：结束时间字段
    @NotNull(message = "结束时间不能为空")
    @Column(nullable = false)
    private LocalDateTime endTime;

    @Min(value = MIN_GUESTS, message = "用餐人数必须至少为" + MIN_GUESTS)
    @Column(nullable = false)
    private Integer numberOfGuests;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private DiningTable table;

    // 构造方法
    public Reservation() {}

    public Reservation(LocalDateTime reservationTime, Integer numberOfGuests,
                       Customer customer, DiningTable table) {
        this.reservationTime = reservationTime;
        this.endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS); // 使用常量
        this.numberOfGuests = numberOfGuests;
        this.customer = customer;
        this.table = table;
    }

    // Getter和Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getReservationTime() { return reservationTime; }
    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
        this.endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS); // 使用常量
    }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Integer getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(Integer numberOfGuests) { this.numberOfGuests = numberOfGuests; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public DiningTable getTable() { return table; }
    public void setTable(DiningTable table) { this.table = table; }
}