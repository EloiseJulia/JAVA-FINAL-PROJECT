package com.restaurant.reservation_api.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity @Table(name = "reservations")
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private LocalDate date;
    @Column(nullable = false) private LocalTime time;
    @Column(nullable = false) private Integer partySize;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ReservationStatus status;
    @ManyToOne(optional = false) @JoinColumn(name = "customer_id") private Customer customer;
    @ManyToOne(optional = false) @JoinColumn(name = "table_id") private TableEntity table;
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }
    public LocalTime getTime() {
        return time;
    }
    public void setTime(LocalTime time) {
        this.time = time;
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
    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    public TableEntity getTable() {
        return table;
    }
    public void setTable(TableEntity table) {
        this.table = table;
    }
    
}