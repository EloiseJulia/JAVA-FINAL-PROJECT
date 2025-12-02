package com.restaurant.reservation_api.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "The customer name cannot be blank")
    @Size(max = 50, message = "The customer name cannot exceed 50 characters")
    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @NotBlank(message = "The customer phone cannot be blank")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "The customer phone format is invalid")
    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;

    @NotNull(message = "The reservation time cannot be null")
    @Future(message = "The reservation time must be in the future")
    @Column(name = "reservation_time", nullable = false)
    private LocalDateTime reservationTime;

    @NotNull(message = "The party size cannot be null")
    @Min(value = 1, message = "The party size must be at least 1")
    @Column(name = "party_size", nullable = false)
    private Integer partySize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.CONFIRMED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum ReservationStatus {
        CONFIRMED, CANCELLED, COMPLETED
    }

    public Reservation() {
    }

    public Reservation(String customerName, String customerPhone, LocalDateTime reservationTime,
            Integer partySize, RestaurantTable table) {
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.reservationTime = reservationTime;
        this.partySize = partySize;
        this.table = table;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public Integer getPartySize() {
        return partySize;
    }

    public void setPartySize(Integer partySize) {
        this.partySize = partySize;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public RestaurantTable getTable() {
        return table;
    }

    public void setTable(RestaurantTable table) {
        this.table = table;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
