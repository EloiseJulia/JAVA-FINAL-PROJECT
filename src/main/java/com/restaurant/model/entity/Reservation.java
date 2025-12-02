package com.restaurant.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "预订日期是必填的")
    @Future(message = "预订日期必须是未来时间")
    @Column(nullable = false)
    private LocalDate reservationDate;

    @NotNull(message = "预订时间是必填的")
    @Column(nullable = false)
    private LocalTime reservationTime;

    @NotNull(message = "顾客人数是必填的")
    @Min(value = 1, message = "顾客人数必须至少为1")
    @Column(nullable = false)
    private Integer numberOfGuests;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;

    // 构造函数
    public Reservation() {
    }

    public Reservation(LocalDate reservationDate, LocalTime reservationTime,
            Integer numberOfGuests, Customer customer, RestaurantTable table) {
        this.reservationDate = reservationDate;
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.customer = customer;
        this.table = table;
        this.status = ReservationStatus.PENDING;
    }

    // Getter 和 Setter 方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public RestaurantTable getTable() {
        return table;
    }

    public void setTable(RestaurantTable table) {
        this.table = table;
    }

    // 业务方法
    public boolean canBeCancelled() {
        return status == ReservationStatus.PENDING || status == ReservationStatus.CONFIRMED;
    }

    public void confirm() {
        if (status == ReservationStatus.PENDING) {
            status = ReservationStatus.CONFIRMED;
        }
    }

    public void cancel() {
        if (canBeCancelled()) {
            status = ReservationStatus.CANCELLED;
        }
    }

    public void complete() {
        if (status == ReservationStatus.CONFIRMED) {
            status = ReservationStatus.COMPLETED;
        }
    }

    // 检查时间冲突
    public boolean conflictsWith(Reservation other) {
        if (!this.table.getId().equals(other.table.getId())) {
            return false;
        }
        if (!this.reservationDate.equals(other.reservationDate)) {
            return false;
        }
        return this.reservationTime.equals(other.reservationTime);
    }
}